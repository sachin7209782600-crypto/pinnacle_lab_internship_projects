"use client";
import React, { useState } from 'react';
import { useRouter } from 'next/navigation';
import GlobalFlyingPlane from '../GlobalFlyingPlane';
import PanelContainer, { mainActionBtnStyle } from '../PanelContainer';

export default function Results() {
  const router = useRouter();
  const [selected, setSelected] = useState(0);

  return (
    <>
      <GlobalFlyingPlane />
      <PanelContainer title="Flight Results Grid" subtitle=" Results Grid">
        <div className="space-y-6 my-auto">
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            {[...Array(6)].map((_, i) => {
              const isSelected = selected === i;
              return (
                <button
                  key={i}
                  onClick={() => setSelected(i)}
                  className={`p-4 rounded-2xl transition-all duration-150 flex flex-col justify-between h-32 text-left w-full border-2 ${
                    isSelected
                      ? 'bg-cyan-950/30 border-cyan-400 shadow-[0_0_20px_rgba(6,182,212,0.3)]'
                      : 'bg-[#04080e]/90 border-cyan-500/10 hover:border-cyan-500/20'
                  }`}
                >
                  <div className="flex justify-between items-center w-full border-b border-cyan-500/5 pb-1">
                    <span className="text-[9px] text-slate-500 font-mono">ID  QA-00{i+1}</span>
                    {isSelected && <span className="text-[8px] bg-cyan-400 text-slate-950 font-mono px-1 rounded uppercase font-bold">ACTIVE</span>}
                  </div>
                  <div className="text-xl font-black font-mono text-slate-200 tracking-wide py-1">DELHI ➔ LONDON</div>
                  <div className="text-[11px] text-cyan-400 font-mono font-bold flex justify-between w-full">
                    <span>$1,420.00</span>
                    <span className="text-slate-500 font-normal"> 08:00 AM</span>
                  </div>
                </button>
              );
            })}
          </div>
          <div className="max-w-xs ml-auto pt-4">
            <button onClick={() => router.push('/seats')} className={mainActionBtnStyle}>
              Select Flight 
            </button>
          </div>
        </div>
      </PanelContainer>
    </>
  );
}