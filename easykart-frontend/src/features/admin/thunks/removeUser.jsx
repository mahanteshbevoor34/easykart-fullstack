import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const removeUserThunk = createAsyncThunk(
 "admin/removeUser",
 async (userId, { rejectWithValue }) => {
   try {
     await api.delete(`/admin/user/${userId}`);
     return userId;
   } catch (err) {
     return rejectWithValue(err.response?.data || "Failed to remove user");
   }
 }
);