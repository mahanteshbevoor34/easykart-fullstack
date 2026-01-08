
import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const updateCartItemThunk = createAsyncThunk(
 "cart/updateItem",
 async ({ cartItemId, quantity }, { rejectWithValue }) => {
   try {
     const response = await api.put(`/cart/update/${cartItemId}`, { quantity });
     return response.data;
   } catch (err) {
     return rejectWithValue(err.response?.data || 'Failed to update cart item');
   }
 }
);