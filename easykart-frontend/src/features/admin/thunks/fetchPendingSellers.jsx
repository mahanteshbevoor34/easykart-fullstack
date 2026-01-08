import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const fetchPendingSellersThunk = createAsyncThunk(
 "admin/fetchPendingSellers",
 async (_, { rejectWithValue }) => {
   try {
     const response = await api.get("/admin/pending-sellers");
     console.log("Pending approvalas for seller : ", response.data);
     return response.data || [];
   } catch (err) {
     return rejectWithValue(err.response?.data || "Failed to fetch pending sellers");
   }
 }
);