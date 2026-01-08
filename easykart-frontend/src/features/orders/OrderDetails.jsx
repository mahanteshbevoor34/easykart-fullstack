import { useEffect } from "react";
import { useDispatch, useSelector } from "react-redux";
import { fetchOrderByIdThunk } from "./thunks/fetchOrderById";
import { cancelOrderThunk } from "./thunks/cancelOrder";
import { useParams, useNavigate } from "react-router-dom";

const OrderDetails = () => {
    const { id } = useParams();
    const dispatch = useDispatch();
    const navigate = useNavigate();
    const { currentOrder, loading, error } = useSelector((state) => state.order);
    useEffect(() => {
        dispatch(fetchOrderByIdThunk(id));
    }, [dispatch, id]);
    const handleCancel = () => {
        dispatch(cancelOrderThunk(id));
        navigate("/orders");
    };

    if (loading)
        return <div className="text-center mt-5 fs-5 text-muted">
            <div className="text-center my-5">
                <div className="spinner-border text-primary" role="status">
                    <span className="visually-hidden">Loading...</span>
                </div>
            </div>

        </div>;
    if (error)
        return <div className="alert alert-danger text-center mt-5">{error}</div>;
    if (!currentOrder)
        return <div className="text-center mt-5 text-muted">Order not found.</div>;
    return (
        <div className="container mt-5 mb-5" style={{ maxWidth: 700 }}>
            {/* Order Header */}
            <div className="card shadow-sm border-0 rounded-4 p-4 mb-4">
                <div className="d-flex justify-content-between align-items-center mb-3">
                    <h4 className="fw-bold text-primary mb-0">
                        <i className="bi bi-receipt-cutoff me-2"></i> Order #{currentOrder.id}
                    </h4>
                    <span
                        className={`badge fs-6 ${currentOrder.status === "CANCELLED"
                            ? "bg-danger"
                            : currentOrder.status === "DELIVERED"
                                ? "bg-success"
                                : "bg-warning text-dark"
                            }`}
                    >
                        {currentOrder.status}
                    </span>
                </div>
                <p className="mb-1">
                    <i className="bi bi-geo-alt-fill text-primary me-2"></i>
                    <strong>Delivery Address:</strong> {currentOrder.address}
                </p>
                <p className="mb-0">
                    <i className="bi bi-123 text-primary me-2"></i>
                    <strong>PIN Code:</strong> {currentOrder.pincode}
                </p>
            </div>
            {/* Product Table */}
            <div className="card border-0 shadow-sm rounded-4 p-3 mb-4">
                <h5 className="fw-semibold mb-3">
                    <i className="bi bi-bag-check-fill text-success me-2"></i>Ordered Items
                </h5>
                <table className="table align-middle mb-0">
                    <thead className="table-light">
                        <tr>
                            <th>Product</th>
                            <th className="text-center">Qty</th>
                            <th className="text-end">Price</th>
                            <th className="text-end">Subtotal</th>
                        </tr>
                    </thead>
                    <tbody>
                        {currentOrder.products.map((p) => (
                            <tr key={p.id}>
                                <td>{p.name}</td>
                                <td className="text-center">{p.quantity}</td>
                                <td className="text-end">₹{p.price.toFixed(2)}</td>
                                <td className="text-end">₹{(p.price * p.quantity).toFixed(2)}</td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>
            {/* Total & Action */}
            <div className="card shadow-sm border-0 rounded-4 p-4">
                <div className="d-flex justify-content-between align-items-center">
                    <h5 className="fw-bold mb-0">
                        Total Amount:
                    </h5>
                    <span className="fs-5 fw-bold text-success">
                        ₹{currentOrder.totalAmount.toFixed(2)}
                    </span>
                </div>
                {currentOrder.status === "PLACED" && (
                    <button
                        className="btn btn-danger w-100 mt-4 fw-semibold rounded-pill shadow-sm py-2"
                        onClick={handleCancel}
                    >
                        <i className="bi bi-x-circle me-2"></i> Cancel Order
                    </button>
                )}
            </div>
        </div>
    );
};
export default OrderDetails;