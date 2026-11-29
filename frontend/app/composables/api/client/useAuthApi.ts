import type { Login, Register } from "~/types/auth";
import { useHttpClient } from "./useHttpClient";
import type { User } from "~/features/users/user";

export const useAuthApi = () => {
  const client = useHttpClient();

  return {
    login: (body: Login) =>
      client<User>("/auth/login", {
        method: "POST",
        body,
      }),

    register: (body: Register) =>
      client<User>("/auth/register", {
        method: "POST",
        body,
      }),

    refresh: () =>
      client("/auth/refresh", {
        method: "POST",
      }),

    logout: () =>
      client("/auth/logout", {
        method: "POST",
      }),

    csrf: () =>
      client("/auth/csrf", {
        method: "GET"
      }),
  };
};
