"use client";
import { useRef, useEffect } from 'react';

export default function GlobalFlyingPlane() {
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

            {/* ─── DYNAMIC BACKGROUND VIDEO SLOT (FIXED TYPO) ─── */}
            <video
                autoPlay
                loop
                muted
                playsInline
                preload="auto"
                controls={false}
                className="absolute inset-0 w-full h-full object-cover opacity-25 mix-blend-screen pointer-events-none"
                src="/flight.mp4"
            />

            {/* Blueprint Grid Vectors */}
            <div className="absolute inset-0 opacity-10 flex items-center justify-center mix-blend-screen">
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1920 1080" className="w-full h-full text-cyan-400 stroke-current fill-none stroke-[1.5]">
                    <path d="M960,40 L1050,320 L1750,580 L1760,640 L1050,620 L1060,940 L1240,1020 L960,980 L680,1020 L860,940 L870,620 L160,640 L170,580 L870,320 Z" />
                    <circle cx="960" cy="540" r="350" strokeDasharray="10,10" />
                    <circle cx="960" cy="540" r="600" strokeDasharray="4,12" />
                    <line x1="0" y1="540" x2="1920" y2="540" strokeDasharray="20,10" />
                    <line x1="960" y1="0" x2="960" y2="1080" strokeDasharray="20,10" />
                </svg>
            </div>

            {/* Floating Escort Fleet Wireframes */}
            <div ref={fleetRef} className="absolute inset-0 opacity-40 mix-blend-screen">
                <svg viewBox="0 0 100 50" className="absolute top-[20%] right-[8%] w-[420px] text-cyan-400 fill-none stroke-[1]">
                    <path d="M10,25 L40,25 L80,10 L85,13 L45,28 L50,42 L65,47 L40,46 L15,49 L30,42 L32,28 Z" />
                </svg>
            </div>
        </div>
    );
}