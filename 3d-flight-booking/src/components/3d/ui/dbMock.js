// This simulates your persistent database tables
export let database = {
  flights: [
    { id: 'FL-701', airline: 'Quantum Airways', price: 850.00, origin: 'DEL', destination: 'JFK' },
    { id: 'FL-409', airline: 'Strato Line', price: 620.00, origin: 'DEL', destination: 'JFK' }
  ],
  // Active real-time seat tracking
  seats: {
    'FL-701': [
      { id: '1A', isOccupied: false },
      { id: '1B', isOccupied: true },
      { id: '2A', isOccupied: false },
      { id: '2B', isOccupied: false },
      { id: '3A', isOccupied: true }
    ]
  },
  bookings: []
};

// Helper methods to mimic database queries
export const dbEngine = {
  getSeats: (flightId) => database.seats[flightId] || [],
  
  reserveSeat: (flightId, seatId, userDetails) => {
    const flightSeats = database.seats[flightId] || [];
    const seat = flightSeats.find(s => s.id === seatId);
    
    if (!seat || seat.isOccupied) return { success: false, error: "Seat already locked or invalid." };
    
    // Mutate state (simulating an SQL UPDATE command)
    seat.isOccupied = true;
    const bookingRef = `PNR-${Math.floor(100000 + Math.random() * 900000)}`;
    database.bookings.push({ bookingRef, flightId, seatId, ...userDetails });
    
    return { success: true, bookingRef };
  }
};