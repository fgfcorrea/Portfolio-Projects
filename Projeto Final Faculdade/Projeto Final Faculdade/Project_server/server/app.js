require("dotenv").config();
const express = require("express");
const cors = require("cors");
const mongoose = require("mongoose");
const multer = require("multer");
const path = require("path");
const paymentRoutes = require("./routes/payment");

const app = express();
const PORT = process.env.PORT || 4000;

// Multer setup to handle image file uploads
const storage = multer.diskStorage({
  destination: function (req, file, cb) {
    cb(null, path.join(__dirname, 'imagens')); // Absolute path to 'images' folder
  },
  filename: function (req, file, cb) {
    cb(null, Date.now() + '-' + file.originalname); // Unique filename
  }
});

const upload = multer({ storage: storage });

// Middlewares
app.use(cors());
app.use(express.json());

// Static folder for images
app.use('/imagens', express.static(path.join(__dirname, 'imagens')));

// Routes
app.use("/api", require("./routes/index"));
app.use("/api/payment", paymentRoutes);

// Simple API route to test the backend
app.get('/api/message', (req, res) => {
  res.json({ message: 'Hello from the backend!' });
});

// --- NEW/MODIFIED: Separate server start logic ---
// This function will connect to DB and start listening
const startServer = async () => {
  try {
    await mongoose.connect(process.env.MONGODB_URI);
    console.log('Connected to MongoDB');

    app.listen(PORT, () => console.log(`Server running on port ${PORT}`));
  } catch (err) {
    console.error('MongoDB connection error or Server start error:', err);
    process.exit(1); // Exit process if connection fails
  }
};

// Only start the server if this file is executed directly (not imported)
if (require.main === module) {
  startServer();
}

module.exports = app; // <--- This line must remain at the very end
