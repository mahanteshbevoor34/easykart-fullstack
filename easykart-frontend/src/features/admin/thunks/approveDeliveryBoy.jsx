import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const approveDeliveryBoyThunk = createAsyncThunk(
 "admin/approveSeller",
 async (userId, { rejectWithValue }) => {
   try {
     await api.post(`/admin/approve-deliveryboy/${userId}`);
     return userId;
   } catch (err) {
     return rejectWithValue(err.response?.data || "Failed to approve seller");
   }
 }
);