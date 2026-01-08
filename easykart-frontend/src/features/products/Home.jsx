import { useEffect } from "react";
import { useSelector, useDispatch } from "react-redux";
import { fetchProductsThunk } from "../products/thunks/fetchProducts";
import { addToCartThunk } from "../cart/thunks/addToCart";
import { removeCartItemThunk } from "../cart/thunks/removeCartItem";
import { fetchCartThunk } from "../cart/thunks/fetchCart";
import { Link, useNavigate } from "react-router-dom";
import CarouselComponent from "../../components/CarouselComponent";
import CategoriesSection from "../../components/CategoriesSection";
import TrendingProducts from "../../components/TrendingProducts";
import ProductGrid from "../../components/ProductGrid";

const Home = () => {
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

            <div className="container py-4">
                <div className={!searchQuery && !loading ? "" : "d-none"}>
                    <CarouselComponent />
                    <CategoriesSection />
                    <TrendingProducts />
                </div>
                {!searchQuery && !loading && (
                    <>
                        <ProductGrid
                            products={products}
                            limit={8}
                            onAdd={handleAddToCart}
                            onRemove={handleRemoveFromCart}
                            getQty={getCartQuantity}
                        />
                    </>)}
                {searchQuery && (
                    <div className="mt-4">
                        <h4 className="mb-3">Search Results for: <span className="text-primary">"{searchQuery}"</span></h4>
                        {products.length > 0 ? (
                            <ProductGrid
                                products={products}
                                onAdd={handleAddToCart}
                                onRemove={handleRemoveFromCart}
                                getQty={getCartQuantity}
                            />
                        ) : (
                            <div className="alert alert-light w-50 m-auto text-center p-4">
                                No products found for <b>{searchQuery}</b>. <a href="/" className="alert-link">Go Home</a>
                            </div>
                        )}
                    </div>
                )}

                {/* FLOATING CART BUTTON */}
                {cartItems.length > 0 && (
                    <button className="btn btn-primary fab glow-border fw-bold">
                        <Link className="nav-link text-white" to="/cart">Go To Cart</Link>
                    </button>
                )}
            </div>
            {products.length > 7 && !loading && (

                <div className="d-grid gap-2 col-4 mx-auto">
                    <Link to={"/all-products"}> <button className="btn btn-primary w-100" type="button">Show All</button></Link>
                </div>
            )}
        </>
    );
};
export default Home;