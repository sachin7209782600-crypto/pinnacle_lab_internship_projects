import React from 'react';
import ProductCard from '../components/ProductCard';

// Dummy catalog items to simulate a live database query
const MOCK_PRODUCTS = [
  {
    _id: "p1",
    name: "Minimalist Wireless Headphones",
    price: 129.99,
    category: "Audio",
    image: "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500&q=80"
  },
  {
    _id: "p2",
    name: "Mechanical Ergonomic Keyboard",
    price: 89.50,
    category: "Peripherals",
    image: "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=500&q=80"
  },
  {
    _id: "p3",
    name: "Waterproof Smart Sports Watch",
    price: 199.00,
    category: "Wearables",
    image: "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500&q=80"
  },
  {
    _id: "p4",
    name: "Leather Daily Commuter Backpack",
    price: 75.00,
    category: "Accessories",
    image: "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=500&q=80"
  }
];

export default function Shop() {
  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900 tracking-tight">Our Collection</h1>
        <p className="text-gray-500 mt-2">Premium tech hardware and daily accessories built to last.</p>
      </div>

      {/* Grid Layout Container */}
      <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
        {MOCK_PRODUCTS.map((product) => (
          <ProductCard key={product._id} product={product} />
        ))}
      </div>
    </div>
  );
}