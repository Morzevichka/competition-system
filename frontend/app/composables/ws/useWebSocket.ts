import { Client, type IMessage, type StompSubscription } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import type { WebSocketEvent } from "~/types/ws";

export const useWebSocket = () => {
    const client = useState<Client | null>("ws-client", () => null);
    const connected = useState<boolean>("ws-connected", () => false);

    const connect = () => {
        return new Promise<void>((resolve) => {
            if (client.value?.connected) {
                return ;
            }

            const stompClient = new Client({
                webSocketFactory: () => new SockJS(
                    'http://localhost:8081/ws'
                ),

                reconnectDelay: 5000,

                debug: (str) => {
                    console.log("STOMP", str);
                },

                onConnect() {
                    connected.value = true;
                    console.log("WebSocket connected");
                    resolve();
                },

                onDisconnect() {
                    connected.value = false;
                    console.log("WebSocket disconnected");
                },

                onStompError(frame) {
                    console.error("STOMP ERROR: ", frame);
                }
            });

            client.value = stompClient;
            stompClient.activate();
        });
    };

    const subcribe = (
        destination: string,
        callback: (message: WebSocketEvent<any>) => void
    ): StompSubscription | undefined => {

        if (!client.value?.connected) {
            console.warn("WebSocket is not connected");
            return ;
        }

        return client.value.subscribe(
            destination,
            (message: IMessage) => {
                callback(JSON.parse(message.body));
            }
        );
    };

    const send = (
        destination: string, 
        body: any
    ) => {
        if (!client.value?.connected) {
            console.warn("WebSocket is not connected");
            return ;
        }

        client.value.publish({
            destination,
            body: JSON.stringify(body)
        });
    };

    const disconnect = () => {
        if (client.value) {
            client.value.deactivate();
            client.value = null;
        }

        connected.value = false;
    }

    return {
        connected,
        connect,
        disconnect,
        subcribe,
        send
    };
}