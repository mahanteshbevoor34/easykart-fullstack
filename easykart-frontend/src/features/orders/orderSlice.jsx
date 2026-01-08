import { createSlice } from "@reduxjs/toolkit";
import {fetchOrdersThunk} from "./thunks/fetchOrders";
import {fetchOrderByIdThunk} from "./thunks/fetchOrderById";
import {cancelOrderThunk} from "./thunks/cancelOrder";
import { placeOrderThunk } from "./thunks/placeOrder";

const initialState = {
    orders: [],
    currentOrder: null,
    loading: false,
    error: null,
};
const orderSlice = createSlice({
    name: "order",
    initialState,
    reducers: {
        resetCurrentOrder(state) {
            state.currentOrder = null;
            state.error = null;
            state.loading = false;
        }
    },
    extraReducers: builder => {
        builder
            .addCase(fetchOrdersThunk.pending, state => { state.loading = true; state.error = null; })
            .addCase(fetchOrdersThunk.fulfilled, (state, action) => {
                state.loading = false;
                state.orders = action.payload;
            })
            .addCase(fetchOrdersThunk.rejected, (state, action) => {
                state.loading = false;
                state.error = action.payload;
            })
            .addCase(fetchOrderByIdThunk.pending, state => { state.loading = true; state.error = null; })
            .addCase(fetchOrderByIdThunk.fulfilled, (state, action) => {
                state.loading = false;
                state.currentOrder = action.payload;
            })
            .addCase(fetchOrderByIdThunk.rejected, (state, action) => {
                state.loading = false;
                state.error = action.payload;
            })
            .addCase(cancelOrderThunk.pending, state => { state.loading = true; state.error = null; })
            .addCase(cancelOrderThunk.fulfilled, (state, action) => {
                state.loading = false;
                // Update order list & current order status as Cancelled
                const updatedId = action.payload;
                state.orders = state.orders.map(o => o.id === updatedId ? { ...o, status: "CANCELLED" } : o);
                if (state.currentOrder && state.currentOrder.id === updatedId) {
                    state.currentOrder.status = "CANCELLED";
                }
            })
            .addCase(cancelOrderThunk.rejected, (state, action) => {
                state.loading = false;
                state.error = action.payload;
            });
            // .addCase(placeOrderThunk.fulfilled, (state, action)=>{
            //     state.loading = false;
            //     state.orders = action.payload;
            // });
    }
});
export const { resetCurrentOrder } = orderSlice.actions;
export default orderSlice.reducer;