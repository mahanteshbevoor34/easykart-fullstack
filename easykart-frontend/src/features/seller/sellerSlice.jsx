import { createSlice } from "@reduxjs/toolkit";
import {fetchSellerProductsThunk} from "./thunks/fetchSellerProducts";
import {fetchSellerOrdersThunk} from "./thunks/fetchSellerOrders";

const initialState = {
    products: [],
    orders: [],
    loadingProducts: false,
    loadingOrders: false,
    errorProducts: null,
    errorOrders: null,
};
const sellerSlice = createSlice({
    name: "seller",
    initialState,
    reducers: {},
    extraReducers: builder => {
        builder
            // Fetch Seller Products
            .addCase(fetchSellerProductsThunk.pending, state => {
                state.loadingProducts = true;
                state.errorProducts = null;
            })
            .addCase(fetchSellerProductsThunk.fulfilled, (state, action) => {
                state.loadingProducts = false;
                state.products = action.payload;
            })
            .addCase(fetchSellerProductsThunk.rejected, (state, action) => {
                state.loadingProducts = false;
                state.errorProducts = action.payload;
            })
            // Fetch Seller Orders
            .addCase(fetchSellerOrdersThunk.pending, state => {
                state.loadingOrders = true;
                state.errorOrders = null;
            })
            .addCase(fetchSellerOrdersThunk.fulfilled, (state, action) => {
                state.loadingOrders = false;
                state.orders = action.payload;
            })
            .addCase(fetchSellerOrdersThunk.rejected, (state, action) => {
                state.loadingOrders = false;
                state.errorOrders = action.payload;
            });
    },
});
export default sellerSlice.reducer;