import { NextResponse } from 'next/server';

// Inlined central data structure to eliminate path resolution errors completely
if (!global.database) {
  global.database = {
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
}

export async function GET(request) {
  const { searchParams } = new URL(request.url);
  const flightId = searchParams.get('flightId') || 'FL-701';
  
  const seatsData = global.database.seats[flightId] || [];
  return NextResponse.json({ seats: seatsData });
}