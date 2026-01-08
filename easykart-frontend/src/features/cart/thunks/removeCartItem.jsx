import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const removeCartItemThunk = createAsyncThunk(
 "cart/removeItem",
 async (cartItemId, { rejectWithValue }) => {
   try {
     await api.delete(`/cart/remove/${cartItemId}`);
     return cartItemId;
   } catch (err) {
     return rejectWithValue(err.response?.data || 'Failed to remove item');
   }
 }
);