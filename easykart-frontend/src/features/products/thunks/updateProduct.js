import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
import myWait from "../../../mywaitingpromise/myWaitingPromise";

export const updateProductThunk = createAsyncThunk(
 "seller/updateProduct",
 async ({ id, formData }, { rejectWithValue }) => {
   try {
     await myWait();
     const response = await api.put(`/products/update/${id}`, formData, {
       headers: { "Content-Type": "multipart/form-data" },
     });
     return response.data;
   } catch (err) {
     return rejectWithValue(err.response?.data || "Failed to update product");
   }
 }
);