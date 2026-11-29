import type { Client, IMessage, StompSubscription } from '@stomp/stompjs';

type Callbacks = {
    onConnect: () => void;
    onWebSocketClose: () => void;
    onStompError: (frame: { headers: Record<string, string> }) => void;
};

export function createWebSocketConnection(
    createClient: (callbacks: Callbacks) => Client,
    setConnected: (value: boolean) => void,
    reportError: (message: string) => void,
    timeoutMs = 10000,
) {
    let client: Client | undefined;
    let pending: Promise<void> | undefined;
    let resolvePending: (() => void) | undefined;
    let rejectPending: ((error: Error) => void) | undefined;
    let timer: ReturnType<typeof setTimeout> | undefined;
    let nextId = 0;
    const subscriptions = new Map<string, {
        destination: string;
        callback: (message: IMessage) => void;
        onReady?: () => void | Promise<void>;
        active?: StompSubscription;
    }>();

    function settle(error?: Error) {
        clearTimeout(timer);
        const resolve = resolvePending;
        const reject = rejectPending;
        pending = undefined;
        resolvePending = undefined;
        rejectPending = undefined;
        if (error) reject?.(error); else resolve?.();
    }

    function attach(entry: typeof subscriptions extends Map<string, infer T> ? T : never) {
        entry.active = client!.subscribe(entry.destination, entry.callback);
        // Every new session reloads the HTTP snapshot to recover missed events.
        Promise.resolve().then(() => entry.onReady?.()).catch(() => {
            reportError('Не удалось обновить данные после подключения. Обновите страницу.');
        });
    }

    function connect(): Promise<void> {
        if (client?.connected) return Promise.resolve();
        if (pending) return pending;
        const promise = new Promise<void>((resolve, reject) => {
            resolvePending = resolve;
            rejectPending = reject;
        });
        pending = promise;
        timer = setTimeout(() => settle(new Error('Нет соединения с сервером. Повторное подключение выполняется автоматически.')), timeoutMs);
        if (!client) {
            client = createClient({
                onConnect() {
                    setConnected(true);
                    for (const entry of subscriptions.values()) attach(entry);
                    settle();
                },
                onWebSocketClose() {
                    setConnected(false);
                    for (const entry of subscriptions.values()) entry.active = undefined;
                },
                onStompError(frame) {
                    const message = frame.headers.message || 'Ошибка соединения с сервером';
                    reportError(message);
                    settle(new Error(message));
                },
            });
        }
        if (!client.active) client.activate();
        return promise;
    }

    function subscribe(destination: string, callback: (message: IMessage) => void,
                       onReady?: () => void | Promise<void>): StompSubscription {
        const id = 'subscription-' + nextId++;
        const entry = { destination, callback, onReady, active: undefined as StompSubscription | undefined };
        subscriptions.set(id, entry);
        if (client?.connected) attach(entry);
        return {
            id,
            unsubscribe() {
                if (client?.connected) entry.active?.unsubscribe();
                subscriptions.delete(id);
            },
        };
    }

    function send(destination: string, body: unknown) {
        if (!client?.connected) throw new Error('Нет соединения с сервером. Изменение не сохранено.');
        client.publish({ destination, body: JSON.stringify(body) });
    }

    async function disconnect() {
        const previous = client;
        client = undefined;
        setConnected(false);
        settle(new Error('Соединение закрыто'));
        for (const entry of subscriptions.values()) entry.active = undefined;
        await previous?.deactivate();
    }

    return { connect, subscribe, send, disconnect };
}
