import { useEffect, useState, useRef } from "react";
import { useDispatch, useSelector } from "react-redux";
import { useNavigate } from "react-router-dom";
import { fetchCartThunk } from "./thunks/fetchCart";
import { removeCartItemThunk } from "./thunks/removeCartItem";
import { updateCartItemQuantityThunk } from "./thunks/updateCartItemQuantity";
import { placeOrderThunk } from "../orders/thunks/placeOrder";
import CartItem from "./CartItem";
import PaymentComponent from "../payment/PaymentComponent";
const Cart = () => {
    const dispatch = useDispatch();
    const navigate = useNavigate();
    const { cartItems, loading, error } = useSelector((state) => state.cart);
    const [address, setAddress] = useState("");
    const [pincode, setPincode] = useState("");
    const [orderData, setOrderData] = useState(null);
    const [orderError, setOrderError] = useState("");
    const [paymentPending, setPaymentPending] = useState(false);
    const [showCheckout, setShowCheckout] = useState(false);
    const [showThankYou, setShowThankYou] = useState(false);
    const lastOrderId = useRef(null);
    useEffect(() => {
        dispatch(fetchCartThunk());
    }, [dispatch]);
    const handleRemove = (id) => {
        dispatch(removeCartItemThunk(id));
    };
    const handleUpdateQuantity = (itemId, quantity) => {
        if(quantity < 1) return;
        dispatch(updateCartItemQuantityThunk({ id: itemId, quantity }));
    };
    const handlePlaceOrder = () => {
        setOrderError("");
        if (!address || !pincode || cartItems.length === 0) {
            setOrderError("Please fill address and pincode.");
            return;
        }
        setPaymentPending(true);
        const products = cartItems.map((item) => ({
            productId: item.productId,
            quantity: item.quantity,
        }));
        const requestPayload = { products, address, pincode };
        dispatch(placeOrderThunk(requestPayload))
            .unwrap()
            .then((createdOrder) => {
                setOrderData(createdOrder);
                lastOrderId.current = createdOrder.id;
            })
            .catch(() => {
                setOrderError("Order placement failed!");
                setPaymentPending(false);
            });
    };
    const handlePaymentSuccess = () => {
        setShowCheckout(false);
        setShowThankYou(true);
        dispatch(fetchCartThunk()); // refresh/clear cart
        setOrderData(null);
        setAddress("");
        setPincode("");
        setPaymentPending(false);
        setTimeout(() => {
            if (lastOrderId.current) {
                navigate(`/orders/${lastOrderId.current}`);
                lastOrderId.current = null;
            }
            setShowThankYou(false);
        }, 4000);
    };
    const handlePaymentError = (msg) => {
        setOrderError(msg);
        setPaymentPending(false);
    };
    const totalPrice = cartItems.reduce(
        (sum, item) => sum + item.price * item.quantity,
        0
    );
    const gst = totalPrice * 0.18;
    const delivery = totalPrice > 500 ? 0 : 49;
    const grandTotal = totalPrice + gst + delivery;
    const isCartEmpty = !cartItems || cartItems.length === 0;
    return (
        <div className="container py-5" style={{ maxWidth: "900px" }}>
            <div className="card shadow-sm border-0 rounded-4">
                <div className="card-body p-4">
                    <h2 className="mb-4 text-center fw-bold text-primary">
                        <i className="bi bi-cart-check me-2"></i>My Cart
                    </h2>
                    {loading && (
                        <div className="text-center py-4 text-muted">
                            <div className="spinner-border text-primary me-2" role="status"></div>
                        </div>
                    )}
                    {error && <div className="alert alert-danger">{error}</div>}
                    {orderError && <div className="alert alert-danger">{orderError}</div>}
                    {!loading && isCartEmpty && (
                        <div className="text-center text-muted py-5">
                            <i className="bi bi-bag-x fs-1 d-block mb-2 text-secondary"></i>
                            Your cart is empty.
                        </div>
                    )}
                    {!loading && !isCartEmpty && (
                        <>
                            <div className="table-responsive mb-4">
                                <table className="table align-middle table-hover">
                                    <thead className="table-light">
                                        <tr className="text-center">
                                            <th>Product</th>
                                            <th>Qty</th>
                                            <th>Price</th>
                                            <th>Total</th>
                                            <th>Action</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {cartItems.map((item) => (
                                            <CartItem
                                                key={item.id}
                                                item={item}
                                                onRemove={() => handleRemove(item.id)}
                                                onUpdateQuantity={handleUpdateQuantity}
                                            />
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                            {/* ✅ Proceed to Checkout */}
                            <div className="text-end">
                                <button
                                    className="btn btn-primary px-4 py-2 fw-semibold rounded-pill shadow-sm shake-btn"
                                    onClick={() => setShowCheckout(true)}
                                >
                                    Proceed to Checkout <i className="bi bi-arrow-right-circle ms-1"></i>
                                </button>
                            </div>
                        </>
                    )}
                </div>
            </div>
            {showCheckout && (
                <div
                    className="modal fade show"
                    style={{ display: "block", backgroundColor: "rgba(0,0,0,0.55)" }}
                >
                    <div className="modal-dialog modal-lg modal-dialog-centered">
                        <div
                            className="modal-content"
                            style={{
                                border: "none",
                                borderRadius: "18px",
                                overflow: "hidden",
                                boxShadow:
                                    "0 10px 35px rgba(0,0,0,0.2)"
                            }}
                        >
                            {/* HEADER */}
                            <div
                                className="modal-header"
                                style={{
                                    background: "linear-gradient(135deg, #2874F0, #0039CB)",
                                    color: "white"
                                }}
                            >
                                <h5 className="modal-title fw-bold">
                                    <i className="bi bi-bag-check-fill me-2"></i>
                                    Secure Checkout
                                </h5>
                                <button
                                    type="button"
                                    className="btn-close btn-close-white"
                                    onClick={() => setShowCheckout(false)}
                                ></button>
                            </div>
                            {/* BODY */}
                            <div
                                className="modal-body"
                                style={{
                                    background: "#f7f9fc",
                                    padding: "25px 30px"
                                }}
                            >
                                {/* ORDER SUMMARY */}
                                <h6 className="text-secondary fw-bold mb-3">
                                    <i className="bi bi-receipt me-2"></i>Order Summary
                                </h6>
                                <ul className="list-group mb-4 shadow-sm" style={{ borderRadius: "12px" }}>
                                    {cartItems.map((item) => (
                                        <li
                                            key={item.id}
                                            className="list-group-item d-flex justify-content-between align-items-center"
                                            style={{
                                                background: "white",
                                                border: "none",
                                                padding: "14px 18px",
                                                fontSize: "0.95rem"
                                            }}
                                        >
                                            <span className="fw-semibold">
                                                {item.productName}
                                                <span className="text-muted"> × {item.quantity}</span>
                                            </span>
                                            <span className="fw-bold text-dark">
                                                ₹{(item.price * item.quantity).toFixed(2)}
                                            </span>
                                        </li>
                                    ))}
                                </ul>
                                {/* PRICE DETAILS */}
                                <div
                                    className="p-3 shadow-sm"
                                    style={{
                                        borderRadius: "12px",
                                        background: "white"
                                    }}
                                >
                                    <div className="d-flex justify-content-between mb-2">
                                        <span className="text-muted">Subtotal</span>
                                        <span className="fw-semibold">₹{totalPrice.toFixed(2)}</span>
                                    </div>
                                    <div className="d-flex justify-content-between mb-2">
                                        <span className="text-muted">GST (18%)</span>
                                        <span className="fw-semibold">₹{gst.toFixed(2)}</span>
                                    </div>
                                    <div className="d-flex justify-content-between mb-2">
                                        <span className="text-muted">Delivery Charges</span>
                                        <span className="fw-semibold">
                                            {delivery === 0 ? "Free" : `₹${delivery}`}
                                        </span>
                                    </div>
                                    <hr />
                                    <div className="d-flex justify-content-between mt-2">
                                        <span className="fw-bold">Total Payable</span>
                                        <span className="fw-bold text-success fs-5">
                                            ₹{grandTotal.toFixed(2)}
                                        </span>
                                    </div>
                                </div>
                                <hr className="my-4" />
                                {/* DELIVERY DETAILS */}
                                <h6 className="text-secondary fw-bold mb-3">
                                    <i className="bi bi-geo-alt-fill me-2"></i>Delivery Details
                                </h6>
                                <input
                                    className="form-control mb-3 shadow-sm"
                                    type="text"
                                    value={address}
                                    placeholder="Enter delivery address"
                                    onChange={(e) => setAddress(e.target.value)}
                                    style={{ borderRadius: "10px" }}
                                />
                                <input
                                    className="form-control shadow-sm"
                                    type="text"
                                    value={pincode}
                                    placeholder="Enter PIN code"
                                    maxLength={6}
                                    onChange={(e) =>
                                        setPincode(e.target.value.replace(/[^0-9]/g, ""))
                                    }
                                    style={{ borderRadius: "10px" }}
                                />
                            </div>
                            {/* FOOTER */}
                            <div
                                className="modal-footer"
                                style={{
                                    background: "#f1f4fa",
                                    padding: "15px 25px",
                                    borderTop: "1px solid #e3e8ef"
                                }}
                            >
                                <button
                                    className="btn btn-light px-4 py-2"
                                    onClick={() => setShowCheckout(false)}
                                    style={{
                                        borderRadius: "10px",
                                        border: "1px solid #d0d7e2"
                                    }}
                                >
                                    Cancel
                                </button>
                                {/* KEEP THIS CHECKOUT BUTTON */}
                                <button
                                    className="btn btn-primary px-4 py-2 fw-semibold"
                                    style={{ borderRadius: "10px" }}
                                    onClick={handlePlaceOrder}
                                    disabled={!address || !pincode}
                                >
                                    Proceed to Pay
                                </button>
                            </div>
                            {/* PAYMENT COMPONENT BUTTON (PAY ₹xxx) */}
                            {orderData && (
                                <div className="p-3">
                                    <PaymentComponent
                                        amount={Math.round(grandTotal)}
                                        orderId={orderData.id}
                                        onSuccess={handlePaymentSuccess}
                                        onError={handlePaymentError}
                                    />
                                </div>
                            )}
                        </div>
                    </div>
                </div>
            )}
            {/* ✅ Thank You Modal */}
            {showThankYou && (
                <div
                    className="modal fade show"
                    style={{ display: "block", backgroundColor: "rgba(0,0,0,0.6)" }}
                >
                    <div className="modal-dialog modal-dialog-centered">
                        <div className="modal-content text-center p-4 border-0 shadow-lg rounded-4">
                            <div className="text-success mb-3">
                                <i
                                    className="bi bi-check-circle-fill"
                                    style={{ fontSize: "4rem" }}
                                ></i>
                            </div>
                            <h4 className="fw-bold text-success mb-2">Thank You!</h4>
                            <p className="text-muted mb-3">
                                Your payment was successful. Redirecting to your order details...
                            </p>
                            <div className="spinner-border text-success" role="status"></div>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};
export default Cart;