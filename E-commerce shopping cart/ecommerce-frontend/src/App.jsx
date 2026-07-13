import React, { createContext, useContext, useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Link, useNavigate, Navigate } from 'react-router-dom';

const CartContext = createContext();
const AuthContext = createContext();

function AppProviders({ children }) {
  const [cart, setCart] = useState(() => {
    const saved = localStorage.getItem('cart');
    return saved ? JSON.parse(saved) : [];
  });
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('user');
    return saved ? JSON.parse(saved) : null;
  });

  useEffect(() => { localStorage.setItem('cart', JSON.stringify(cart)); }, [cart]);
  useEffect(() => { localStorage.setItem('user', JSON.stringify(user)); }, [user]);

  const addToCart = (product) => {
    setCart((prev) => {
      const exists = prev.find((item) => item.id === product.id);
      if (exists) return prev.map((item) => item.id === product.id ? { ...item, quantity: item.quantity + 1 } : item);
      return [...prev, { ...product, quantity: 1 }];
    });
  };

  const updateQuantity = (id, q) => {
    if (q <= 0) { setCart((prev) => prev.filter((item) => item.id !== id)); return; }
    setCart((prev) => prev.map((item) => item.id === id ? { ...item, quantity: q } : item));
  };

  const removeFromCart = (id) => setCart((prev) => prev.filter((item) => item.id !== id));
  const clearCart = () => setCart([]);
  const login = (userData) => setUser(userData);
  const logout = () => setUser(null);

  const cartCount = cart.reduce((total, item) => total + item.quantity, 0);
  const cartTotal = cart.reduce((total, item) => total + item.price * item.quantity, 0);

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      <CartContext.Provider value={{ cart, addToCart, updateQuantity, removeFromCart, clearCart, cartCount, cartTotal }}>
        {children}
      </CartContext.Provider>
    </AuthContext.Provider>
  );
}

const useCart = () => useContext(CartContext);
const useAuth = () => useContext(AuthContext);

function Navbar() {
  const { cartCount } = useCart();
  const { user, logout } = useAuth();

  return (
    <nav className="bg-white/80 backdrop-blur-md shadow-sm sticky top-0 z-50 p-4 border-b border-pink-100">
      <div className="max-w-6xl mx-auto flex justify-between items-center">
        <Link to="/" className="text-xl font-bold text-pink-600 tracking-tight">NEXUSSHOP</Link>
        <div className="flex gap-4 items-center">
          <Link to="/" className="text-gray-600 hover:text-pink-600 font-medium text-sm">Shop</Link>
          {user?.role === 'admin' && (
            <Link to="/admin" className="text-amber-700 hover:text-amber-800 font-bold text-sm bg-amber-50 px-3 py-1.5 rounded-lg">Admin Panel</Link>
          )}
          <Link to="/cart" className="bg-pink-50 text-pink-600 px-4 py-2 rounded-xl font-bold text-sm flex items-center gap-2">
            Cart <span>({cartCount})</span>
          </Link>
          {user ? (
            <div className="flex items-center gap-2">
              <span className="text-xs text-gray-500 font-medium">Hi, {user.username}</span>
              <button onClick={logout} className="text-xs text-red-500 hover:underline font-medium cursor-pointer">Logout</button>
            </div>
          ) : (
            <Link to="/login" className="text-sm font-medium text-gray-600 hover:text-pink-600">Login</Link>
          )}
        </div>
      </div>
    </nav>
  );
}

