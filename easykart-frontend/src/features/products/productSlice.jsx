import { createSlice } from "@reduxjs/toolkit";
import {fetchProductsThunk} from "./thunks/fetchProducts";
import {addProductThunk} from "./thunks/addProduct";
import {updateProductThunk} from "./thunks/updateProduct";
import  {deleteProductThunk} from "./thunks/deleteProduct";
import { fetchProductByIdThunk } from "./thunks/fetchProductsById";
import { fetchCartThunk } from "../cart/thunks/fetchCart";

const initialState = {
    products: [],
    currentProduct: null,
    loading: false,
    error: null,
    searchQuery: ""
};

const productSlice = createSlice({
    name: "product",
    initialState,
    reducers: {
        resetCurrentProduct: state => {
            state.currentProduct = null;
            state.error = null;
            state.loading = false;
        }
    },
    extraReducers: builder => {
        builder
            // fetch all products
            .addCase(fetchProductsThunk.pending, state => {
                state.loading = true; state.error = null;
            })
            .addCase(fetchProductsThunk.fulfilled, (state, action) => {
                state.loading = false;
                state.products = action.payload.products;
                state.searchQuery = action.payload.search || "";

            })
            .addCase(fetchProductsThunk.rejected, (state, action) => {
                state.loading = false;
                state.error = action.payload;
            })
            // fetch product by id
            .addCase(fetchProductByIdThunk.pending, state => {
                state.loading = true; state.error = null;
            })
            .addCase(fetchProductByIdThunk.fulfilled, (state, action) => {
                state.loading = false;
                state.currentProduct = action.payload;
            })
            .addCase(fetchProductByIdThunk.rejected, (state, action) => {
                state.loading = false;
                state.error = action.payload;
            })
            // add product
            .addCase(addProductThunk.pending, state => {
                state.loading = true; state.error = null;
            })
            .addCase(addProductThunk.fulfilled, (state, action) => {
                state.loading = false;
                state.products.push(action.payload);
            })
            .addCase(addProductThunk.rejected, (state, action) => {
                state.loading = false;
                state.error = action.payload;
            })
            // update product
            .addCase(updateProductThunk.pending, state => {
                state.loading = true; state.error = null;
            })
            .addCase(updateProductThunk.fulfilled, (state, action) => {
                state.loading = false;
                const index = state.products.findIndex(p => p.id === action.payload.id);
                if (index !== -1) state.products[index] = action.payload;
                if (state.currentProduct && state.currentProduct.id === action.payload.id)
                    state.currentProduct = action.payload;
            })
            .addCase(updateProductThunk.rejected, (state, action) => {
                state.loading = false;
                state.error = action.payload;
            })
            // delete product
            .addCase(deleteProductThunk.pending, state => {
                state.loading = true; state.error = null;
            })
            .addCase(deleteProductThunk.fulfilled, (state, action) => {
                state.loading = false;
                state.products = state.products.filter(p => p.id !== action.payload);
            })
            .addCase(deleteProductThunk.rejected, (state, action) => {
                state.loading = false;
                state.error = action.payload;
            })
    },
});
export const { resetCurrentProduct } = productSlice.actions;
export default productSlice.reducer;