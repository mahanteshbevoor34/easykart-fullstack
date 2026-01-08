import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const fetchNearbyOrdersThunk = createAsyncThunk(
    "delivery/fetchNearbyOrders",
    async (pincode, { rejectWithValue }) => {
        try {
            const response = await api.get(`/delivery/nearby`);
            console.log("Response for near by orders ", response.data);
            return response.data || [];
        } catch (err) {
            return rejectWithValue(err.response?.data || "Failed to fetch nearby orders");
        }
    }
);