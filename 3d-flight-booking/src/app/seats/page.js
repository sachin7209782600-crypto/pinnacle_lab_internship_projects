"use client";
import React, { useState } from 'react';
import { useRouter } from 'next/navigation';
import GlobalFlyingPlane from '../GlobalFlyingPlane';
import PanelContainer, { mainActionBtnStyle } from '../PanelContainer';

export default function Seats() {
  const router = useRouter();
  const [seat, setSeat] = useState('3B');

  return (
    <>
      <GlobalFlyingPlane />
      <PanelContainer title="3D Cabin Seat Picker" subtitle="Cabin Seat Picker">
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 my-auto items-stretch">
          
          <div className="bg-[#04080e]/90 border border-cyan-500/10 rounded-2xl p-5 space-y-4 flex flex-col justify-center">
            <div>
              <label className="text-[9px] font-mono text-slate-500 block mb-1">SELECTED CONFIG</label>
              <div className="bg-[#09111c] border border-cyan-500/20 p-3 rounded-xl text-center font-mono text-2xl font-black text-cyan-400">{seat}</div>
            </div>
            <div>
              <label className="text-[9px] font-mono text-slate-500 block mb-1">CABIN DECK</label>
              <select className="w-full bg-[#09111c] border border-cyan-500/20 rounded-xl p-3 text-xs font-mono text-slate-300 outline-none"><option>Business Section Grid</option></select>
            </div>
          </div>

          <div className="lg:col-span-2 bg-[#04080e]/50 border border-cyan-500/10 rounded-2xl p-6 flex flex-col justify-between min-h-[260px]">
            <div className="text-center text-[9px] font-mono text-cyan-400/30 border-b border-cyan-500/5 pb-2"></div>
            <div className="grid grid-cols-4 gap-3 max-w-sm mx-auto my-auto w-full">
              {['1A', '1B', '2A', '2B', '3A', '3B', '4A', '4B'].map((s) => (
                <button 
                  key={s}
                  onClick={() => setSeat(s)}
                  className={`py-4 text-xs font-mono font-black rounded-xl border-2 transition-all ${
                    seat === s 
                      ? 'bg-cyan-100 text-slate-950 border-cyan-200 shadow-[0_0_20px_rgba(6,182,212,0.4)]' 
                      : 'bg-[#09111c] text-slate-400 border-cyan-500/10 hover:border-cyan-500/20'
                  }`}
                >
                  {s}
                </button>
              ))}
            </div>
          </div>

        </div>
        <div className="max-w-xs ml-auto pt-6">
          <button onClick={() => router.push('/checkout')} className={mainActionBtnStyle}>
            -LOCK YOUR SEAT-
          </button>
        </div>
      </PanelContainer>
    </>
  );
}