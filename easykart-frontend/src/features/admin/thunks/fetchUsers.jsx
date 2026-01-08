import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";

export const fetchUsersThunk = createAsyncThunk(
    "admin/fetchUsers",
    async (_, { rejectWithValue }) => {
        try {
            const response = await api.get("/admin/users");
            console.log("ADmin fetching user : ", response.data);
            return response.data || [];
        } catch (err) {
            return rejectWithValue(err.response?.data || "Failed to fetch users");
        }
    }
);