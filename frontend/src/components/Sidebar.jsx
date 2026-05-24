import React from 'react';
import { BrainCircuit, Clock3, LogOut, Tags } from "lucide-react";

export default function Sidebar({ user, tags, selectedTag, onSelectTag, history, onLogout }) {
  return (
    <aside className="glass-panel flex h-full flex-col gap-6 rounded-[2rem] p-5">
      <div>
        <p className="text-sm uppercase tracking-[0.28em] text-cyan-200/70">Memory Vault</p>
        <h1 className="mt-3 font-display text-2xl text-white">{user?.name}</h1>
        <p className="text-sm text-slate-300">{user?.email}</p>
      </div>

      <section className="rounded-3xl bg-slate-900/70 p-4">
        <div className="mb-3 flex items-center gap-2 text-sm text-cyan-100">
          <Tags size={16} />
          <span>Categories</span>
        </div>
        <button
          onClick={() => onSelectTag("")}
          className={`mb-2 w-full rounded-2xl px-3 py-2 text-left text-sm ${selectedTag === "" ? "bg-cyan-300 text-slate-950" : "bg-white/5 text-slate-200"}`}
        >
          All memories
        </button>
        <div className="space-y-2">
          {tags.map((tag) => (
            <button
              key={tag}
              onClick={() => onSelectTag(tag)}
              className={`w-full rounded-2xl px-3 py-2 text-left text-sm ${selectedTag === tag ? "bg-cyan-300 text-slate-950" : "bg-white/5 text-slate-200 hover:bg-white/10"}`}
            >
              #{tag}
            </button>
          ))}
        </div>
      </section>

      <section className="rounded-3xl bg-slate-900/70 p-4">
        <div className="mb-3 flex items-center gap-2 text-sm text-cyan-100">
          <BrainCircuit size={16} />
          <span>Recent AI Answers</span>
        </div>
        <div className="space-y-3">
          {history.slice(0, 4).map((item) => (
            <div key={item.id} className="rounded-2xl border border-white/5 bg-white/5 p-3">
              <p className="text-sm font-semibold text-white">{item.query}</p>
              <p className="mt-1 line-clamp-3 text-xs text-slate-300">{item.aiResponse}</p>
            </div>
          ))}
        </div>
      </section>

      <button
        onClick={onLogout}
        className="mt-auto flex items-center justify-center gap-2 rounded-2xl border border-orange-300/40 bg-orange-400/10 px-4 py-3 text-orange-100 transition hover:bg-orange-400/20"
      >
        <LogOut size={16} />
        Logout
      </button>
    </aside>
  );
}
