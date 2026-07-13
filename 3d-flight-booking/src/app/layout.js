"use client";

import { BookingProvider } from '@/context/BookingContext';
import GlobalFlyingPlane from './GlobalFlyingPlane';
import './globals.css';

// ... structural imports up top ...
export default function RootLayout({ children }) {
  return (
    <html lang="en">
      <body className="bg-slate-950 text-slate-100 antialiased overflow-x-hidden relative min-h-screen">
        <GlobalFlyingPlane />
        
        {/* FORCE TRANSPARENT BACKGROUND FOR ROOT ROUTE WRAPPER */}
        <div className="relative z-0 bg-transparent min-h-screen">
          <BookingProvider>
            {children}
          </BookingProvider>
        </div>
      </body>
    </html>
  );
}