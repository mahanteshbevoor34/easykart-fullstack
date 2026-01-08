import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const acceptOrderThunk = createAsyncThunk(
    "delivery/acceptOrder",
    async (orderId, { rejectWithValue }) => {
        try {
            const response = await api.post(`/delivery/accept/${orderId}`);
            return response.data;
        } catch (err) {
            return rejectWithValue(err.response?.data || "Failed to accept order");
        }
    }
);