export const useDisplayUtils = () => {
    const formatId = (id: string) => {
        return id.slice(0, 6) + '...';
    };

    const formatDate = (value: string, time: boolean = true) => {
        const date = new Date(value);
        return time ? date.toLocaleString("ru-RU") : date.toLocaleDateString("ru-RU")
    }

    const formatNames = (firstName: string | undefined, lastName: string | undefined) => {
        return `${lastName} ${firstName}`;
    };

    return { formatId, formatDate, formatNames };
}