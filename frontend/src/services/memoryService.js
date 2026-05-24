import api from "./api";

export async function fetchMemories({ page = 0, size = 8, tag = "" } = {}) {
  const { data } = await api.get("/memories", { params: { page, size, tag: tag || undefined } });
  return data;
}

export async function createMemory(payload) {
  const { data } = await api.post("/memories", payload);
  return data;
}

export async function updateMemory(id, payload) {
  const { data } = await api.put(`/memories/${id}`, payload);
  return data;
}

export async function deleteMemory(id) {
  await api.delete(`/memories/${id}`);
}

export async function searchKeyword(keyword) {
  const { data } = await api.get("/memories/search", { params: { keyword } });
  return data;
}
