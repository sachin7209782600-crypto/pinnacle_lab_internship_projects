import { NextResponse } from 'next/server';

export async function POST(request) {
    const body = await request.json();
    const { flightId, seatId, name } = body;

    if (!flightId || !seatId) {
        return NextResponse.json({ success: false, error: "Missing payload details." }, { status: 400 });
    }

    // Fallback initializer to sync memory state across both routes cleanly
    if (!global.database) {
        global.database = { seats: { 'FL-701': [] }, bookings: [] };
    }

    const flightSeats = global.database.seats[flightId] || [];
    const seat = flightSeats.find(s => s.id === seatId);

    if (seat && seat.isOccupied) {
        return NextResponse.json({ success: false, error: "Seat already locked." }, { status: 409 });
    }

    // Update internal mock state directly 
    if (seat) seat.isOccupied = true;

    const bookingRef = `PNR-${Math.floor(100000 + Math.random() * 900000)}`;
    global.database.bookings.push({ bookingRef, flightId, seatId, name });

    return NextResponse.json({ success: true, bookingRef });
}