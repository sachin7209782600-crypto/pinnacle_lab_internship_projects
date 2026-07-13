"use client";
import React, { useState } from 'react';
import { useRouter } from 'next/navigation';
import GlobalFlyingPlane from './GlobalFlyingPlane';

const inputFieldStyle = "bg-[#04080e] border border-cyan-500/20 focus:border-cyan-400 rounded-xl p-3 w-full text-slate-200 placeholder-slate-700 text-sm font-mono tracking-wide text-center outline-none transition appearance-none cursor-pointer";

export default function Home() {
  const router = useRouter();

  const [origin, setOrigin] = useState("DEL");
  const [destination, setDestination] = useState("JFK");
  const [passengers, setPassengers] = useState("1");
  const [cabinClass, setCabinClass] = useState("Business");

  const handleNavClick = (menuItem) => {
    alert(`System Routing Context: Transferring to ${menuItem} subsystem terminal...`);
  };

  return (
    <>
      <GlobalFlyingPlane />

      <main className="min-h-screen w-full bg-transparent flex items-center justify-center p-4 xl:p-6 relative z-10 font-sans select-none">
        <div className="w-full max-w-6xl bg-[#09111c]/85 border-2 border-cyan-500/25 rounded-[32px] p-6 md:p-8 backdrop-blur-lg shadow-[0_0_50px_rgba(6,182,212,0.15)] flex flex-col justify-between min-h-[620px]">

          <header className="flex justify-between items-center border-b border-cyan-500/10 pb-4 mb-4">
            <div className="flex items-center gap-2 cursor-pointer" onClick={() => router.refresh()}>
              <span className="text-cyan-400 font-black text-xl tracking-tighter">QUANYSIM</span>            </div>
            <nav className="hidden md:flex items-center gap-6 text-xs font-mono text-slate-400">
              {['History', 'Flying Jets', 'News', 'Contact'].map(link => (
                <span key={link} onClick={() => handleNavClick(link)} className="hover:text-cyan-400 cursor-pointer transition duration-150">{link}</span>
              ))}
            </nav>
            <div className="flex items-center gap-3 font-mono text-xs">
              <span className="text-slate-400 cursor-pointer hover:text-slate-200 transition" onClick={() => handleNavClick('Sign In')}>Sign In</span>
              <span className="bg-cyan-500 text-slate-950 px-4 py-1.5 rounded-full font-bold shadow-[0_0_15px_rgba(6,182,212,0.35)] cursor-pointer hover:bg-cyan-400 transition" onClick={() => handleNavClick('Sign Up')}>Sign up</span>
            </div>
          </header>

          <div className="flex-grow grid grid-cols-1 lg:grid-cols-12 gap-8 items-center my-auto w-full pt-2">

            {/* LEFT COMPARTMENT: MOUNTING YOUR PUBLIC/SPHERE.SVG ASSET */}
            <div className="lg:col-span-5 flex justify-center items-center relative min-h-[300px]">
              <div className="relative w-72 h-72 flex items-center justify-center">
                <div className="absolute w-72 h-72 border border-cyan-500/10 rounded-full animate-pulse" />
                <div className="absolute w-64 h-64 border-2 border-dashed border-cyan-500/20 rounded-full animate-spin [animation-duration:120s]" />

                {/* Object deployment forces explicit native vector parsing */}
                <object
                  data="/svg sphere.svg"
                  type="image/svg+xml"
                  className="w-56 h-56 object-contain opacity-85 filter drop-shadow-[0_0_20px_rgba(6,182,212,0.3)] select-none pointer-events-none"
                >
                  <img src="/svg sphere.svg" alt="3D Sphere Terminal Telemetry" className="w-56 h-56" />
                </object>
              </div>

              <div className="absolute top-2 left-6 text-white-500/30 font-mono text-[8px] tracking-tight">LAT: 28° 37&apos; N</div>
              <div className="absolute bottom-2 right-6 text-white-500/30 font-mono text-[8px] tracking-tight">LON: 77° 13&apos; E</div>
            </div>

            <div className="lg:col-span-7 max-w-lg w-full mx-auto space-y-6 bg-[#04080e]/40 p-6 rounded-3xl border border-cyan-500/10 backdrop-blur-sm relative z-20">
              <div className="text-center space-y-1">
                <h2 className="text-slate-100 text-3xl font-black tracking-tight uppercase">SEARCH FLIGHTS</h2>
                <p className="text-[10px] font-mono text-cyan-400/50 tracking-wider uppercase">Global Vector Space Navigation Engine</p>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 items-center relative pt-2">
                <div className="space-y-1.5">
                  <label className="text-[9px] font-mono text-slate-500 uppercase block pl-1">Origin Node</label>
                  <input type="text" value={origin} onChange={(e) => setOrigin(e.target.value.toUpperCase())} className={inputFieldStyle} />
                </div>
                <div className="space-y-1.5">
                  <label className="text-[9px] font-mono text-slate-500 uppercase block pl-1">Destination Node</label>
                  <input type="text" value={destination} onChange={(e) => setDestination(e.target.value.toUpperCase())} className={inputFieldStyle} />
                </div>

                <button
                  onClick={() => { const temp = origin; setOrigin(destination); setDestination(temp); }}
                  className="hidden sm:flex absolute left-1/2 top-[64%] -translate-x-1/2 -translate-y-1/2 bg-[#050b14] border-2 border-cyan-500/40 rounded-full w-7 h-7 items-center justify-center text-[10px] text-cyan-400 font-mono font-black shadow-[0_0_10px_rgba(6,182,212,0.4)] z-10 active:scale-95 transition"
                >
                  to
                </button>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div className="space-y-1">
                  <label className="text-[9px] font-mono text-slate-500 uppercase block pl-1">Count</label>
                  <select value={passengers} onChange={(e) => setPassengers(e.target.value)} className={inputFieldStyle}>
                    <option value="1" className="bg-[#09111c]">1 Passenger</option>
                    <option value="2" className="bg-[#09111c]">2 Passengers</option>
                    <option value="3" className="bg-[#09111c]">3 Passengers</option>
                    <option value="4" className="bg-[#09111c]">4+ Passengers</option>
                  </select>
                </div>
                <div className="space-y-1">
                  <label className="text-[9px] font-mono text-slate-500 uppercase block pl-1">Tier Class</label>
                  <select value={cabinClass} onChange={(e) => setCabinClass(e.target.value)} className={inputFieldStyle}>
                    <option value="Economy" className="bg-[#09111c]">Economy Class</option>
                    <option value="Business" className="bg-[#09111c]">Business Class</option>
                    <option value="First" className="bg-[#09111c]">First Class</option>
                  </select>
                </div>
              </div>

              <div className="pt-2">
                <button
                  onClick={() => router.push('/results')}
                  className="w-full py-4 rounded-xl text-xs font-black tracking-widest uppercase transition-all bg-[#04080e] border-2 cursor-pointer relative overflow-hidden active:scale-[0.99]
                    [animation:rgbGlow_5s_linear_infinite]
                    [--tw-shadow-color:rgba(6,182,212,0.15)]"
                  style={{
                    backgroundImage: 'linear-gradient(90deg, #ff0055, #00ffcc, #0066ff, #ffcc00, #ff0055)',
                    backgroundSize: '200% auto',
                    WebkitBackgroundClip: 'border-box'
                  }}
                >
                  <span className="text-transparent bg-clip-text font-black tracking-widest uppercase block"
                    style={{
                      backgroundImage: 'linear-gradient(90deg, #ff0055, #00ffcc, #0066ff, #ffcc00, #ff0055)',
                      backgroundSize: '300% 300%',
                      animation: 'rgbTextSpectrum 3s ease infinite'
                    }}
                  >
                    Execute Flight Search
                  </span>
                </button>
              </div>
            </div>

          </div>

          <footer className="border-t border-cyan-500/5 pt-3 mt-4 flex justify-between items-center text-[10px] font-mono text-slate-500">
            <span></span>
            <span className="text-cyan-400/60 uppercase">Search Dashboard</span>
          </footer>

        </div>
      </main>

      <style>{`
        @keyframes rgbGlow {
          0% { border-color: #ff0055; box-shadow: 0 0 20px rgba(255, 0, 85, 0.4); }
          25% { border-color: #00ffcc; box-shadow: 0 0 20px rgba(0, 255, 204, 0.4); }
          50% { border-color: #0066ff; box-shadow: 0 0 20px rgba(0, 102, 255, 0.4); }
          75% { border-color: #ffcc00; box-shadow: 0 0 20px rgba(255, 204, 0, 0.4); }
          100% { border-color: #ff0055; box-shadow: 0 0 20px rgba(255, 0, 85, 0.4); }
        }
        @keyframes rgbTextSpectrum {
          0% { background-position: 0% 50%; }
          50% { background-position: 100% 50%; }
          100% { background-position: 0% 50%; }
        }
      `}</style>
    </>
  );
}