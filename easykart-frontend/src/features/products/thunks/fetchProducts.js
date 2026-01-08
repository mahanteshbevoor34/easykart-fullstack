import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
import myWait from "../../../mywaitingpromise/myWaitingPromise";

export const fetchProductsThunk = createAsyncThunk(
    "product/fetchAll",
    async (search = "", { rejectWithValue }) => {
        try {
            await myWait();
            const url = search ? `/products/search?q=${encodeURIComponent(search)}` : ("/products");
            const response = await api.get(url, {
                headers: { "Content-Type": "multipart/form-data" }
            });
            return {products: response.data, search};
        } catch (err) {
            return rejectWithValue(err.response?.data || "Failed to fetch products");
        }
    }
);