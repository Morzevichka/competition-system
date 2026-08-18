import { appendResponseHeader } from 'h3';
import { useAuthStore } from "~/store/auth";
import type { User } from "~/features/users/user";

export default defineNuxtPlugin(async () => {
    const authStore = useAuthStore();

    const event = useRequestEvent();

    if (!event) {
        return;
    }

    const config = useRuntimeConfig();

    const apiBase = config.apiInternalBase as string;

    try {
        const user: User = await $fetch('/api/users/me', {
            baseURL: apiBase,
            headers: event.node.req.headers as HeadersInit
        });

        authStore.setUser(user);
    } catch (error: any) {

        if (error?.response?.status !== 401) {
            authStore.clearAuth();
            return ;
        }

        const cookieHeader = event.node.req.headers.cookie ?? '';

        const hasRefreshToken = cookieHeader
            .split(";")
            .some(cookie => cookie.trim().startsWith("refreshToken="));

        if (!hasRefreshToken) {
            authStore.clearAuth();
            return ;
        }

        try {
            const refreshResponse = await $fetch.raw('/api/auth/refresh', {
                method: 'POST',
                baseURL: apiBase,
                headers: event.node.req.headers as HeadersInit
            });

            const setCookies = refreshResponse.headers.getSetCookie();

            for (const cookie of setCookies) {
                appendResponseHeader(event, 'set-cookie', cookie);
            }

            const newCookieHeader = setCookies
                .map(cookie => cookie.split(';')[0])
                .join('; ');

            const user: User = await $fetch('/api/users/me', {
                baseURL: apiBase,
                headers: {
                    cookie: newCookieHeader 
                }
            });

            authStore.setUser(user);
        } catch {
            authStore.clearAuth();
            return;
        }
    }
})
