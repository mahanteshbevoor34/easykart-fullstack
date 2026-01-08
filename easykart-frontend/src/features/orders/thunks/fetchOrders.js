import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
import myWait from "../../../mywaitingpromise/myWaitingPromise";

export const fetchOrdersThunk = createAsyncThunk(
    "order/fetchOrders",
    async (_, { rejectWithValue }) => {
        try {
            await myWait();
            const response = await api.get("/orders/my");
            return response.data || [];
        } catch (err) {
            return rejectWithValue(err.response?.data || 'Failed to fetch orders');
        }
    }
);