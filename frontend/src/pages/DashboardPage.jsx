import React from 'react';
import { startTransition, useDeferredValue, useEffect, useState } from "react";
import AiConsole from "../components/AiConsole";
import MemoryForm from "../components/MemoryForm";
import MemoryTimeline from "../components/MemoryTimeline";
import Sidebar from "../components/Sidebar";
import { useAuth } from "../context/AuthContext";
import { askAi, fetchHistory } from "../services/aiService";
import { createMemory, deleteMemory, fetchMemories, searchKeyword, updateMemory } from "../services/memoryService";

export default function DashboardPage() {
  const { user, logout } = useAuth();
  const [memories, setMemories] = useState([]);
  const [history, setHistory] = useState([]);
  const [selectedTag, setSelectedTag] = useState("");
  const [editingMemory, setEditingMemory] = useState(null);
  const [keyword, setKeyword] = useState("");
  const [aiAnswer, setAiAnswer] = useState(null);
  const [loadingAi, setLoadingAi] = useState(false);
  const deferredKeyword = useDeferredValue(keyword);

  const tags = [...new Set(memories.flatMap((memory) => memory.tagList || []))].sort((a, b) => a.localeCompare(b));

  const loadDashboard = async (tag = "") => {
    const [memoryData, historyData] = await Promise.all([
      fetchMemories({ page: 0, size: 12, tag }),
      fetchHistory()
    ]);
    setMemories(memoryData.content);
    setHistory(historyData.content);
  };

  useEffect(() => {
    loadDashboard(selectedTag);
  }, [selectedTag]);

  useEffect(() => {
    const runSearch = async () => {
      if (!deferredKeyword.trim()) {
        loadDashboard(selectedTag);
        return;
      }
      const result = await searchKeyword(deferredKeyword);
      startTransition(() => setMemories(result));
    };
    runSearch();
  }, [deferredKeyword, selectedTag]);

  const handleMemorySubmit = async (payload) => {
    if (editingMemory) {
      await updateMemory(editingMemory.id, payload);
      setEditingMemory(null);
    } else {
      await createMemory(payload);
    }
    await loadDashboard(selectedTag);
  };

  const handleDeleteMemory = async (id) => {
    await deleteMemory(id);
    await loadDashboard(selectedTag);
  };

  const handleAskAi = async (query) => {
    setLoadingAi(true);
    try {
      const answer = await askAi(query);
      setAiAnswer(answer);
      await loadDashboard(selectedTag);
    } finally {
      setLoadingAi(false);
    }
  };

  return (
    <div className="mx-auto grid min-h-screen max-w-[1600px] gap-6 p-4 lg:grid-cols-[300px_1fr] lg:p-6">
      <Sidebar
        user={user}
        tags={tags}
        selectedTag={selectedTag}
        onSelectTag={setSelectedTag}
        history={history}
        onLogout={logout}
      />

      <main className="grid gap-6 xl:grid-cols-[0.92fr_1.08fr]">
        <div className="space-y-6">
          <MemoryForm editingMemory={editingMemory} onSubmit={handleMemorySubmit} onCancel={() => setEditingMemory(null)} />
          <AiConsole
            answer={aiAnswer}
            onAsk={handleAskAi}
            loading={loadingAi}
            matchedCount={aiAnswer?.matchedMemories?.length || 0}
          />
        </div>

        <MemoryTimeline
          memories={memories}
          keyword={keyword}
          onKeywordChange={setKeyword}
          onEdit={setEditingMemory}
          onDelete={handleDeleteMemory}
        />
      </main>
    </div>
  );
}
