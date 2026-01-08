import { useEffect } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { useSelector, useDispatch } from "react-redux";
import { fetchProductsThunk } from "../products/thunks/fetchProducts";
import { useCartActions } from "../../hooks/userCartActions";
import ProductGrid from "../../components/ProductGrid";

export default function CategoryPage() {

    const { categoryName } = useParams();
    const dispatch = useDispatch();

    const { products, loading, error } = useSelector((s) => s.product);
    const { cartItems } = useSelector((s) => s.cart);
    const { token } = useSelector((s) => s.auth);
    const { add, remove, getQty, refresh } = useCartActions();  

    useEffect(() => {
        dispatch(fetchProductsThunk());
    }, [dispatch]);

    // // Fetch cart when logged in
    // useEffect(() => {
    //     if (token) refresh();
    // }, [token, refresh]);


    const filtered = products.filter(
        (p) => p.category?.toLowerCase() === categoryName.toLowerCase()
    );


    return (
        <div className="container py-4">
            <h4 className="fw-bold text-dark mb-3">
                {categoryName?.toUpperCase()}
            </h4>
            {loading && (
                <div className="text-center py-4 text-muted">
                    <div className="spinner-border text-primary me-2" role="status"></div>
                </div>
            )}
            {!loading && !error && (
                <>
                    {filtered.length > 0 ? (
                        <ProductGrid
                            products={filtered}
                            onAdd={add}
                            onRemove={remove}
                            getQty={getQty}
                        />
                    ) : (
                        <p className="text-muted">No products in this category.</p>
                    )}
                </>
            )}
            {/* FLOATING CART BUTTON */}
            {cartItems.length > 0 && (
                <button className="btn btn-primary fab glow-border fw-bold">
                    <Link className="nav-link text-white" to="/cart">Go To Cart</Link>
                </button>
            )}
        </div>
    );
}