import React, { useEffect, useState } from 'react';
import { PaymentProvider } from './contexts/PaymentContext';
import { CartProvider } from './contexts/cartContext.js';
import { BrowserRouter as Router, Route, Routes } from 'react-router-dom';
import 'slick-carousel/slick/slick.css';
import 'slick-carousel/slick/slick-theme.css';

import Home from './pages/Home';
import About from './pages/About';
import Login from './pages/Login';
import Register from './pages/Register';
import Header from './pages/header';
import Checkout from './pages/Checkout';
import PaymentSuccess from './pages/PaymentSuccess';
import PaymentCancel from './pages/PaymentCancel';
import Add_Product from './pages/Add_product';
import Worker_page from './pages/worker_page';
import AddStore from './pages/Add_store';
import Product_page from './pages/Product_page';
import Products_list from './pages/Products_list';
import Profile from './pages/Profile.js';
import AddWorker from './pages/add_worker.js';
import AddProductListing from './pages/Add_product_listing';
import RepairProduct from './pages/Repair_product';
import RepairList from './pages/repairList.js';
import RepairEvaluation from './pages/repairEvaluation.js';
import CreateReport from './pages/Create_report';
import ViewReports from './pages/View_reports';
import EditProduct from './pages/Edit_product';
import Customer from './pages/CustomerService.js';
import Sitemap from './pages/Sitemap.js';
import Terms from './pages/Terms.js';
import Privacy from './pages/Privacy.js';
import Delivery from './pages/Delivery.js';
import Statistics from './pages/Statistics.js';
import CharityEvents from './pages/Charity_Events';
import CreateCharity from './pages/CreateCharity';
import Donate from './pages/Donate';
import InvoicePage from './pages/InvoicePage';
import MyOrders from './pages/MyOrders';
import OrderDetails from './pages/OrderDetails';
import ShippingMethodsAdmin from './pages/admin/ShippingMethodsAdmin';
import PrivateRoute from './components/PrivateRoute';


import './App.css';

function App() {
  const [user, setUser] = useState(null);

  useEffect(() => {
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
      setUser(JSON.parse(storedUser));
    }
  }, []);

  return (
    <Router>
      <PaymentProvider>
        <CartProvider>
          <Header user={user} setUser={setUser} />

          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/about" element={<About />} />
            <Route path="/login" element={<Login setUser={setUser} />} />
            <Route path="/register" element={<Register />} />
            <Route path="/profile" element={<Profile user={user} setUser={setUser} />} />
            <Route path="/add_product" element={<Add_Product />} />
            <Route path="/worker_page" element={<Worker_page />} />
            <Route path="/add_store" element={<AddStore />} />
            <Route path="/product_page/:id" element={<Product_page />} />
            <Route path="/products_list" element={<Products_list />} />
            <Route path="/checkout" element={<Checkout />} />
            <Route path="/add_worker" element={<AddWorker />} />
            <Route path="/add_product_listing" element={<AddProductListing />} />
            <Route path="/repair_product" element={<RepairProduct />} />
            <Route path="/RepairList" element={<RepairList />} />
            <Route path="/repair/:repairId" element={<RepairEvaluation />} />
            <Route path="/create_report" element={<CreateReport />} />
            <Route path="/view_reports" element={<ViewReports />} />
            <Route path="/edit_product/:id" element={<EditProduct />} />
            <Route path="/customer_service" element={<Customer />} />
            <Route path="/sitemap" element={<Sitemap />} />
            <Route path="/terms" element={<Terms />} />
            <Route path="/privacy" element={<Privacy />} />
            <Route path="/delivery" element={<Delivery />} />
            <Route path="/statistics" element={<Statistics />} />
            <Route path="/charity-events" element={<CharityEvents />} />
            <Route path="/create-charity" element={<CreateCharity />} />
            <Route path="/donate/:charityId" element={<Donate />} />
            <Route path="/charity/:charityId" element={<CharityEvents />} />
                  {/* New routes for payment and invoices */}
            <Route path="/payment-success" element={<PaymentSuccess />} />
            <Route path="/payment-cancel" element={<PaymentCancel />} />
            <Route path="/invoice/:invoiceId" element={<PrivateRoute><InvoicePage /></PrivateRoute>} />
            <Route path="/my-orders" element={<PrivateRoute><MyOrders /></PrivateRoute>} />
            <Route path="/order/:orderId" element={<PrivateRoute><OrderDetails /></PrivateRoute>} />

      {/* Admin routes */}
            <Route path="/admin/shipping" element={<PrivateRoute roles={['admin', 'employee']}><ShippingMethodsAdmin /></PrivateRoute>} />
          </Routes>
        </CartProvider>
      </PaymentProvider>
    </Router>
  );
}

export default App;