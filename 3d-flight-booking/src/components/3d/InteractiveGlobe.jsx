"use client";
import { Canvas, useFrame } from '@react-three/fiber';
import { OrbitControls } from '@react-three/drei';
import { useRef } from 'react';

function SpinningSphere({ isSearching }) {
  const sphereRef = useRef();

  // Dynamic acceleration effect when typing into the input fields
  useFrame(() => {
    if (sphereRef.current) {
      sphereRef.current.rotation.y += isSearching ? 0.04 : 0.005;
      sphereRef.current.rotation.x += 0.002;
    }
  });

  return (
    <mesh ref={sphereRef}>
      <sphereGeometry args={[2.2, 32, 32]} />
      <meshStandardMaterial 
        color="#0f172a" 
        wireframe 
        emissive="#06b6d4"
        emissiveIntensity={0.6}
      />
    </mesh>
  );
}

export default function InteractiveGlobe({ isSearching }) {
  return (
    <div className="absolute inset-0 z-0 h-screen w-full">
      <Canvas camera={{ position: [0, 0, 5.5], fov: 60 }}>
        <ambientLight intensity={0.6} />
        <pointLight position={[10, 10, 10]} intensity={1.5} />
        <SpinningSphere isSearching={isSearching} />
        <OrbitControls enableZoom={false} autoRotate={false} />
      </Canvas>
    </div>
  );
}