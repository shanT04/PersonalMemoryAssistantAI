import axios from "axios";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "http://localhost:8081/api/v1"
});

api.interceptors.request.use((config) => {
  const raw = localStorage.getItem("pmaai-auth");
  if (raw) {
    const auth = JSON.parse(raw);
    if (auth.token) {
      config.headers.Authorization = `Bearer ${auth.token}`;
    }
  }
  return config;
});

export default api;
