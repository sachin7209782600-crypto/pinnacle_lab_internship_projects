"use client";
import React from 'react';

export default function PanelContainer({ title, subtitle, children }) {
  return (
    <main className="min-h-screen w-full bg-transparent flex items-center justify-center p-4 xl:p-6 relative z-10 font-sans select-none">
      <div className="w-full max-w-6xl bg-[#09111c]/85 border-2 border-cyan-500/25 rounded-[32px] p-6 md:p-8 backdrop-blur-lg shadow-[0_0_50px_rgba(6,182,212,0.15)] flex flex-col justify-between min-h-[620px]">
        
        {/* TOP INTERACTIVE NAVBAR */}
        <header className="flex justify-between items-center border-b border-cyan-500/10 pb-4 mb-4">
          <div className="flex items-center gap-2">
            <span className="text-cyan-400 font-black text-xl tracking-tighter">QUANYSIM</span>
            <span className="text-[8px] text-cyan-400/60 font-mono border border-cyan-500/30 px-1 rounded">GLOBAL_SYS</span>
          </div>
          <nav className="hidden md:flex items-center gap-6 text-xs font-mono text-slate-400">
            {['History', 'Flying Jets', 'News', 'Contact'].map(link => (
              <span key={link} className="hover:text-cyan-400 cursor-pointer transition">{link}</span>
            ))}
          </nav>
          <div className="flex items-center gap-3 font-mono text-xs">
            <span className="text-slate-400 cursor-pointer">Sign In</span>
            <span className="bg-cyan-500 text-slate-950 px-4 py-1.5 rounded-full font-bold shadow-[0_0_15px_rgba(6,182,212,0.35)]">Sign up</span>
          </div>
        </header>

        {/* BODY WRAP */}
        <div className="flex-grow flex flex-col justify-between pt-2">
          {children}
        </div>

        {/* FOOTER LABEL */}
        <footer className="border-t border-cyan-500/5 pt-3 mt-4 flex justify-between items-center text-[10px] font-mono text-slate-500">
          <span>STATUS: ACTIVE // CONNECTED</span>
          <span className="text-cyan-400/60 uppercase">{subtitle}</span>
        </footer>
      </div>
    </main>
  );
}

export const inputFieldStyle = "bg-[#04080e] border border-cyan-500/20 focus:border-cyan-400 rounded-xl p-3 w-full text-slate-200 placeholder-slate-700 text-sm font-mono tracking-wide text-center outline-none transition";
export const mainActionBtnStyle = "w-full py-3.5 rounded-xl bg-cyan-500 hover:bg-cyan-400 text-slate-950 text-xs font-black tracking-widest uppercase transition-all duration-150 shadow-[0_0_20px_rgba(6,182,212,0.4)]";