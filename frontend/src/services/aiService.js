import api from "./api";

export async function askAi(query) {
  const { data } = await api.post("/ai/search", { query });
  return data;
}

export async function fetchHistory(page = 0, size = 6) {
  const { data } = await api.get("/ai/history", { params: { page, size } });
  return data;
}
