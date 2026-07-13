"use client";
import { Canvas, useFrame } from '@react-three/fiber';
import { OrbitControls } from '@react-three/drei';
import { useRef } from 'react';

function FloatingTicket() {
    const ticketRef = useRef();

    // Gentle, cinematic floating animation
    useFrame((state) => {
        const t = state.clock.getElapsedTime();
        if (ticketRef.current) {
            ticketRef.current.rotation.y = Math.sin(t * 0.4) * 0.3;
            ticketRef.current.rotation.x = Math.cos(t * 0.2) * 0.1;
            ticketRef.current.position.y = Math.sin(t * 0.8) * 0.1;
        }
    });

    return (
        <group ref={ticketRef}>
            {/* Physical Pass Board Base */}
            <mesh castShadow>
                <boxGeometry args={[3.8, 1.8, 0.05]} />
                <meshStandardMaterial
                    color="#0f172a"
                    transparent
                    opacity={0.45}
                    roughness={0.1}
                    metalness={0.8}
                    emissive="#06b6d4"
                    emissiveIntensity={0.2}
                />
            </mesh>

            {/* Cyberpunk Accent Border Frame */}
            <mesh position={[0, 0, 0.01]}>
                <boxGeometry args={[3.74, 1.74, 0.04]} />
                <meshBasicMaterial color="#06b6d4" wireframe />
            </mesh>

            {/* Futuristic Hologram Barcode Grid Lines */}
            <group position={[1.2, 0, 0.03]}>
                {[...Array(16)].map((_, i) => (
                    <mesh key={i} position={[i * 0.04 - 0.3, 0, 0]}>
                        <boxGeometry args={[i % 3 === 0 ? 0.02 : 0.008, 1.2, 0.01]} />
                        <meshBasicMaterial color="#38bdf8" transparent opacity={0.6} />
                    </mesh>
                ))}
            </group>
        </group>
    );
}

export default function HolographicTicket({ booking }) {
    return (
        <div className="w-full h-[40vh] md:h-full absolute inset-0 z-0">
            <Canvas camera={{ position: [0, 0, 3.2], fov: 45 }}>
                <ambientLight intensity={0.8} />
                <pointLight position={[10, 10, 10]} intensity={1.5} />
                <FloatingTicket />
                <OrbitControls enableZoom={false} />
            </Canvas>
        </div>
    );
}