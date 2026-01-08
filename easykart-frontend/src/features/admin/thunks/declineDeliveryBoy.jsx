import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const declineDeliveryBoyThunk = createAsyncThunk(
 "admin/declineSeller",
 async (userId, { rejectWithValue }) => {
   try {
     await api.post(`/admin/decline-deliveryboy/${userId}`);
     return userId;
   } catch (err) {
     return rejectWithValue(err.response?.data || "Failed to decline seller");
   }
 }
);