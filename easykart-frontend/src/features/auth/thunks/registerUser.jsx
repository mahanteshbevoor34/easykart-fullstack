import { createAsyncThunk } from '@reduxjs/toolkit';
import api from '../../../api/axiosConfig';
export const registerUserThunk = createAsyncThunk(
    'auth/registerUser',
    async (registerData, { rejectWithValue }) => {
        try {
            const res = await api.post('/auth/register', registerData);
            return res.data;
        } catch (err) {
            return rejectWithValue(err.response?.data || "Registration failed");
        }
    }
);