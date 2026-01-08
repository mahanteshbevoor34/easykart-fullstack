import React, { useEffect } from "react";
import { useSelector, useDispatch } from "react-redux";
import { fetchProductByIdThunk } from "../products/thunks/fetchProductsById";
import { useParams, useNavigate } from "react-router-dom";
import { useCartActions } from "../../hooks/userCartActions";

const ProductDetails = () => {

    const dispatch = useDispatch();
    const navigate = useNavigate();
    const { id } = useParams();
    const { currentProduct, loading, error} = useSelector(state => state.product);
    const { add, remove, getQty, refresh } = useCartActions();


    useEffect(() => {
        refresh();
        if (id) dispatch(fetchProductByIdThunk(id));
    }, [dispatch, id]);


    if (loading) { return (<div className="d-flex justify-content-center my-5"><div className="spinner-border text-primary"></div></div>); }
    if (error) return <div className="alert alert-danger mt-5">{error}</div>;
    if (!currentProduct) return <div className="text-center mt-5">Product not found.</div>;


    const qty = getQty(currentProduct.id);


    return (<>
        <div className="container py-5" style={{ maxWidth: "900px" }}>
            <div className="card shadow-lg border-0 rounded-4 overflow-hidden">
                <div className="row g-0">
                    {/* IMAGE SECTION */}
                    <div className="col-md-6 bg-light d-flex align-items-center justify-content-center p-4">
                        <img
                            src={`http://localhost:8080/api/uploads/product-images/${currentProduct.imageUrl}`}
                            className="img-fluid rounded shadow-sm"
                            alt={currentProduct.name}
                            style={{ maxHeight: "420px", objectFit: "contain" }}
                        />
                    </div>
                    {/* DETAILS SECTION */}
                    <div className="col-md-6 p-4 d-flex flex-column">
                        <h3 className="fw-bold mb-2">{currentProduct.name}</h3>
                        <p className="text-muted">{currentProduct.description}</p>
                        <h4 className="text-success fw-bold my-3">₹{currentProduct.price}</h4>
                        <p className="mb-1"><strong>Brand:</strong> {currentProduct.brand}</p>
                        <p className="mb-1"><strong>Category:</strong> {currentProduct.category}</p>
                        <p className="mb-3">
                            <strong>Stock:</strong>{" "}
                            {currentProduct.quantity > 0
                                ? <span className="text-success">In Stock ({currentProduct.quantity})</span>
                                : <span className="text-danger">Out of Stock</span>}
                        </p>
                        {/* CART CONTROLS */}
                        <div className="mt-auto">
                            {/* Quantity Controls */}
                            <div className="d-flex align-items-center mb-3 gap-2">
                                <button
                                    className="btn btn-outline-danger rounded-circle"
                                    style={{ width: "40px", height: "40px" }}
                                    onClick={() => remove(currentProduct.id)}
                                    disabled={qty === 0}>
                                    <i className="bi bi-dash-lg"></i>
                                </button>
                                <span className="px-3 fw-bold fs-5">{qty}</span>
                                <button
                                    className="btn btn-outline-success rounded-circle"
                                    style={{ width: "40px", height: "40px" }}
                                    onClick={() => add(currentProduct.id)}
                                    disabled={qty >= currentProduct.quantity}>
                                    <i className="bi bi-plus-lg"></i>
                                </button>
                            </div>
                            {/* Go to Cart Button */}
                            {qty > 0 && (
                                <button className="btn btn-primary w-100 py-2 fw-semibold" onClick={() => navigate("/cart")}>
                                    🛒 Go to Cart
                                </button>
                            )}
                            {/* Add to Cart if qty = 0 */}
                            {qty === 0 && currentProduct.quantity > 0 && (
                                <button className="btn btn-success w-100 py-2 fw-semibold" onClick={() => add(currentProduct.id)}>
                                    🛒 Add to Cart
                                </button>
                            )}
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </>
    );
};
export default ProductDetails;