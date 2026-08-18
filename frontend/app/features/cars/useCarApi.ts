import { usePrivateApi } from "~/composables/api/client/usePrivateApi";
import type { Page } from "~/types/page";
import type {
  Car,
  CreateCarRequest,
  UpdateCarRequest,
} from "~/features/cars/car";

export const useCarApi = () => {
  const usePrivate = usePrivateApi();

  return {
    get: (page?: number, q?: string) => {
      const params = new URLSearchParams();

      if (page) {
        params.set("page", page.toString());
      }

      if (q) {
        params.set("q", q);
      }

      return usePrivate.get<Page<Car>>(`/cars?${params}`);
    },
    getById: (id: string) => usePrivate.get<Car>(`/cars/${id}`),

    post: (body: CreateCarRequest) => usePrivate.post<Car>("/cars", body),
    put: (id: string, body: UpdateCarRequest) =>
      usePrivate.put<Car>(`/cars/${id}`, body),
    delete: (id: string) => usePrivate.delete<void>(`/cars/${id}`),
  };
};

