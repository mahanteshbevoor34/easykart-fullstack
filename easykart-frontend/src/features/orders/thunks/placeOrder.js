import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
export const placeOrderThunk = createAsyncThunk(
    "order/placeOrder",
    async (requestPayload, { rejectWithValue }) => {
        console.log("Dtata before sending to backedn : ",requestPayload);
        try {
            const res = await api.post("/orders/place", requestPayload);

            console.log("From order response placing : ", res.data);
            return res.data; // Expecting OrderDTO
        } catch (err) {
            return rejectWithValue(err?.response?.data || "Failed to place order");
        }
    }
)