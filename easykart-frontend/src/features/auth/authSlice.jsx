import { createSlice } from '@reduxjs/toolkit';
import { loginUserThunk } from './thunks/loginUser';
import { registerUserThunk } from './thunks/registerUser';
const initialState = {
    loading: false,
    error: null,
    token: localStorage.getItem("jwt_token") || null,
    role: localStorage.getItem("user_role") || null,
    username: localStorage.getItem("user_name") || null
};
const authSlice = createSlice({
    name: 'auth',
    initialState,
    reducers: {
        logout(state) {
            state.token = null;
            state.role = null;
            state.username = null;
            localStorage.removeItem('jwt_token');
            localStorage.removeItem('user_role');
            localStorage.removeItem('user_name');
        }
    },
    extraReducers: builder => {
        builder
            .addCase(loginUserThunk.pending, state => { state.loading = true; state.error = null; })
            .addCase(loginUserThunk.fulfilled, (state, action) => {
                state.loading = false;
                state.error = null;
                state.token = action.payload.token;
                state.role = action.payload.role;
                state.username = action.payload.username;
            })
            .addCase(loginUserThunk.rejected, (state, action) => {
                state.loading = false;
                state.error = action.payload || "Login Failed";
            })
        // registerUserThunk remains unchanged
    }
});
export const { logout } = authSlice.actions;
export default authSlice.reducer;