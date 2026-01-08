import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const approveSellerThunk = createAsyncThunk(
 "admin/approveSeller",
 async (userId, { rejectWithValue }) => {
   try {
     await api.post(`/admin/approve-seller/${userId}`);
     return userId;
   } catch (err) {
     return rejectWithValue(err.response?.data || "Failed to approve seller");
   }
 }
);