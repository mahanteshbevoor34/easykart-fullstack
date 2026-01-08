import { useDispatch, useSelector } from "react-redux";
import ProductGrid from "../../components/ProductGrid";
import { Link, useNavigate } from "react-router-dom";
import { fetchProductsThunk } from "./thunks/fetchProducts";
import { fetchCartThunk } from "../cart/thunks/fetchCart";
import { removeCartItemThunk } from "../cart/thunks/removeCartItem";
import { useEffect } from "react";
import { addToCartThunk } from "../cart/thunks/addToCart";

export default function ShowProducts() {
    const dispatch = useDispatch();
    const navigate = useNavigate();
    const { products, loading, error, searchQuery } = useSelector((state) => state.product);
    const { cartItems } = useSelector((state) => state.cart);
    const { token } = useSelector((state) => state.auth);
    // 🧠 Fetch all products + current user's cart
    useEffect(() => {
        dispatch(fetchProductsThunk());
        if (token) dispatch(fetchCartThunk());
    }, [dispatch, token]);
    // 🧩 Check product quantity in cart
    const getCartQuantity = (productId) => {
        const item = cartItems.find((item) => item.productId === productId);
        return item ? item.quantity : 0;
    };
    // 🛒 Add to cart
    const handleAddToCart = async (productId) => {
        if (!token) {
            alert("Please login to add products to cart.");
            navigate("/login");
            return;
        }
        await dispatch(addToCartThunk({ productId, quantity: 1 }));
        dispatch(fetchCartThunk());
    };
    // 🗑️ Remove from cart (reduce quantity or remove item)
    const handleRemoveFromCart = async (productId) => {
        const item = cartItems.find((i) => i.productId === productId);
        if (!item) return; // not in cart
        if (item.quantity > 1) {
            // if more than 1, decrease quantity by 1
            await dispatch(addToCartThunk({ productId, quantity: -1 }));
        } else {
            // if 1, remove completely
            await dispatch(removeCartItemThunk(item.id));
        }
        dispatch(fetchCartThunk());
    };



    return (
        <>
            {loading && (<div className="text-center my-5"><div className="spinner-border text-primary"></div></div>)}
            {error && <div className="alert alert-danger">{error}</div>}
            {products.length === 0 && !loading && (<p>No products found</p>)}

            <div className="container py-4">
                {!searchQuery && !loading && (
                    <>
                        <h4 className="fw-bold text-dark mb-3">
                            ALL
                        </h4>
                        <ProductGrid
                            products={products}
                            limit={10000}
                            onAdd={handleAddToCart}
                            onRemove={handleRemoveFromCart}
                            getQty={getCartQuantity}
                        />
                    </>)}

                {/* FLOATING CART BUTTON */}
                {cartItems.length > 0 && (
                    <button className="btn btn-primary fab glow-border fw-bold">
                        <Link className="nav-link text-white" to="/cart">Go To Cart</Link>
                    </button>
                )}
            </div>
        </>
    );
}