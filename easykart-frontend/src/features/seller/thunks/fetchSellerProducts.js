import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const fetchSellerProductsThunk = createAsyncThunk(
    "seller/fetchProducts",
    async (username, { rejectWithValue }) => {
        try {
            const response = await api.get(`/products/seller/${username}`);
            console.log(response.data); // Add endpoint accordingly
            return response.data;
        } catch (err) {
            return rejectWithValue(err.response?.data || "Failed to fetch seller products");
        }
    }
);