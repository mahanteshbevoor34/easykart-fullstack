import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const declineSellerThunk = createAsyncThunk(
 "admin/declineSeller",
 async (userId, { rejectWithValue }) => {
   try {
     await api.post(`/admin/decline-seller/${userId}`);
     return userId;
   } catch (err) {
     return rejectWithValue(err.response?.data || "Failed to decline seller");
   }
 }
);