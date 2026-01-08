import React, { useEffect } from "react";
import { useSelector, useDispatch } from "react-redux";
import { fetchOrdersThunk } from "./thunks/fetchOrders";
import { cancelOrderThunk } from "./thunks/cancelOrder";

import { useNavigate } from "react-router-dom";


const OrdersList = () => {
    const dispatch = useDispatch();
    const navigate = useNavigate();

    const { orders, loading, error } = useSelector(state => state.order);

    useEffect(() => {
        dispatch(fetchOrdersThunk());
    }, [dispatch]);

    const handleCancel = (orderId) => {
        dispatch(cancelOrderThunk(orderId));
    };

    console.log("orders checking ", orders);
    return (
        <div className="container py-4" style={{ maxWidth: 900 }}>
            <div className="d-flex justify-content-between align-items-center mb-4">
                <h2 className="fw-bold mb-0">
                    <i className="bi bi-bag-check me-2 text-primary"></i> My Orders
                </h2>
            </div>
            {/* Loading / Error States */}
            {loading && (
                <div className="text-center my-5">
                    <div className="spinner-border text-primary" role="status">
                        <span className="visually-hidden">Loading...</span>
                    </div>
                </div>
            )}
            {error && <div className="alert alert-danger">{error}</div>}
            {!loading && orders.length === 0 && (
                <div className="text-muted text-center py-5">
                    <i className="bi bi-clipboard-x fs-1 d-block mb-2"></i>
                    You haven’t placed any orders yet.
                </div>
            )}
            {/* Orders Table */}
            {orders.length > 0 && !loading && (
                <div className="table-responsive shadow-sm rounded-4 overflow-scroll">
                    <table className="table table-hover align-middle mb-0">
                        <thead className="table-light">
                            <tr className="text-center text-secondary small text-uppercase">
                                <th>Order ID</th>
                                <th>Products</th>
                                <th>Qty</th>
                                <th>Ordered At</th>
                                <th>Status</th>
                                <th>Total</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            {orders.map((order) => (
                                <tr key={order.id} className="text-center">
                                    <td className="fw-semibold">#{order.id}</td>
                                    {/* Products */}
                                    <td className="text-start">
                                        {order.products.map((p, i) => (
                                            <span key={p.id}>
                                                {p.name}
                                                {i < order.products.length - 1 && ", "}
                                            </span>
                                        ))}
                                    </td>
                                    {/* Quantity */}
                                    <td>
                                        <span className="badge bg-secondary-subtle text-dark">
                                            {order.quantity || order.products.length}
                                        </span>
                                    </td>
                                    {/* Date */}
                                    <td>
                                        <span className="text-muted small">
                                            {new Date(order.placedAt).toLocaleString()}
                                        </span>
                                    </td>
                                    {/* Status */}
                                    <td>
                                        <span
                                            className={`badge rounded-pill px-3 py-2 ${order.status === "PLACED"
                                                ? "bg-warning text-dark"
                                                : order.status === "DELIVERED"
                                                    ? "bg-success"
                                                    : order.status === "CANCELLED"
                                                        ? "bg-danger"
                                                        : "bg-secondary"
                                                }`}
                                        >
                                            {order.status}
                                        </span>
                                    </td>
                                    {/* Total */}
                                    <td className="fw-semibold text-success">
                                        ₹{order.totalAmount.toFixed(2)}
                                    </td>
                                    {/* Actions */}
                                    <td>
                                        <div className="d-flex justify-content-center gap-2">
                                            <button
                                                className="btn btn-sm rounded-2 text-white shadow-sm border-0 bg-secondary"
                                                style={{ backdropFilter: "blur(8px)", background: "rgba(255,255,255,0.25)" }}
                                                onClick={() => navigate(`/orders/${order.id}`)}
                                                title="View Order"
                                            >
                                                View
                                            </button>
                                            {order.status === "PLACED" && (
                                                <button
                                                    className="btn btn-sm rounded-2 text-white shadow-sm border-0 bg-danger"
                                                    style={{ backdropFilter: "blur(8px)", background: "rgba(255,0,0,0.15)" }}
                                                    onClick={() => handleCancel(order.id)}
                                                    title="Cancel Order"
                                                >
                                                    Cancel
                                                </button>
                                            )}
                                        </div>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    );
};
export default OrdersList;