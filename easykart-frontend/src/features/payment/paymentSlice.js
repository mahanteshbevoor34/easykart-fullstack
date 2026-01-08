import { createSlice } from "@reduxjs/toolkit";
import { createOrderThunk } from "./thunks/createOrderThunk";
import { verifyPaymentThunk } from "./thunks/verifyPaymentThunk";
const initialState = {
 loading: false,
 error: null,
 order: null,
 paymentVerified: false,
};
const paymentSlice = createSlice({
 name: "payment",
 initialState,
 reducers: {
   resetPaymentState(state) {
     state.loading = false;
     state.error = null;
     state.order = null;
     state.paymentVerified = false;
   },
 },
 extraReducers: (builder) => {
   builder
     .addCase(createOrderThunk.pending, (state) => {
       state.loading = true;
       state.error = null;
     })
     .addCase(createOrderThunk.fulfilled, (state, action) => {
       state.loading = false;
       state.order = action.payload;
     })
     .addCase(createOrderThunk.rejected, (state, action) => {
       state.loading = false;
       state.error = action.payload;
     })
     .addCase(verifyPaymentThunk.pending, (state) => {
       state.loading = true;
       state.error = null;
     })
     .addCase(verifyPaymentThunk.fulfilled, (state) => {
       state.loading = false;
       state.paymentVerified = true;
     })
     .addCase(verifyPaymentThunk.rejected, (state, action) => {
       state.loading = false;
       state.error = action.payload;
       state.paymentVerified = false;
     });
 },
});
export const { resetPaymentState } = paymentSlice.actions;
export default paymentSlice.reducer;