import axios from "axios";
import { tokenStorage } from "../utils/tokenStorage";

const globalAxios = axios.create({
  baseURL: import.meta.env.VITE_API_SERVER_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

globalAxios.interceptors.request.use((config) => {
  const token = tokenStorage.getAccess();
  if (token) config.headers.Authorization = `Bearer ${token}`;

  return config;
});

export default globalAxios;