function ShopPage() {
  const { addToCart } = useCart();
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch('http://localhost:5000/api/products')
      .then(res => res.json())
      .then(data => { setProducts(data); setLoading(false); })
      .catch(() => setLoading(false));
  }, []);

  if (loading) return <div className="text-center p-12 text-pink-600 animate-pulse font-medium">Connecting to system inventory...</div>;

  return (
    <div className="max-w-6xl mx-auto p-6">
      <h1 className="text-2xl font-bold mb-6 text-gray-800">Our Products</h1>
      <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-4 gap-6">
        {products.map(product => (
          <div key={product.id} className="bg-white/90 backdrop-blur-md border border-pink-100 rounded-2xl p-4 shadow-sm flex flex-col justify-between hover:shadow-md transition duration-300">
            <img src={product.image} alt={product.name} className="w-full h-40 object-cover rounded-xl mb-3" />
            <div>
              <span className="text-xs text-pink-600 font-bold uppercase tracking-wider">{product.category}</span>
              <h3 className="font-semibold text-gray-800 line-clamp-2 mt-1 text-sm">{product.name}</h3>
            </div>
            <div className="flex justify-between items-center mt-4">
              <span className="text-base font-bold text-gray-900">${product.price.toFixed(2)}</span>
              <button onClick={() => addToCart(product)} className="bg-pink-600 hover:bg-pink-700 text-white text-xs px-3 py-2 rounded-lg font-medium transition cursor-pointer shadow-sm">Add</button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

function CartPage() {
  const { cart, updateQuantity, removeFromCart, cartTotal, clearCart } = useCart();
  const [checkingOut, setCheckingOut] = useState(false);
  const [success, setSuccess] = useState(false);
  const [cardNumber, setCardNumber] = useState('');
  const [expiry, setExpiry] = useState('');
  const [cvc, setCvc] = useState('');

  const handleCheckout = (e) => {
    e.preventDefault();
    setCheckingOut(true);
    setTimeout(() => {
      setCheckingOut(false);
      setSuccess(true);
      clearCart();
    }, 1200);
  };

  if (success) return (
    <div className="max-w-md mx-auto text-center p-8 bg-emerald-50 border border-emerald-200 rounded-2xl mt-12 shadow-sm">
      <h3 className="text-emerald-800 font-bold text-xl">🎉 Payment Complete!</h3>
      <p className="text-emerald-600 text-sm mt-2">Transaction processed flawlessly.</p>
      <Link to="/" onClick={() => setSuccess(false)} className="mt-6 inline-block bg-emerald-600 text-white text-sm px-5 py-2.5 rounded-xl font-semibold shadow-sm">Back to Store</Link>
    </div>
  );

  if (cart.length === 0) return <div className="text-center p-12 text-gray-500 font-medium">Your shopping cart is currently empty.</div>;

  return (
    <div className="max-w-5xl mx-auto p-6 grid grid-cols-1 md:grid-cols-3 gap-6">
      <div className="md:col-span-2 space-y-4">
        <h1 className="text-2xl font-bold mb-4 text-gray-800">Your Cart</h1>
        {cart.map(item => (
          <div key={item.id} className="flex justify-between items-center bg-white/90 backdrop-blur-md p-4 border border-pink-100 rounded-2xl shadow-sm">
            <div className="flex items-center gap-4">
              <img src={item.image} alt={item.name} className="w-12 h-12 object-cover rounded-lg" />
              <div>
                <h3 className="font-semibold text-sm text-gray-800">{item.name}</h3>
                <p className="text-gray-500 text-xs">${item.price}</p>
              </div>
            </div>
            <div className="flex items-center gap-4">
              <div className="flex items-center border rounded-lg bg-gray-50">
                <button onClick={() => updateQuantity(item.id, item.quantity - 1)} className="px-2 py-1 text-gray-500">-</button>
                <span className="px-2 font-medium text-sm">{item.quantity}</span>
                <button onClick={() => updateQuantity(item.id, item.quantity + 1)} className="px-2 py-1 text-gray-500">+</button>
              </div>
              <button onClick={() => removeFromCart(item.id)} className="text-red-500 text-xs font-semibold">Remove</button>
            </div>
          </div>
        ))}
      </div>
      <div className="bg-white/90 backdrop-blur-md p-6 border border-pink-100 rounded-2xl shadow-sm h-fit">
        <h2 className="text-lg font-bold mb-4 text-gray-800">Payment Details</h2>
        <form onSubmit={handleCheckout} className="space-y-4">
          <div>
            <label className="block text-xs font-bold text-gray-500 uppercase mb-1">Card Number</label>
            <input type="text" placeholder="4242 4242 4242 4242" value={cardNumber} onChange={e => setCardNumber(e.target.value)} className="w-full border border-pink-100 p-2.5 rounded-xl text-sm focus:border-pink-500 focus:outline-none bg-white" required />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-bold text-gray-500 uppercase mb-1">Expiry Date</label>
              <input type="text" placeholder="MM/YY" value={expiry} onChange={e => setExpiry(e.target.value)} className="w-full border border-pink-100 p-2.5 rounded-xl text-sm focus:border-pink-500 focus:outline-none bg-white" required />
            </div>
            <div>
              <label className="block text-xs font-bold text-gray-500 uppercase mb-1">CVC</label>
              <input type="password" placeholder="123" value={cvc} onChange={e => setCvc(e.target.value)} className="w-full border border-pink-100 p-2.5 rounded-xl text-sm focus:border-pink-500 focus:outline-none bg-white" required />
            </div>
          </div>
          <div className="flex justify-between font-bold text-lg pt-2">
            <span className="text-gray-600 text-sm font-normal">Total Due:</span>
            <span>${cartTotal.toFixed(2)}</span>
          </div>
          <button type="submit" disabled={checkingOut} className="w-full bg-pink-600 hover:bg-pink-700 text-white py-3 rounded-xl font-semibold text-sm transition shadow-sm cursor-pointer disabled:bg-gray-400">
            {checkingOut ? "Processing Payment..." : "Pay Securely Now"}
          </button>
        </form>
      </div>
    </div>
  );
}

function LoginPage() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleLoginSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const res = await fetch('http://localhost:5000/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password })
      });
      const data = await res.json();
      if (res.ok) {
        login(data);
        navigate(data.role === 'admin' ? '/admin' : '/');
      } else {
        setError(data.message || 'Validation failed.');
      }
    } catch {
      setError('Cannot make contact with server backend.');
    }
  };

  return (
    <div className="max-w-sm mx-auto mt-20 p-6 bg-white/90 backdrop-blur-md border border-pink-100 rounded-2xl shadow-sm">
      <h2 className="text-xl font-bold text-center mb-1 text-gray-800">Account Login</h2>
      <p className="text-xs text-gray-400 text-center mb-4">Enter portal credentials to access privileges.</p>
      {error && <div className="bg-red-50 text-red-600 text-xs font-medium p-2.5 rounded-xl mb-4 text-center">{error}</div>}
      <form onSubmit={handleLoginSubmit} className="space-y-4">
        <div>
          <label className="block text-xs font-bold text-gray-500 uppercase mb-1">Username</label>
          <input type="text" value={username} onChange={e => setUsername(e.target.value)} className="w-full border border-pink-100 p-2.5 rounded-xl text-sm bg-white focus:outline-none focus:border-pink-500" placeholder="User or Admin" required />
        </div>
        <div>
          <label className="block text-xs font-bold text-gray-500 uppercase mb-1">Password</label>
          <input type="password" value={password} onChange={e => setPassword(e.target.value)} className="w-full border border-pink-100 p-2.5 rounded-xl text-sm bg-white focus:outline-none focus:border-pink-500" placeholder="••••••••" required />
        </div>
        <button type="submit" className="w-full bg-pink-600 hover:bg-pink-700 text-white font-semibold py-2.5 rounded-xl text-sm cursor-pointer">Sign In</button>
      </form>
      <div className="mt-4 bg-white/50 p-3 rounded-xl border border-pink-50 text-[11px] text-gray-500 space-y-0.5">
        <p>💡 <strong>Admin:</strong> user: <code className="bg-white px-1 border rounded">admin</code> | pass: <code className="bg-white px-1 border rounded">adminpassword</code></p>
        <p>💡 <strong>Customer:</strong> user: <code className="bg-white px-1 border rounded">user holiday</code> | pass: <code className="bg-white px-1 border rounded">userpassword</code></p>
      </div>
    </div>
  );
}

