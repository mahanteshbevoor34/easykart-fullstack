import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
import myWait from "../../../mywaitingpromise/myWaitingPromise";

export const deleteProductThunk = createAsyncThunk(
    "product/delete",
    async (id, { rejectWithValue }) => {
        try {
             await myWait();
            await api.delete(`/products/${id}/delete`);
            return id;
        } catch (err) {
            return rejectWithValue(err.response?.data || "Failed to delete product");
        }
    }
);