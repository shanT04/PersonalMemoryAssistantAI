import React from 'react';
export default function AuthShell({ title, subtitle, children, sideText }) {
  return (
    <div className="grid min-h-screen lg:grid-cols-[1.15fr_0.85fr]">
      <div className="relative hidden overflow-hidden bg-slate-950 lg:block">
        <div className="absolute inset-0 bg-[radial-gradient(circle_at_20%_20%,rgba(125,211,252,0.22),transparent_28%),radial-gradient(circle_at_80%_30%,rgba(217,249,157,0.12),transparent_22%),radial-gradient(circle_at_60%_80%,rgba(249,115,22,0.18),transparent_24%)]" />
        <div className="relative flex h-full flex-col justify-between p-12">
          <div>
            <p className="font-display text-sm uppercase tracking-[0.35em] text-cyan-200/70">Personal Memory Assistant AI</p>
            <h1 className="mt-6 max-w-xl font-display text-5xl leading-tight text-white">
              Save what matters. Ask for it naturally later.
            </h1>
          </div>
          <div className="glass-panel max-w-xl rounded-3xl p-6 shadow-glow">
            <p className="text-lg text-slate-200">{sideText}</p>
          </div>
        </div>
      </div>
      <div className="flex items-center justify-center p-6 lg:p-10">
        <div className="glass-panel w-full max-w-md rounded-[2rem] p-8 shadow-2xl">
          <p className="font-display text-sm uppercase tracking-[0.3em] text-cyan-200/70">Secure Workspace</p>
          <h2 className="mt-3 font-display text-3xl text-white">{title}</h2>
          <p className="mt-2 text-sm text-slate-300">{subtitle}</p>
          <div className="mt-8">{children}</div>
        </div>
      </div>
    </div>
  );
}
