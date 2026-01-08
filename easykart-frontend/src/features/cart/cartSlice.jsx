import { createSlice } from "@reduxjs/toolkit";
import { fetchCartThunk } from "./thunks/fetchCart";
import { removeCartItemThunk } from "./thunks/removeCartItem";
import { addToCartThunk } from "./thunks/addToCart";
import { updateCartItemThunk } from "./thunks/updateCartItem";

const initialState = {
    cartItems: [],
    loading: false,
    error: null,
};

const cartSlice = createSlice({
    name: "cart",
    initialState,
    reducers: {},
    extraReducers: builder => {
        builder
            .addCase(fetchCartThunk.pending, state => {
                state.loading = true; state.error = null;
            })
            .addCase(fetchCartThunk.fulfilled, (state, action) => {
                state.loading = false;
                state.cartItems = action.payload?.items || action.payload || [];
            })
            .addCase(fetchCartThunk.rejected, (state, action) => {
                state.loading = false; state.error = action.payload;
            })
            .addCase(addToCartThunk.fulfilled, (state) => {
                // Optional: depending on backend API, may refetch cart
            })
            .addCase(updateCartItemThunk.fulfilled, (state, action) => {
                const { cartItemId, quantity } = action.payload;
                const item = state.cartItems.find(i => i.id === cartItemId);
                if (item) {
                    item.quantity = quantity;
                }
            })
            .addCase(removeCartItemThunk.fulfilled, (state, action) => {
                state.cartItems = state.cartItems.filter(item => item.id !== action.payload);
            });
    },
});
export default cartSlice.reducer;