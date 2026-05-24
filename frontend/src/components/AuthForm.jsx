import React from 'react';
export default function AuthForm({ fields, onChange, onSubmit, submitLabel, footer }) {
  return (
    <form className="space-y-4" onSubmit={onSubmit}>
      {fields.map((field) => (
        <label key={field.name} className="block">
          <span className="mb-2 block text-sm text-slate-300">{field.label}</span>
          <input
            className="w-full rounded-2xl border border-white/10 bg-slate-900/70 px-4 py-3 text-white outline-none transition focus:border-cyan-300/60"
            {...field}
            onChange={onChange}
          />
        </label>
      ))}
      <button
        type="submit"
        className="w-full rounded-2xl bg-cyan-300 px-4 py-3 font-semibold text-slate-950 transition hover:bg-cyan-200"
      >
        {submitLabel}
      </button>
      {footer}
    </form>
  );
}
