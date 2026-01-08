import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const cancelOrderThunk = createAsyncThunk(
 "order/cancelOrder",
 async (orderId, { rejectWithValue }) => {
   try {
     const response = await api.post(`/orders/cancel/${orderId}`);
     return orderId;
   } catch (err) {
     return rejectWithValue(err.response?.data || 'Failed to cancel order');
   }
 }
);