import React from 'react';
import { useEffect, useState } from "react";

const initialState = { title: "", content: "", tags: "" };

export default function MemoryForm({ editingMemory, onSubmit, onCancel }) {
  const [form, setForm] = useState(initialState);

  useEffect(() => {
    if (editingMemory) {
      setForm({
        title: editingMemory.title,
        content: editingMemory.content,
        tags: editingMemory.tags
      });
      return;
    }
    setForm(initialState);
  }, [editingMemory]);

  const handleSubmit = async (event) => {
    event.preventDefault();
    await onSubmit(form);
    setForm(initialState);
  };

  return (
    <form className="glass-panel rounded-[2rem] p-5" onSubmit={handleSubmit}>
      <div className="mb-4 flex items-center justify-between">
        <div>
          <p className="text-sm uppercase tracking-[0.28em] text-cyan-200/70">Capture</p>
          <h2 className="mt-2 font-display text-2xl">{editingMemory ? "Edit Memory" : "New Memory"}</h2>
        </div>
        {editingMemory && (
          <button type="button" onClick={onCancel} className="rounded-full border border-white/10 px-4 py-2 text-sm text-slate-300">
            Cancel
          </button>
        )}
      </div>
      <div className="space-y-4">
        <input
          value={form.title}
          name="title"
          onChange={(e) => setForm({ ...form, title: e.target.value })}
          placeholder="Memory title"
          className="w-full rounded-2xl border border-white/10 bg-slate-900/60 px-4 py-3 outline-none focus:border-cyan-300/60"
        />
        <textarea
          value={form.content}
          name="content"
          rows={5}
          onChange={(e) => setForm({ ...form, content: e.target.value })}
          placeholder="Write your notes, reflections, tasks, or snippets..."
          className="w-full rounded-2xl border border-white/10 bg-slate-900/60 px-4 py-3 outline-none focus:border-cyan-300/60"
        />
        <input
          value={form.tags}
          name="tags"
          onChange={(e) => setForm({ ...form, tags: e.target.value })}
          placeholder="tags: work, spring boot, learning"
          className="w-full rounded-2xl border border-white/10 bg-slate-900/60 px-4 py-3 outline-none focus:border-cyan-300/60"
        />
      </div>
      <button className="mt-5 rounded-2xl bg-cyan-300 px-5 py-3 font-semibold text-slate-950 transition hover:bg-cyan-200">
        {editingMemory ? "Update Memory" : "Save Memory"}
      </button>
    </form>
  );
}
