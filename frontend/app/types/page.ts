export interface Page<T> {
    items: T[]
    total: number
    page: number
    size: number
    total_pages: number
}

export interface PageInfo {
    total: number
    page: number
    size: number
    total_pages: number
}

export interface ListResponse<T> {
    items: T[]
}