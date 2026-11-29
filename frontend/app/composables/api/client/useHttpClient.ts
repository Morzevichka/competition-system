export const useHttpClient = () => {
    const config = useRuntimeConfig();
    const event = useRequestEvent();

    return $fetch.create({
        baseURL: import.meta.server 
            ? config.apiInternalBase 
            : config.public.apiBase,

        credentials: 'include',
        headers: event 
            ? { cookie: event.node.req.headers.cookie ?? '' } 
            : undefined,

        onRequest({ options }) {
            const method = (options.method ?? "GET").toUpperCase();

            if (["GET", "HEAD", "OPTIONS", "TRACE"].includes(method)) {
                return ;
            }

            if (import.meta.client) {
                const csrfToken = document.cookie
                    .split("; ")
                    .find(cookie => cookie.startsWith("XSRF-TOKEN="))
                    ?.slice("XSRF-TOKEN=".length);

                if (csrfToken) {
                    options.headers = new Headers(options.headers);

                    options.headers.set("X-XSRF-TOKEN", decodeURIComponent(csrfToken));
                }
            }
        }
    });
};