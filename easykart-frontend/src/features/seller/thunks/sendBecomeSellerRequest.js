import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
export const sendBecomeSellerRequest = createAsyncThunk(
    "user/becomeSeller",
    async (username, { rejectWithValue }) => {
        try {
            const res = await api.post(`/admin/users/request-seller/${username}`);
            console.log("response from applying seller...", res.data);
            return res.data;
        } catch (err) {
            return rejectWithValue(err?.response?.data || "Failed to request seller role");
        }
    }
);