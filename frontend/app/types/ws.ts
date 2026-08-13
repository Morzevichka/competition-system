export interface WebSocketEvent<T> {
    type: string
    data: T
}