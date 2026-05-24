import React, { useState } from "react";
import { BrainCircuit, Sparkles } from "lucide-react";


export default function AiConsole({ answer, onAsk, loading, matchedCount }) {
  const [query, setQuery] = useState("");

  const handleSubmit = async (event) => {
    event.preventDefault();
    if (!query.trim()) return;
    await onAsk(query);
  };

  return (
    <section className="glass-panel rounded-[2rem] p-5">
      <div className="flex items-center gap-3">
        <div className="rounded-2xl bg-cyan-300/15 p-3 text-cyan-100">
          <BrainCircuit size={20} />
        </div>
        <div>
          <p className="text-sm uppercase tracking-[0.28em] text-cyan-200/70">AI Retrieval</p>
          <h2 className="font-display text-2xl text-white">Ask your memory base</h2>
        </div>
      </div>

      <form onSubmit={handleSubmit} className="mt-5 flex flex-col gap-3">
        <textarea
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          rows={3}
          placeholder='Ask things like "What did I note about Spring Boot?" or "Summarize last week notes."'
          className="w-full rounded-3xl border border-white/10 bg-slate-900/60 px-4 py-4 outline-none focus:border-cyan-300/60"
        />
        <button
          className="inline-flex items-center justify-center gap-2 rounded-2xl bg-orange-400 px-5 py-3 font-semibold text-slate-950 transition hover:bg-orange-300 disabled:cursor-not-allowed disabled:opacity-70"
          disabled={loading}
        >
          <Sparkles size={18} />
          {loading ? "Thinking..." : "Run AI Search"}
        </button>
      </form>

      <div className="mt-5 rounded-[1.5rem] border border-white/10 bg-slate-900/65 p-4">
        <p className="text-xs uppercase tracking-[0.24em] text-slate-400">Response</p>
        <p className="mt-3 whitespace-pre-wrap text-sm leading-7 text-slate-200">
          {answer?.answer || "AI answers will appear here with matched memory context."}
        </p>
        {answer && (
          <p className="mt-4 text-xs text-cyan-100">
            {answer.aiGenerated ? "OpenAI response" : "Fallback summary"} • {matchedCount} matched memories
          </p>
        )}
      </div>
    </section>
  );
}
