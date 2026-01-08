import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const fetchMyDeliveriesThunk = createAsyncThunk(
 "delivery/fetchMyDeliveries",
 async (_, { rejectWithValue }) => {
   try {
     const response = await api.get("/delivery/my-deliveries");
     return response.data || [];
   } catch (err) {
     return rejectWithValue(err.response?.data || "Failed to fetch deliveries");
   }
 }
);