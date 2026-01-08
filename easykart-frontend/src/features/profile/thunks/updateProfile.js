import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
import myWait from "../../../mywaitingpromise/myWaitingPromise";

export const updateProfileThunk = createAsyncThunk(
 "profile/updateProfile",
 async (profileData, { rejectWithValue }) => {
   try {
     await myWait();
     const response = await api.put("/user/profile/update", profileData);
     return response.data;
   } catch (err) {
     return rejectWithValue(err.response?.data || "Failed to update profile");
   }
 }
);