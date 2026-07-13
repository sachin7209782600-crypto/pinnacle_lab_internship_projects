import express from 'express';
import cors from 'cors';
import fs from 'fs';
import path from 'path';

const app = express();
app.use(cors());
app.use(express.json());

const DB_FILE = path.resolve('db.json');

// Default Demo Items
const DEFAULT_PRODUCTS = [
    { id: "1", name: "Minimalist Wireless Headphones", price: 129.99, category: "Audio", image: "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500&q=80" },
    { id: "2", name: "Mechanical Ergonomic Keyboard", price: 89.50, category: "Peripherals", image: "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=500&q=80" },
    { id: "3", name: "Waterproof Smart Sports Watch", price: 199.00, category: "Wearables", image: "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500&q=80" },
    { id: "4", name: "Leather Daily Commuter Backpack", price: 75.00, category: "Accessories", image: "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=500&q=80" }
];

const MOCK_USERS = [
    { username: 'admin', password: 'adminpassword', role: 'admin' },
    { username: 'user', password: 'userpassword', role: 'user' }
];

// Helper functions to read/write to the file instantly
const readDatabase = () => {
    try {
        if (!fs.existsSync(DB_FILE)) {
            fs.writeFileSync(DB_FILE, JSON.stringify({ products: DEFAULT_PRODUCTS }, null, 2));
            return { products: DEFAULT_PRODUCTS };
        }
        const data = fs.readFileSync(DB_FILE, 'utf8');
        return JSON.parse(data);
    } catch (error) {
        return { products: DEFAULT_PRODUCTS };
    }
};

const writeDatabase = (data) => {
    fs.writeFileSync(DB_FILE, JSON.stringify(data, null, 2), 'utf8');
};

// Auth Route
app.post('/api/auth/login', (req, res) => {
    const { username, password } = req.body;
    const user = MOCK_USERS.find(u => u.username.toLowerCase() === username.toLowerCase() && u.password === password);
    if (user) res.json({ username: user.username, role: user.role });
    else res.status(401).json({ message: 'Invalid credentials.' });
});

// Get all products
app.get('/api/products', (req, res) => {
    const db = readDatabase();
    res.json(db.products);
});

// Add a brand new product
app.post('/api/products/add', (req, res) => {
    try {
        const { name, price, category, image } = req.body;
        const db = readDatabase();

        const newProduct = {
            id: String(Date.now()), // Generates a clean timestamp string ID
            name,
            price: parseFloat(price),
            category,
            image
        };

        db.products.push(newProduct);
        writeDatabase(db);

        res.status(201).json(newProduct);
    } catch (error) {
        res.status(500).json({ message: 'Error saving item.' });
    }
});

// Delete a product by its ID
app.delete('/api/products/:id', (req, res) => {
    try {
        const { id } = req.params;
        const db = readDatabase();

        db.products = db.products.filter(p => String(p.id) !== String(id));
        writeDatabase(db);

        res.json({ message: 'Deleted successfully.' });
    } catch (error) {
        res.status(500).json({ message: 'Error deleting item.' });
    }
});

// Seed tool to force restore default items
app.get('/api/products/seed', (req, res) => {
    writeDatabase({ products: DEFAULT_PRODUCTS });
    res.json(DEFAULT_PRODUCTS);
});

const PORT = 5000;
app.listen(PORT, () => console.log(`🚀 Solid File-System Server running on http://localhost:${PORT}`));