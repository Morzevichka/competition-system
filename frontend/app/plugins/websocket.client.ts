import { useWebSocket } from "~/composables/ws/useWebSocket";

export default defineNuxtPlugin(async () => {
    const ws = useWebSocket();

    await ws.connect();

    window.addEventListener("beforeunload", () => {
        ws.disconnect();
    });
})
