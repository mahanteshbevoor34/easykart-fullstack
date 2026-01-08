import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const fetchPendingDeliveryBoysThunk = createAsyncThunk(
 "admin/fetchPendingDeliveryBoys",
 async (_, { rejectWithValue }) => {
   try {
     const response = await api.get("/admin/pending-deliveryboys");
     console.log("Pending approvalas for delivery boys : ", response.data);
     return response.data || [];
   } catch (err) {
     return rejectWithValue(err.response?.data || "Failed to fetch pending delivery boys");
   }
 }
);