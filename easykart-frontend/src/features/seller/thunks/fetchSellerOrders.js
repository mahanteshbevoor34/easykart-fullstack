import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const fetchSellerOrdersThunk = createAsyncThunk(
    "seller/fetchOrders",
    async (_, { rejectWithValue }) => {
        try {
            const response = await api.get("/orders/seller"); // Adjust endpoint accordingly
            return response.data;
        } catch (err) {
            return rejectWithValue(err.response?.data || "Failed to fetch seller orders");
        }
    }
);