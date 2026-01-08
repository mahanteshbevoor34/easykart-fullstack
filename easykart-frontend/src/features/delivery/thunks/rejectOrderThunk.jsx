import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
export const rejectOrderThunk = createAsyncThunk(
    "delivery/rejectOrder",
     (orderId, { rejectWithValue }) => {
        try {
            const response =  api.post(`/delivery/reject/${orderId}`);
            // Return any response data if needed, or just orderId to remove from UI
            return orderId;
        } catch (err) {
            return rejectWithValue(err.response?.data?.message || "Failed to reject order");
        }
    }
);