import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
import myWait from "../../../mywaitingpromise/myWaitingPromise";

export const fetchOrderByIdThunk = createAsyncThunk(
    "order/fetchOrderById",
    async (orderId, { rejectWithValue }) => {
        try {
            await myWait();
            const response = await api.get(`/orders/${orderId}`);
            return response.data;
        } catch (err) {
            return rejectWithValue(err.response?.data || 'Failed to fetch order');
        }
    }
);