import { createSlice } from "@reduxjs/toolkit";
import {fetchProfileThunk} from "./thunks/fetchProfile";
import {updateProfileThunk} from "./thunks/updateProfile";

const initialState = {
    profile: null,
    loading: false,
    error: null,
};
const profileSlice = createSlice({
    name: "profile",
    initialState,
    reducers: {},
    extraReducers: builder => {
        builder
            .addCase(fetchProfileThunk.pending, state => {
                state.loading = true;
                state.error = null;
            })
            .addCase(fetchProfileThunk.fulfilled, (state, action) => {
                state.loading = false;
                state.profile = action.payload;
            })
            .addCase(fetchProfileThunk.rejected, (state, action) => {
                state.loading = false;
                state.error = action.payload;
            })
            .addCase(updateProfileThunk.pending, state => {
                state.loading = true;
                state.error = null;
            })
            .addCase(updateProfileThunk.fulfilled, (state, action) => {
                state.loading = false;
                state.profile = action.payload;
            })
            .addCase(updateProfileThunk.rejected, (state, action) => {
                state.loading = false;
                state.error = action.payload;
            });
    },
});
export default profileSlice.reducer;