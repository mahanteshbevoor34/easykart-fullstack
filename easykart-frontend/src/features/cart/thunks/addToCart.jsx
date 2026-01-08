import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
export const addToCartThunk = createAsyncThunk(
  "cart/addToCart",
  async ({ productId, quantity }, { rejectWithValue }) => {
    try {
      // Send {productId, quantity} in payload as per CartItemDTO
      const response = await api.post("/cart", { productId, quantity });
      return response.data; // optionally return updated cart or success flag
    } catch (err) {
      return rejectWithValue(err.response?.data || "Failed to add to cart");
    }
  }
);