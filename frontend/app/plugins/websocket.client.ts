import { useWebSocket } from '~/composables/ws/useWebSocket';
import { useAuthStore } from '~/store/auth';

export default defineNuxtPlugin(() => {
    const ws = useWebSocket();
    const auth = useAuthStore();
    const connect = () => ws.connect().catch(error => { ws.error.value = error.message; });
    let errorsSubscription: ReturnType<typeof ws.subcribe>;
    const subscribeErrors = () => {
        errorsSubscription?.unsubscribe();
        errorsSubscription = auth.user ? ws.subcribe('/user/queue/errors', (event: any) => {
            ws.error.value = event.message;
        }) : undefined;
    };
    subscribeErrors();
    void connect();
    // A STOMP session retains the principal from its handshake.
    watch(() => auth.user?.id, async () => {
        await ws.disconnect();
        subscribeErrors();
        await connect();
    });
    window.addEventListener('beforeunload', () => { void ws.disconnect(); });
});
