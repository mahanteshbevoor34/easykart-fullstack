// src/hooks/useCartActions.js
import { useDispatch, useSelector } from "react-redux";
import { addToCartThunk } from "../features/cart/thunks/addToCart";
import { removeCartItemThunk } from "../features/cart/thunks/removeCartItem";
import { fetchCartThunk } from "../features/cart/thunks/fetchCart";
import { useNavigate } from "react-router-dom";
export const useCartActions = () => {
    const dispatch = useDispatch();
    const navigate = useNavigate();
    const { token } = useSelector(state => state.auth);
    const { cartItems } = useSelector(state => state.cart);
    const ensureLogin = () => {
        if (!token) {
            alert("Please login to continue.");
            navigate("/login");
            return false;
        }
        return true;
    };
    const refresh = () => dispatch(fetchCartThunk());
    const add = async (productId) => {
        if (!ensureLogin()) return;
        await dispatch(addToCartThunk({ productId, quantity: 1 }));
        refresh();
    };
    const remove = async (productId) => {
        if (!ensureLogin()) return;
        const item = cartItems.find(i => i.productId === productId);
        if (!item) return;
        if (item.quantity > 1) {
            await dispatch(addToCartThunk({ productId, quantity: -1 }));
        } else {
            await dispatch(removeCartItemThunk(item.id));
        }
        refresh();
    };
    const updateQty = async (cartId, quantity) => {
        if (!ensureLogin()) return;
        await dispatch(addToCartThunk({ cartId, quantity })); // same thunk supports +/- qty
        refresh();
    };
    const getQty = (productId) => {
        const item = cartItems.find(i => i.productId === productId);
        return item ? item.quantity : 0;
    };
    return { add, remove, updateQty, getQty, refresh, cartItems };
};