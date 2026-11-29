import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import type { WebSocketEvent } from '~/types/ws';
import { createWebSocketConnection } from '~/utils/websocketConnection';

export const useWebSocket = () => {
    const app = useNuxtApp();
    const config = useRuntimeConfig();
    const connected = useState<boolean>('ws-connected', () => false);
    const error = useState<string | null>('ws-error', () => null);
    // Keep transport objects out of Nuxt's serializable useState payload.
    const runtime = app as typeof app & {
        competitionWebSocket?: ReturnType<typeof createWebSocketConnection>;
    };
    if (import.meta.client && !runtime.competitionWebSocket) {
        runtime.competitionWebSocket = createWebSocketConnection(
            callbacks => new Client({
                ...callbacks,
                webSocketFactory: () => new SockJS(config.public.wsUrl),
                reconnectDelay: 5000,
            }),
            value => { connected.value = value; if (value) error.value = null; },
            message => { error.value = message; },
        );
    }
    const connection = runtime.competitionWebSocket;
    return {
        connected,
        error,
        connect: () => connection?.connect() ?? Promise.resolve(),
        disconnect: () => connection?.disconnect(),
        // Preserve the existing public name used by competition views.
        subcribe: (destination: string, callback: (event: WebSocketEvent<any>) => void,
                   onReady?: () => void | Promise<void>) => connection?.subscribe(
            destination, message => callback(JSON.parse(message.body)), onReady,
        ),
        send: (destination: string, body: unknown) => {
            if (!connection) throw new Error('Нет соединения с сервером');
            connection.send(destination, body);
        },
    };
};
