import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
export const loginUserThunk = createAsyncThunk(
    'auth/loginUser',
    async (loginData, { rejectWithValue }) => {
        try {
            const res = await api.post('/auth/login', loginData);
            // res.data will be {token, role, username}
            localStorage.setItem('jwt_token', res.data.token);
            localStorage.setItem('user_role', res.data.roles);         // Store role for later use in navbar
            localStorage.setItem('user_name', res.data.username); 
            console.log("role:", res.data.roles);    // Store username if needed
            return res.data; // { token, role, username }
        } catch (err) {
            return rejectWithValue(err.response?.data || "Login failed");
        }
    }
);