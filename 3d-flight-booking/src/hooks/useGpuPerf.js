"use client";
import { useState, useEffect } from 'react';

export function useGpuPerf() {
  const [isLowPerformance, setIsLowPerformance] = useState(false);

  useEffect(() => {
    // Skip performance checks during server-side pre-rendering
    if (typeof window === 'undefined') return;

    let frameCount = 0;
    let startTime = performance.now();
    let animationFrameId;

    const checkFps = () => {
      frameCount++;
      const currentTime = performance.now();

      // Check the frame rate every 2 seconds
      if (currentTime - startTime >= 2000) {
        const fps = (frameCount * 1000) / (currentTime - startTime);
        
        // If the frame rate drops below 35 FPS, flag the system to downgrade visuals
        if (fps < 35) {
          setIsLowPerformance(true);
        }
        
        // Reset counters for the next check interval
        frameCount = 0;
        startTime = currentTime;
      }

      animationFrameId = requestAnimationFrame(checkFps);
    };

    animationFrameId = requestAnimationFrame(checkFps);

    // Clean up animation loops when the component unmounts
    return () => cancelAnimationFrame(animationFrameId);
  }, []);

  return isLowPerformance;
}