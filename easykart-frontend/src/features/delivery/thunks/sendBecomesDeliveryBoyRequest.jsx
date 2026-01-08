import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
export const sendBecomeDeliveryBoyRequest = createAsyncThunk(
    "user/becomeSeller",
    async (username, { rejectWithValue }) => {
        try {
            const res = await api.post(`/admin/users/request-deliveryboy/${username}`);
            return res.data;
        } catch (err) {
            return rejectWithValue(err?.response?.data || "Failed to request seller role");
        }
    }
);