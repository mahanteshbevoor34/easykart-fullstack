import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const cancelDeliveryThunk = createAsyncThunk(
 "delivery/cancelDelivery",
 async (orderId, { rejectWithValue }) => {
   try {
     const response = await api.post(`/delivery/orders/cancel/${orderId}`);
     return orderId;
   } catch (err) {
     return rejectWithValue(err.response?.data || "Failed to cancel delivery");
   }
 }
);