
// thunks/createOrderThunk.js
import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
export const createOrderThunk = createAsyncThunk(
  "payment/createOrder",
  async ({ amount, orderId }, { rejectWithValue }) => {
    try {
      // send as POST with query params (backend expects @RequestParam)
      const response = await api.post(
        "/payment/create-order",
        null,
        {
          params: { amount, orderId },
          headers: { "Content-Type": "application/json" }, // fine for query params
        }
      );
      // response.data may already be parsed JSON or a JSON string.
      // Try to normalize into an object safely:
      const payload = typeof response.data === "string" ? JSON.parse(response.data) : response.data;
      return payload;
    } catch (err) {
      console.error("createOrderThunk error:", err.response?.status, err.response?.data || err.message);
      return rejectWithValue(err.response?.data || err.message || "Error creating order");
    }
  }
);