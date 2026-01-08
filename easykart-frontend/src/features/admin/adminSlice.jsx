import { createSlice } from "@reduxjs/toolkit";
import {fetchUsersThunk} from "./thunks/fetchUsers";
import {approveSellerThunk} from "./thunks/approveSeller";
import {removeUserThunk} from "./thunks/removeUser";
import {fetchPendingSellersThunk} from "./thunks/fetchPendingSellers";
import { fetchPendingDeliveryBoysThunk } from "./thunks/fetchPendingDeliveryBoys";
import { declineSellerThunk } from "./thunks/declineSeller";
import { approveDeliveryBoyThunk } from "./thunks/approveDeliveryBoy";
import { declineDeliveryBoyThunk } from "./thunks/declineDeliveryBoy";

const initialState = {
    users: [],
    pendingSellers: [],
    pendingDeliveryBoys:[],
    loadingUsers: false,
    loadingSellers: false,
    loadingDeliveryBoys: false,
    errorUsers: null,
    errorSellers: null,
    errorDeliveryBoy: null,
};
const adminSlice = createSlice({
    name: "admin",
    initialState,
    reducers: {},
    extraReducers: builder => {
        // Fetch users
        builder.addCase(fetchUsersThunk.pending, (state) => {
            state.loadingUsers = true;
            state.errorUsers = null;
        });
        builder.addCase(fetchUsersThunk.fulfilled, (state, action) => {
            state.loadingUsers = false;
            state.users = action.payload;
        });
        builder.addCase(fetchUsersThunk.rejected, (state, action) => {
            state.loadingUsers = false;
            state.errorUsers = action.payload;
        });
        // Fetch pending sellers
        builder.addCase(fetchPendingSellersThunk.pending, (state) => {
            state.loadingSellers = true;
            state.errorSellers = null;
        });
        builder.addCase(fetchPendingSellersThunk.fulfilled, (state, action) => {
            state.loadingSellers = false;
            state.pendingSellers = action.payload;
        });
        builder.addCase(fetchPendingSellersThunk.rejected, (state, action) => {
            state.loadingSellers = false;
            state.errorSellers = action.payload;
        });
        // Approve seller
        builder.addCase(approveSellerThunk.pending, (state) => {
            state.loadingSellers = true;
            state.errorSellers = null;
        });
        builder.addCase(approveSellerThunk.fulfilled, (state, action) => {
            const approvedId = action.payload;
            state.loadingSellers = false;
            // Remove approved seller from pending list
            state.pendingSellers = state.pendingSellers.filter(s => s.id !== approvedId);
            // Also update users list (you can refetch)
        });
        builder.addCase(approveSellerThunk.rejected, (state, action) => {
            state.loadingSellers = false;
            state.errorSellers = action.payload;
        });
        // Remove user
        builder.addCase(removeUserThunk.pending, (state) => {
            state.loadingUsers = true;
            state.errorUsers = null;
        });
        builder.addCase(removeUserThunk.fulfilled, (state, action) => {
            const removedId = action.payload;
            state.loadingUsers = false;
            state.users = state.users.filter(u => u.id !== removedId);
            // Optionally also remove from pending sellers list
            state.pendingSellers = state.pendingSellers.filter(s => s.id !== removedId);
        });
        builder.addCase(removeUserThunk.rejected, (state, action) => {
            state.loadingUsers = false;
            state.errorUsers = action.payload;
        });
        // Fetch pending deliveryboy
        builder.addCase(fetchPendingDeliveryBoysThunk.pending, (state) => {
            state.loadingDeliveryBoys = true;
            state.errorDeliveryBoy = null;
        });
        builder.addCase(fetchPendingDeliveryBoysThunk.fulfilled, (state, action) => {
            state.loadingDeliveryBoys = false;
            state.pendingDeliveryBoys = action.payload;
        });
        builder.addCase(fetchPendingDeliveryBoysThunk.rejected, (state, action) => {
            state.loadingDeliveryBoys = false;
            state.errorDeliveryBoy = action.payload;
        });
        // // Fetch pending deliveryboy
        // // builder.addCase(approveSellerThunk.fulfilled, (state, action) => {
        // //     state.pendingSellers = state.pendingSellers.filter((s)=> s.id !== action.meta.arg);
        // // });
        //  builder.addCase(declineSellerThunk.fulfilled, (state, action) => {
        //     state.pendingSellers = state.pendingSellers.filter((s)=> s.id !== action.meta.arg);
        // });
        //  builder.addCase(approveDeliveryBoyThunk.fulfilled, (state, action) => {
        //    state.pendingDeliveryBoys = state.pendingDeliveryBoys.filter((s)=> s.id !== action.meta.arg);
        // });
        //  builder.addCase(declineDeliveryBoyThunk.fulfilled, (state, action) => {
        //    state.pendingDeliveryBoys = state.pendingDeliveryBoys.filter((s)=> s.id !== action.meta.arg);
        // });
        // //  builder.addCase(removeUserThunk.fulfilled, (state, action) => {
        // //     state.users = state.users.filter((u)=> u.id !== action.meta,arg);
        // // });
       

    }
});
export default adminSlice.reducer;