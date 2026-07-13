"use client";
import { createContext, useContext, useState } from 'react';

const BookingContext = createContext();

export function BookingProvider({ children }) {
  const [booking, setBooking] = useState({
    origin: '',
    destination: '',
    selectedFlight: null,
    selectedSeat: null,
  });

  const updateBooking = (key, value) => {
    setBooking((prev) => ({ ...prev, [key]: value }));
  };

  return (
    <BookingContext.Provider value={{ booking, updateBooking }}>
      {children}
    </BookingContext.Provider>
  );
}

export function useBooking() {
  return useContext(BookingContext);
}