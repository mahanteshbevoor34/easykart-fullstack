import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
import myWait from "../../../mywaitingpromise/myWaitingPromise";

export const fetchProfileThunk = createAsyncThunk(
 "profile/fetchProfile",
 async (_, { rejectWithValue }) => {
   try {
    await myWait();
     const response = await api.get("/user/profile");
     return response.data;
   } catch (err) {
     return rejectWithValue(err.response?.data || "Failed to fetch profile");
   }
 }
);