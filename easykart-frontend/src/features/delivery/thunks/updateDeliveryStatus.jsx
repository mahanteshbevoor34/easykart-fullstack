import { createAsyncThunk } from "@reduxjs/toolkit";
import api from "../../../api/axiosConfig";
export const updateDeliveryStatusThunk = createAsyncThunk(
    "delivery/updateStatus",
     ({ orderId, status }, { rejectWithValue }) => {
        try {
            const response = api.post(
                `/delivery/status/${orderId}`,
                null,
                {
                    params: { status },
                }
            );

            console.log("Response after upating status ", response.data);
            return response.data; // updated OrderDTO
        } catch (err) {
            return rejectWithValue(
                err.response?.data?.message || "Failed to update delivery status"
            );
        }
    }
);