"use client";
import { Canvas, useFrame } from '@react-three/fiber';
import { Points, PointMaterial } from '@react-three/drei';
import { useRef, useState } from 'react';

function FloatingParticles() {
  const pointsRef = useRef();
  
  // Generate a random field of float values for geometric space particles
  const [coords] = useState(() => {
    const p = new Float32Array(600);
    for (let i = 0; i < 600; i++) {
      p[i] = (Math.random() - 0.5) * 10;
    }
    return p;
  });

  useFrame((state) => {
    // Make particles slowly float backwards to mimic continuous flight motion
    if (pointsRef.current) {
      pointsRef.current.rotation.z = state.clock.getElapsedTime() * 0.02;
      pointsRef.current.position.z = (state.clock.getElapsedTime() * 0.1) % 5;
    }
  });

  return (
    <group ref={pointsRef}>
      <Points positions={coords} stride={3}>
        <PointMaterial
          transparent
          color="#38bdf8"
          size={0.06}
          sizeAttenuation={true}
          depthWrite={false}
          opacity={0.4}
        />
      </Points>
    </group>
  );
}

export default function CloudHorizon() {
  return (
    <div className="absolute inset-0 z-0 h-full w-full bg-slate-950">
      <Canvas camera={{ position: [0, 0, 3] }}>
        <ambientLight intensity={0.8} />
        <FloatingParticles />
      </Canvas>
    </div>
  );
}