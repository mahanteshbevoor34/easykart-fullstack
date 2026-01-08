import { configureStore } from '@reduxjs/toolkit';
import authReducer from '../features/auth/authSlice';
import productReducer from '../features/products/productSlice';
import cartReducer from '../features/cart/cartSlice';
import orderReducer from '../features/orders/orderSlice';
import adminReducer from "../features/admin/adminSlice";
import sellerReducer from "../features/seller/sellerSlice";
import profileReducer from "../features/profile/profileSlice";
import deliveryReducer from "../features/delivery/deliverySlice";
import paymentReducer from "../features/payment/paymentSlice";
// Add more reducers as needed
const store = configureStore({
 reducer: {
   auth: authReducer,
   product: productReducer,
   cart: cartReducer,
   order: orderReducer,
   admin: adminReducer,
   seller: sellerReducer,
   profile: profileReducer,
   delivery: deliveryReducer,
   payment: paymentReducer
   // ...other slices
 },
 // (optionally) add devTools, middleware
});
export default store;