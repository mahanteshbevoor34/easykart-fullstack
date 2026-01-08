import { createSlice } from "@reduxjs/toolkit";
import {fetchNearbyOrdersThunk} from "../delivery/thunks/fetchNearbyOrders";
import {fetchMyDeliveriesThunk} from "../delivery/thunks/fetchMyDeliveries";
import {acceptOrderThunk} from "../delivery/thunks/acceptOrder";
import {cancelDeliveryThunk} from "../delivery/thunks/cancelDelivery";

const initialState = {
    nearbyOrders: [],
    myDeliveries: [],
    loadingNearby: false,
    loadingDeliveries: false,
    errorNearby: null,
    errorDeliveries: null,
};
const deliverySlice = createSlice({
    name: "delivery",
    initialState,
    reducers: {},
    extraReducers: builder => {
        builder
            // nearby orders
            .addCase(fetchNearbyOrdersThunk.pending, (state) => {
                state.loadingNearby = true;
                state.errorNearby = null;
            })
            .addCase(fetchNearbyOrdersThunk.fulfilled, (state, action) => {
                state.loadingNearby = false;
                state.nearbyOrders = action.payload;
            })
            .addCase(fetchNearbyOrdersThunk.rejected, (state, action) => {
                state.loadingNearby = false;
                state.errorNearby = action.payload;
            })
            // my deliveries
            .addCase(fetchMyDeliveriesThunk.pending, (state) => {
                state.loadingDeliveries = true;
                state.errorDeliveries = null;
            })
            .addCase(fetchMyDeliveriesThunk.fulfilled, (state, action) => {
                state.loadingDeliveries = false;
                state.myDeliveries = action.payload;
            })
            .addCase(fetchMyDeliveriesThunk.rejected, (state, action) => {
                state.loadingDeliveries = false;
                state.errorDeliveries = action.payload;
            })
            // accept order
            .addCase(acceptOrderThunk.pending, (state) => {
                state.errorNearby = null;
            })
            .addCase(acceptOrderThunk.fulfilled, (state, action) => {
                // Remove accepted order from nearby orders and add to my deliveries
                const acceptedOrder = action.payload;
                state.nearbyOrders = state.nearbyOrders.filter(o => o.id !== acceptedOrder.id);
                state.myDeliveries.push(acceptedOrder);
            })
            .addCase(acceptOrderThunk.rejected, (state, action) => {
                state.errorNearby = action.payload;
            })
            // cancel delivery
            .addCase(cancelDeliveryThunk.pending, (state) => {
                state.errorDeliveries = null;
            })
            .addCase(cancelDeliveryThunk.fulfilled, (state, action) => {
                const canceledId = action.payload;
                state.myDeliveries = state.myDeliveries.filter(delivery => delivery.id !== canceledId);
            })
            .addCase(cancelDeliveryThunk.rejected, (state, action) => {
                state.errorDeliveries = action.payload;
            });
    }
});
export default deliverySlice.reducer;