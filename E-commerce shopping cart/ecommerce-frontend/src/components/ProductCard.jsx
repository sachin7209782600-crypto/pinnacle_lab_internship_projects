import React from 'react';
import { useCart } from '../context/CartContext';

export default function ProductCard({ product }) {
  const { addToCart } = useCart();

  return (
    <div className="bg-white border border-gray-200 rounded-2xl overflow-hidden shadow-xs hover:shadow-md transition duration-200 flex flex-col">
      {/* Image Container */}
      <div className="relative bg-gray-100 pt-[100%]">
        <img 
          src={product.image} 
          alt={product.name} 
          className="absolute top-0 left-0 w-full h-full object-cover"
        />
      </div>

      {/* Content Wrapper */}
      <div className="p-4 flex flex-col flex-grow">
        <span className="text-xs font-semibold tracking-wide text-indigo-600 uppercase mb-1">
          {product.category}
        </span>
        <h3 className="text-gray-800 font-medium text-base line-clamp-2 mb-2 min-h-[3rem]">
          {product.name}
        </h3>
        
        <div className="mt-auto flex items-center justify-between pt-2">
          <span className="text-xl font-bold text-gray-900">
            ${product.price.toFixed(2)}
          </span>
          <button 
            onClick={() => addToCart(product)}
            className="bg-gray-900 text-white text-sm font-medium px-4 py-2 rounded-xl hover:bg-indigo-600 transition duration-150 cursor-pointer"
          >
            Add to Cart
          </button>
        </div>
      </div>
    </div>
  );
}