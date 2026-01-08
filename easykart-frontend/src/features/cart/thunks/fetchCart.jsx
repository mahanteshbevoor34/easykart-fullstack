import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
import myWait from "../../../mywaitingpromise/myWaitingPromise";

export const fetchCartThunk = createAsyncThunk(
 "cart/fetchCart",
 async (_, { rejectWithValue }) => {
   try {
     const response = await api.get("/cart");
     return response.data.items;
   } catch (err) {
     return rejectWithValue(err.response?.data || 'Failed to load cart');
   }
 }
);