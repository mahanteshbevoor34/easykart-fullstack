import { useEffect } from "react";
import { useDispatch, useSelector } from "react-redux";
import { fetchNearbyOrdersThunk } from "./thunks/fetchNearbyOrders";
import { fetchMyDeliveriesThunk } from "./thunks/fetchMyDeliveries";
import { acceptOrderThunk } from "./thunks/acceptOrder";
import { cancelDeliveryThunk } from "./thunks/cancelDelivery";
import { updateDeliveryStatusThunk } from "./thunks/updateDeliveryStatus";
import { rejectOrderThunk } from "./thunks/rejectOrderThunk";

const STATUS_OPTIONS = ["ASSIGNED", "PICKED", "DELIVERED", "CANCELLED"];
const DeliveryDashboard = () => {
    const dispatch = useDispatch();
    const {
        nearbyOrders,
        myDeliveries,
        loadingNearby,
        loadingDeliveries,
        errorNearby,
        errorDeliveries,
    } = useSelector((state) => state.delivery);
    useEffect(() => {
        dispatch(fetchNearbyOrdersThunk());
        dispatch(fetchMyDeliveriesThunk());
    }, [dispatch]);
    const handleAccept = (orderId) => dispatch(acceptOrderThunk(orderId));
    const handleReject = (orderId) => dispatch(rejectOrderThunk(orderId));
    const handleStatusUpdate = (orderId, newStatus) =>
        dispatch(updateDeliveryStatusThunk({ orderId, status: newStatus }));
    return (
        <div className="container py-4" style={{ maxWidth: 1100 }}>
            <div className="d-flex align-items-center justify-content-between mb-4">
                <h2 className="fw-bold text-primary">
                    <i className="bi bi-truck me-2"></i> Delivery Dashboard
                </h2>
                <span className="badge bg-light text-dark px-3 py-2">
                    Logged in as: <strong>Delivery Partner</strong>
                </span>
            </div>
            {/* Nearby Orders */}
            <section className="mb-5 shadow-sm p-4 rounded bg-white">
                <div className="d-flex align-items-center mb-3">
                    <i className="bi bi-geo-alt-fill text-danger fs-5 me-2"></i>
                    <h4 className="mb-0">Nearby Orders</h4>
                </div>
                {loadingNearby && <p>Loading nearby orders...</p>}
                {errorNearby && <p className="text-danger">{errorNearby}</p>}
                {!loadingNearby &&
                    (!nearbyOrders || nearbyOrders.length === 0) && (
                        <p className="text-muted">No nearby orders available.</p>
                    )}
                {nearbyOrders && nearbyOrders.length > 0 && (
                    <div className="table-responsive">
                        <table className="table table-hover align-middle">
                            <thead className="table-light">
                                <tr>
                                    <th>Order ID</th>
                                    <th>Products</th>
                                    <th>Address</th>
                                    <th>Pincode</th>
                                    <th>Status</th>
                                    <th className="text-center">Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {nearbyOrders.map((order) => (
                                    <tr key={order.id}>
                                        <td>
                                            <span className="text-primary fw-semibold">
                                                #{order.id}
                                            </span>
                                        </td>
                                        <td>{order.products.map((p) => p.name).join(", ")}</td>
                                        <td>{order.address}</td>
                                        <td>{order.pincode}</td>
                                        <td>
                                            <span
                                                className={`badge ${order.status === "PLACED"
                                                        ? "bg-warning text-dark"
                                                        : "bg-secondary"
                                                    }`}
                                            >
                                                {order.status}
                                            </span>
                                        </td>
                                        <td className="text-center">
                                            <button
                                                className="btn btn-success btn-sm me-2"
                                                onClick={() => handleAccept(order.id)}
                                                disabled={order.status !== "PLACED"}
                                            >
                                                <i className="bi bi-check2-circle me-1"></i> Accept
                                            </button>
                                            <button
                                                className="btn btn-outline-danger btn-sm"
                                                onClick={() => handleReject(order.id)}
                                                disabled={order.status !== "PLACED"}
                                            >
                                                <i className="bi bi-x-circle me-1"></i> Reject
                                            </button>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </section>
            {/* My Deliveries */}
            <section className="shadow-sm p-4 rounded bg-white">
                <div className="d-flex align-items-center mb-3">
                    <i className="bi bi-box-seam text-success fs-5 me-2"></i>
                    <h4 className="mb-0">My Deliveries</h4>
                </div>
                {loadingDeliveries && <p>Loading your deliveries...</p>}
                {errorDeliveries && <p className="text-danger">{errorDeliveries}</p>}
                {!loadingDeliveries &&
                    (!myDeliveries || myDeliveries.length === 0) && (
                        <p className="text-muted">You have no active deliveries.</p>
                    )}
                {myDeliveries && myDeliveries.length > 0 && (
                    <div className="table-responsive">
                        <table className="table table-hover align-middle">
                            <thead className="table-light">
                                <tr>
                                    <th>Order ID</th>
                                    <th>Delivery Address</th>
                                    <th>Status</th>
                                    <th className="text-center">Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {myDeliveries.map((delivery) => (
                                    <tr key={delivery.id}>
                                        <td><span className="text-primary fw-semibold">#{delivery.id}</span></td>
                                        <td>{delivery.address}</td>
                                        <td><span className={`badge ${delivery.status === "DELIVERED"? "bg-success"
                                                        : delivery.status === "PICKED"
                                                            ? "bg-info text-dark"
                                                            : delivery.status === "CANCELLED"
                                                                ? "bg-danger"
                                                                : "bg-warning text-dark"
                                                    }`}
                                            >
                                                {delivery.status}
                                            </span>
                                        </td>
                                        <td className="text-center">
                                            {STATUS_OPTIONS.filter(
                                                (opt) =>
                                                    opt !== delivery.status && opt !== "ASSIGNED"
                                            ).map((opt) => (
                                                <button key={opt} className="btn btn-outline-primary btn-sm me-1" onClick={() => handleStatusUpdate(delivery.id, opt)}
                                                    disabled={
                                                        delivery.status === "DELIVERED" ||
                                                        delivery.status === "CANCELLED"
                                                    }><i className="bi bi-arrow-repeat me-1"></i>Mark {opt.charAt(0) + opt.slice(1).toLowerCase()}</button>
                                            ))}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </section>
        </div>
    );
};
export default DeliveryDashboard;