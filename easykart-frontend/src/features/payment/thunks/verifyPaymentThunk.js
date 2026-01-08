import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const verifyPaymentThunk = createAsyncThunk(
 "payment/verifyPayment",
 async (paymentData, { rejectWithValue }) => {
   try {
     const response = await api.post(`/payment/verify`, paymentData);
     return response.data;
   } catch (error) {
     return rejectWithValue(error.response?.data?.message || "Payment verification failed.");
   }
 }
);
 