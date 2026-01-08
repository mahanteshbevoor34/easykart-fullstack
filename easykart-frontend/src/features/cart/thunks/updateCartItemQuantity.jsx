import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
export const updateCartItemQuantityThunk = createAsyncThunk(
    "cart/updateQuantity",
    async ({ id, quantity }, { rejectWithValue }) => {
        try {
            const response = await api.put(`/cart/update/${id}`, { quantity });
            return response.data; // updated cart item or status
        } catch (error) {
            return rejectWithValue(error.response?.data || "Quantity update failed");
        }
    }
);