function AdminPage() {
  const { user } = useAuth();
  const [products, setProducts] = useState([]);
  const [name, setName] = useState('');
  const [price, setPrice] = useState('');
  const [category, setCategory] = useState('Audio');
  const [image, setImage] = useState('');
  const [status, setStatus] = useState('');

  const loadProducts = () => {
    fetch('http://localhost:5000/api/products')
      .then(res => res.json())
      .then(data => setProducts(data))
      .catch(() => { });
  };

  useEffect(() => { if (user?.role === 'admin') loadProducts(); }, [user]);

  if (user?.role !== 'admin') return <Navigate to="/login" replace />;

  const handleAddProduct = async (e) => {
    e.preventDefault();
    setStatus('Saving...');
    try {
      const res = await fetch('http://localhost:5000/api/products/add', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, price: parseFloat(price), category, image })
      });
      if (res.ok) {
        setStatus('🎉 Product Added!');
        setName(''); setPrice(''); setImage('');
        loadProducts();
      }
    } catch { setStatus('❌ Server communication failed.'); }
  };

  const handleDeleteProduct = async (id) => {
    if (!window.confirm("Are you sure you want to delete this product?")) return;
    try {
      const res = await fetch(`http://localhost:5000/api/products/${id}`, { method: 'DELETE' });
      if (res.ok) loadProducts();
    } catch { alert('Error attempting database deletion.'); }
  };

  return (
    <div className="max-w-5xl mx-auto p-6 grid grid-cols-1 lg:grid-cols-3 gap-8">
      <div className="bg-white/90 backdrop-blur-md p-5 border border-pink-100 rounded-2xl shadow-sm h-fit">
        <h2 className="text-lg font-bold text-gray-800 mb-1">Add Product</h2>
        <p className="text-xs text-gray-400 mb-4">Insert a new blueprint inventory item.</p>
        {status && <div className="p-2.5 bg-pink-50 text-pink-700 text-xs font-semibold rounded-lg mb-3">{status}</div>}
        <form onSubmit={handleAddProduct} className="space-y-3">
          <input type="text" placeholder="Title" value={name} onChange={e => setName(e.target.value)} className="w-full border border-pink-100 p-2 rounded-xl text-xs bg-white focus:outline-none focus:border-pink-400" required />
          <div className="grid grid-cols-2 gap-2">
            <input type="number" step="0.01" placeholder="Price" value={price} onChange={e => setPrice(e.target.value)} className="w-full border border-pink-100 p-2 rounded-xl text-xs bg-white focus:outline-none focus:border-pink-400" required />
            <select value={category} onChange={e => setCategory(e.target.value)} className="w-full border border-pink-100 p-2 rounded-xl text-xs bg-white focus:outline-none focus:border-pink-400">
              <option>Audio</option><option>Peripherals</option><option>Wearables</option><option>Accessories</option>
            </select>
          </div>
          <input type="url" placeholder="Image URL" value={image} onChange={e => setImage(e.target.value)} className="w-full border border-pink-100 p-2 rounded-xl text-xs bg-white focus:outline-none focus:border-pink-400" required />
          <button type="submit" className="w-full bg-pink-600 text-white font-bold text-xs py-2.5 rounded-xl hover:bg-pink-700 transition cursor-pointer">Save Entry</button>
        </form>
      </div>

      <div className="lg:col-span-2 bg-white/90 backdrop-blur-md p-5 border border-pink-100 rounded-2xl shadow-sm">
        <h2 className="text-lg font-bold text-gray-800 mb-1">Active Catalog Registry</h2>
        <p className="text-xs text-gray-400 mb-4">Monitor and delete live production database items.</p>
        <div className="space-y-2 max-h-[450px] overflow-y-auto pr-1">
          {products.map(item => (
            <div key={item.id} className="flex justify-between items-center p-3 border border-pink-50 rounded-xl bg-white/50 hover:bg-white transition shadow-sm">
              <div className="flex items-center gap-3">
                <img src={item.image} alt="" className="w-10 h-10 object-cover rounded-lg border bg-white" />
                <div>
                  <h4 className="text-xs font-bold text-gray-800 line-clamp-1">{item.name}</h4>
                  <p className="text-[10px] font-semibold text-pink-600 uppercase">{item.category} • ${item.price}</p>
                </div>
              </div>
              <button onClick={() => handleDeleteProduct(item.id)} className="text-xs bg-red-50 text-red-600 px-3 py-1.5 rounded-lg font-bold hover:bg-red-100 transition cursor-pointer">
                Delete
              </button>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}

export default function App() {
  return (
    <AppProviders>
      <Router>
        {/* Inject standalone global styling block */}
        <style dangerouslySetInnerHTML={{
          __html: `
          @keyframes pinkWaves {
            0% { background-position: 0% 50%; }
            50% { background-position: 100% 50%; }
            100% { background-position: 0% 50%; }
          }
          .custom-pink-canvas {
            min-height: 100vh !important;
            background: linear-gradient(135deg, #fff0f3 0%, #ffe5ec 50%, #ffccd5 100%) !important;
            background-size: 400% 400% !important;
            animation: pinkWaves 10s ease infinite !important;
          }
        `}} />

        <div className="custom-pink-canvas text-gray-900 antialiased">
          <Navbar />
          <Routes>
            <Route path="/" element={<ShopPage />} />
            <Route path="/cart" element={<CartPage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/admin" element={<AdminPage />} />
          </Routes>
        </div>
      </Router>
    </AppProviders>
  );
}