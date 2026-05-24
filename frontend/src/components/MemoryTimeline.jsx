import React from 'react';
import { Pencil, Search, Trash2 } from "lucide-react";

export default function MemoryTimeline({ memories, keyword, onKeywordChange, onEdit, onDelete }) {
  return (
    <section className="glass-panel rounded-[2rem] p-5">
      <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
        <div>
          <p className="text-sm uppercase tracking-[0.28em] text-cyan-200/70">Timeline</p>
          <h2 className="mt-2 font-display text-2xl text-white">Saved memories</h2>
        </div>
        <label className="relative block md:w-72">
          <Search className="absolute left-4 top-3.5 text-slate-400" size={18} />
          <input
            value={keyword}
            onChange={(e) => onKeywordChange(e.target.value)}
            placeholder="Keyword search"
            className="w-full rounded-2xl border border-white/10 bg-slate-900/60 py-3 pl-11 pr-4 outline-none focus:border-cyan-300/60"
          />
        </label>
      </div>
      <div className="mt-6 space-y-4">
        {memories.map((memory) => (
          <article key={memory.id} className="rounded-[1.5rem] border border-white/10 bg-slate-900/65 p-5 animate-rise">
            <div className="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
              <div>
                <h3 className="font-display text-xl text-white">{memory.title}</h3>
                <p className="mt-2 whitespace-pre-wrap text-sm text-slate-300">{memory.content}</p>
                <div className="mt-4 flex flex-wrap gap-2">
                  {memory.tagList.map((tag) => (
                    <span key={tag} className="rounded-full bg-cyan-300/12 px-3 py-1 text-xs text-cyan-100">
                      #{tag}
                    </span>
                  ))}
                </div>
              </div>
              <div className="shrink-0 text-right">
                <p className="text-xs uppercase tracking-[0.22em] text-slate-400">
                  {new Date(memory.createdAt).toLocaleString()}
                </p>
                <div className="mt-4 flex justify-end gap-2">
                  <button onClick={() => onEdit(memory)} className="rounded-full border border-white/10 p-2 text-slate-300 hover:bg-white/10">
                    <Pencil size={16} />
                  </button>
                  <button onClick={() => onDelete(memory.id)} className="rounded-full border border-orange-300/30 p-2 text-orange-200 hover:bg-orange-400/10">
                    <Trash2 size={16} />
                  </button>
                </div>
              </div>
            </div>
          </article>
        ))}
        {memories.length === 0 && <p className="text-sm text-slate-400">No memories matched the current view.</p>}
      </div>
    </section>
  );
}
