"use client";
import { Canvas } from '@react-three/fiber';
import { OrbitControls } from '@react-three/drei';
import { useBooking } from '@/context/BookingContext';
import { useGpuPerf } from '@/hooks/useGpuPerf';
import { useEffect, useState } from 'react';

function Seat3D({ id, row, col, isOccupied, lowPerf }) {
    const { booking, updateBooking } = useBooking();
    const isSelected = booking.selectedSeat === id;

    const xPos = col * 0.8 - 1.2;
    const zPos = row * 1.2 - 3;
    const calculatedX = col >= 2 ? xPos + 0.4 : xPos;

    let seatColor = isOccupied ? "#1e293b" : isSelected ? "#c084fc" : "#22d3ee";

    // PERFORMANCE SWITCH: Dim or disable neon emissions on low-end devices
    let glowIntensity = lowPerf ? 0 : (isOccupied ? 0.2 : isSelected ? 1.8 : 0.6);

    return (
        <mesh position={[calculatedX, 0, zPos]} onClick={() => !isOccupied && updateBooking('selectedSeat', id)}>
            {/* PERFORMANCE SWITCH: Drop geometry resolution on low-end hardware */}
            <boxGeometry args={lowPerf ? [0.5, 0.5, 0.5] : [0.6, 0.7, 0.6]} />
            <meshStandardMaterial
                color={seatColor}
                emissive={seatColor}
                emissiveIntensity={glowIntensity}
                roughness={lowPerf ? 0.8 : 0.2}
            />
        </mesh>
    );
}

export default function CabinViewer() {
    const { booking } = useBooking();
    const [liveSeats, setLiveSeats] = useState([]);
    const lowPerf = useGpuPerf(); // Listen to the dynamic frame rate guardian
    const flightId = booking.selectedFlight?.id || 'FL-701';

    useEffect(() => {
        fetch(`/api/seats?flightId=${flightId}`)
            .then(res => res.json())
            .then(data => setLiveSeats(data.seats || []));
    }, [flightId]);

    const rows = [1, 2, 3, 4, 5, 6];
    const cols = [0, 1, 2, 3];

    return (
        <div className="w-full h-[50vh] md:h-full absolute inset-0 z-0">
            {/* PERFORMANCE SWITCH: Disable shadows and anti-aliasing if performance is chugging */}
            <Canvas
                camera={{ position: [4, 4, 6], fov: 45 }}
                gl={{ antialias: !lowPerf, powerPreference: "high-performance" }}
            >
                <ambientLight intensity={lowPerf ? 0.9 : 0.5} />
                {!lowPerf && <directionalLight position={[5, 10, 5]} intensity={1.5} />}

                <group position={[0, -0.5, 0]}>
                    {rows.map((row) =>
                        cols.map((col) => {
                            const seatLetter = ['A', 'B', 'C', 'D'][col];
                            const seatId = `${row}${seatLetter}`;
                            const match = liveSeats.find(s => s.id === seatId);
                            return (
                                <Seat3D
                                    key={seatId}
                                    id={seatId}
                                    row={row}
                                    col={col}
                                    isOccupied={match ? match.isOccupied : false}
                                    lowPerf={lowPerf}
                                />
                            );
                        })
                    )}
                </group>
                <OrbitControls enableZoom={true} maxPolarAngle={Math.PI / 2.1} />
            </Canvas>

            {/* Subtle Toast Notification confirming background optimization */}
            {lowPerf && (
                <div className="absolute bottom-4 right-4 bg-amber-500/20 text-amber-300 text-[10px] uppercase font-bold tracking-widest px-3 py-1.5 rounded border border-amber-500/30 backdrop-blur-md z-50">
                    Visuals Optimized for Device Performance
                </div>
            )}
        </div>
    );
}