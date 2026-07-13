"use client";
import React, { useState, useEffect, useRef } from 'react';
import { useRouter } from 'next/navigation';

const inputStyle = "bg-[#04080e] border border-cyan-500/20 focus:border-cyan-400 rounded-xl p-3 w-full text-slate-200 placeholder-slate-700 text-xs font-mono tracking-widest text-center outline-none transition uppercase";

function LocalFlyingPlaneBackground() {
    const fleetRef = useRef(null);

    useEffect(() => {
        const fleet = fleetRef.current;
        if (!fleet) return;
        let startTime = Date.now();

        const animate = () => {
            const t = (Date.now() - startTime) / 1000;
            const x = Math.sin(t * 0.2) * 10;
            const y = Math.cos(t * 0.3) * 5;
            fleet.style.transform = `translate(${x}px, ${y}px)`;
            requestAnimationFrame(animate);
        };

        const animationId = requestAnimationFrame(animate);
        return () => cancelAnimationFrame(animationId);
    }, []);

    return (
        <div className="fixed inset-0 pointer-events-none z-[-1] overflow-hidden bg-[#060c14]">
            <video
                autoPlay loop muted playsInline preload="auto"
                className="absolute inset-0 w-full h-full object-cover opacity-25 mix-blend-screen pointer-events-none"
                src="/flight.mp4"
            />
            <div className="absolute inset-0 opacity-10 flex items-center justify-center mix-blend-screen">
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1920 1080" className="w-full h-full text-cyan-400 stroke-current fill-none stroke-[1.5]">
                    <path d="M960,40 L1050,320 L1750,580 L1760,640 L1050,620 L1060,940 L1240,1020 L960,980 L680,1020 L860,940 L870,620 L160,640 L170,580 L870,320 Z" />
                    <circle cx="960" cy="540" r="350" strokeDasharray="10,10" />
                    <circle cx="960" cy="540" r="600" strokeDasharray="4,12" />
                    <line x1="0" y1="540" x2="1920" y2="540" strokeDasharray="20,10" />
                    <line x1="960" y1="0" x2="960" y2="1080" strokeDasharray="20,10" />
                </svg>
            </div>
            <div ref={fleetRef} className="absolute inset-0 opacity-40 mix-blend-screen">
                <svg viewBox="0 0 100 50" className="absolute top-[20%] right-[8%] w-[420px] text-cyan-400 fill-none stroke-[1]">
                    <path d="M10,25 L40,25 L80,10 L85,13 L45,28 L50,42 L65,47 L40,46 L15,49 L30,42 L32,28 Z" />
                </svg>
            </div>
        </div>
    );
}

