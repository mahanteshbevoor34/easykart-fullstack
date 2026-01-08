import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
import myWait from "../../../mywaitingpromise/myWaitingPromise";

export const addProductThunk = createAsyncThunk(
    "product/add",
    async (productData, { rejectWithValue }) => {
        try {
             await myWait();
            const response = await api.post("/products/seller/add", productData,{
                headers: { "Content-Type": "multipart/form-data" },
            });
            return response.data;
        } catch (err) {
            return rejectWithValue(err.response?.data || "Failed to add product");
        }
    }
);