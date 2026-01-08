import { combineReducers } from 'redux';
import authReducer from '../features/auth/authSlice';
import productReducer from '../features/products/productSlice';
import cartReducer from '../features/cart/cartSlice';
import orderReducer from '../features/orders/orderSlice';
import adminReducer from "../features/admin/adminSlice";
import sellerReducer from "../features/seller/sellerSlice";
import profileReducer from "../features/profile/profileSlice";
import deliveryReducer from "../features/delivery/deliverySlice";

const rootReducer = combineReducers({
   auth: authReducer,
   product: productReducer,
   cart: cartReducer,
   order: orderReducer,
   admin: adminReducer,
   seller: sellerReducer,
   profile: profileReducer,
   delivery: deliveryReducer
 // ... other reducers
});
export default rootReducer;