export default function Checkout() {
    const router = useRouter();
    const [confirmed, setConfirmed] = useState(false);
    const [tokenId, setTokenId] = useState("");
    const [passkey, setPasskey] = useState("");

    return (
        <>
            {/* Safe Native App Router RGB Animation Styles */}
            <style dangerouslySetInnerHTML={{
                __html: `
        @keyframes rgbBorderSpectrum {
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
        .rgb-action-btn {
          animation: rgbBorderSpectrum 5s linear infinite;
          background: #04080e;
          border: 2px solid #ff0055;
        }
        .rgb-btn-text {
          background: linear-gradient(90deg, #ff0055, #00ffcc, #0066ff, #ffcc00, #ff0055);
          background-size: 300% 300%;
          animation: rgbTextSpectrum 3s ease infinite;
          -webkit-background-clip: text;
          -webkit-text-fill-color: transparent;
        }
      `}} />

            <LocalFlyingPlaneBackground />

            <main className="min-h-screen w-full bg-transparent flex items-center justify-center p-4 xl:p-6 relative z-10 font-sans select-none">
                <div className="w-full max-w-6xl bg-[#09111c]/85 border-2 border-cyan-500/25 rounded-[32px] p-6 md:p-8 backdrop-blur-lg shadow-[0_0_50px_rgba(6,182,212,0.15)] flex flex-col justify-between min-h-[620px]">

                    <header className="flex justify-between items-center border-b border-cyan-500/10 pb-4 mb-4">
                        <div className="flex items-center gap-2 cursor-pointer" onClick={() => router.push('/')}>
                            <span className="text-cyan-100 font-black text-xl tracking-tighter">QUANYSIM</span>
                        </div>
                        <nav className="hidden md:flex items-center gap-6 text-xs font-mono text-slate-400">
                            {['History', 'Flying Jets', 'News', 'Contact'].map(link => (
                                <span key={link} className="hover:text-cyan-400 cursor-pointer transition">{link}</span>
                            ))}
                        </nav>
                        <div className="flex items-center gap-3 font-mono text-xs">
                            <span className="text-slate-400">Sign In</span>
                            <span className="bg-cyan-500 text-slate-950 px-4 py-1.5 rounded-full font-bold shadow-[0_0_15px_rgba(6,182,212,0.35)]">Sign up</span>
                        </div>
                    </header>

                    <div className="flex-grow grid grid-cols-1 lg:grid-cols-12 gap-8 items-center my-auto w-full pt-2">

                        <div className="lg:col-span-5 border-2 border-cyan-500/20 bg-[#04080e]/90 p-6 rounded-3xl flex flex-col justify-between text-center min-h-[260px] shadow-[inset_0_0_30px_rgba(6,182,212,0.1)] relative overflow-hidden group">
                            <div className="absolute top-0 inset-x-0 h-[1px] bg-gradient-to-r from-transparent via-cyan-400/40 to-transparent" />
                            <span className="text-[9px] tracking-widest font-mono text-cyan-400/60 border-b border-cyan-500/5 pb-2 block uppercase">SECURED QUANTUM BOARDING PASS </span>

                            <div className="py-6">
                                {confirmed ? (
                                    <div className="space-y-2 animate-pulse">
                                        <p className="text-emerald-400 font-mono text-xs font-black tracking-widest">THANKS FOR BOOKING</p>
                                        <p className="text-2xl font-black text-slate-100 font-mono">TICKET-BOOKED</p>
                                    </div>
                                ) : (
                                    <div className="space-y-2">
                                        <p className="text-4xl font-black text-slate-100 font-mono tracking-tighter">DELHI - LONDON</p>
                                        <p className="text-xs font-mono text-cyan-400 font-bold bg-cyan-950/40 py-1 px-3 rounded-full inline-block border border-cyan-500/20">
                                            ASSIGNED SECTOR NODE - 3B
                                        </p>
                                    </div>
                                )}
                            </div>
                            <div className="text-[8px] font-mono text-slate-600 tracking-wider">BLOCKCHAIN INDEX RECORD ID: QX-9981-A2</div>
                        </div>

                        <div className="lg:col-span-7 max-w-lg w-full mx-auto space-y-6">

                            <div className="relative w-full h-44 bg-gradient-to-br from-[#0b1b30] to-[#040912] border-2 border-cyan-500/30 rounded-2xl p-5 shadow-[0_0_25px_rgba(6,182,212,0.1)] overflow-hidden flex flex-col justify-between group">
                                <div className="absolute top-0 right-0 w-32 h-32 bg-cyan-500/5 rounded-full filter blur-xl pointer-events-none" />

                                <div className="flex justify-between items-start">
                                    <div className="w-10 h-8 bg-gradient-to-r from-yellow-600/40 to-yellow-500/20 border border-yellow-500/40 rounded-md shadow-inner flex items-center justify-center">
                                        <div className="w-6 h-5 border border-yellow-500/20 rounded grid grid-cols-2 opacity-50" />
                                    </div>
                                    <span className="text-[8px] font-mono text-cyan-400/50 border border-cyan-500/20 px-1.5 py-0.5 rounded uppercase tracking-widest">Core Secure Net</span>
                                </div>

                                <div className="text-lg font-mono text-slate-300 tracking-widest font-bold my-auto">
                                    {tokenId ? tokenId.padEnd(16, '•').replace(/(.{4})/g, '$1 ') : "•••• •••• •••• ••••"}
                                </div>

                                <div className="flex justify-between items-end">
                                    <div>
                                        <span className="text-[7px] font-mono text-slate-600 block uppercase">Identity Key Auths</span>
                                        <span className="text-[10px] font-mono text-slate-400 tracking-wide">
                                            {passkey ? "KEY SIGNED" : "UNINITIALIZED"}
                                        </span>
                                    </div>
                                    <div className="text-right">
                                        <span className="text-[7px] font-mono text-slate-600 block uppercase">Terminal Fee</span>
                                        <span className="text-xs font-mono text-teal-400 font-bold">$1,420.00</span>
                                    </div>
                                </div>
                            </div>

                            <div className="space-y-3 bg-[#04080e]/40 p-4 rounded-2xl border border-cyan-500/10">
                                <input type="text" maxLength={16} placeholder="Registry Token Identity Identifier" value={tokenId} onChange={(e) => setTokenId(e.target.value.replace(/\D/g, ''))} className={inputStyle} />
                                <input type="password" placeholder="Passphrase Security Authentication Key" value={passkey} onChange={(e) => setPasskey(e.target.value)} className={inputStyle} />

                                <div className="pt-2">
                                    {/* ─── RGB SPECIFIC ACTION COMPONENT ─── */}
                                    {confirmed ? (
                                        <button onClick={() => router.push('/')} className="w-full py-3.5 rounded-xl bg-[#0b1523] hover:bg-[#122238] text-cyan-400 border border-cyan-500/30 text-xs font-black tracking-widest uppercase transition-all shadow-lg cursor-pointer">
                                            Return to Main 
                                        </button>
                                    ) : (
                                        <button
                                            onClick={() => setConfirmed(true)}
                                            className="rgb-action-btn w-full py-4 rounded-xl text-xs font-black tracking-widest uppercase transition-all active:scale-[0.99] cursor-pointer"
                                        >
                                            <span className="rgb-btn-text">Authorize Financial Settlement</span>
                                        </button>
                                    )}
                                </div>
                            </div>
                        </div>

                    </div>

                    <footer className="border-t border-cyan-500/5 pt-3 mt-4 flex justify-between items-center text-[10px] font-mono text-slate-500">
                        <span></span>
                        <span className="text-cyan-400/60 uppercase">Ticket Checkout</span>
                    </footer>

                </div>
            </main>
        </>
    );
}