import React from "react";
import { BrowserRouter as Router, Routes, Route, Navigate } from "react-router-dom";
import { Provider } from "react-redux";
import store from "./app/store";
import Navbar from "./components/Navbar";
import Footer from "./components/Footer";
import ErrorPage from "./components/ErrorPage";
import Home from "./features/products/Home";
import Login from "./features/auth/Login";
import Register from "./features/auth/Register";
import ProtectedRoute from "./features/auth/ProtectedRoute";
import ProductDetails from "./features/products/ProductDetails";
import Cart from "./features/cart/Cart";
import OrdersList from "./features/orders/OrdersList";
import OrderDetails from "./features/orders/OrderDetails";
import Profile from "./features/profile/Profile";
import SellerDashboard from "./features/seller/SellerDashboard";
import AdminDashboard from "./features/admin/AdminDashboard";
import DeliveryDashboard from "./features/delivery/DeliveryDashboard";
import AddProduct from "./features/products/AddProduct";
import PaymentComponent from "./features/payment/PaymentComponent";
import CategoryPage from "./features/products/CategoryPage";
import ShowProducts from "./features/products/ShowProducts";
// Optional: UserDashboard component combining profile + orders
// const UserDashboard = () => (
//   <>
//     <Profile />
//     <OrdersList />
//   </>
// );
const App = () => {
  return (
    <Provider store={store}>
      <Router>
        <Navbar />
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/product/:id" element={<ProductDetails />} />
          <Route path="/add-product" element={<AddProduct />} />
          <Route path="/orders/:id" element={<OrderDetails />} />
          <Route path="/category/:categoryName" element={<CategoryPage />} />
          <Route path="/all-products" element={<ShowProducts/>}></Route>
          {/* <Route path="/user-dash" element={<UserDashboard/>}></Route> */}


          {/* User protected routes */}
          <Route path="/cart" element={
            <ProtectedRoute>
              <Cart />
            </ProtectedRoute>
          } />
          <Route path="/orders" element={
            <ProtectedRoute>
              <OrdersList />
            </ProtectedRoute>
          } />
          <Route path="/profile" element={
            <ProtectedRoute>
              <Profile />
            </ProtectedRoute>
          } />
          {/* <Route path="/user-dashboard" element={
            <ProtectedRoute>
              <UserDashboard />
            </ProtectedRoute>
          } /> */}
          {/* Seller protected routes */}
          <Route path="/seller-dashboard" element={
            <ProtectedRoute>
              <SellerDashboard />
            </ProtectedRoute>
          } />
          {/* Admin protected routes */}
          <Route path="/admin-dashboard" element={
            <ProtectedRoute>
              <AdminDashboard />
            </ProtectedRoute>
          } />
          {/* Delivery protected routes */}
          <Route path="/delivery-dashboard" element={
            <ProtectedRoute>
              <DeliveryDashboard />
            </ProtectedRoute>
          } />
          {/* Delivery protected routes */}
          <Route path="/delivery-dashboard" element={
            <ProtectedRoute>
              <OrderDetails />
            </ProtectedRoute>
          } />
          <Route path="/payment" element={
            <ProtectedRoute>
              <PaymentComponent />
            </ProtectedRoute>
          } />
          <Route path="/all-products" element={
            <ProtectedRoute>
              <ShowProducts />
            </ProtectedRoute>
          } />
          <Route path="*" element={<ErrorPage />} />
        </Routes>
        <Footer />
      </Router>
    </Provider>
  );
};
export default App;