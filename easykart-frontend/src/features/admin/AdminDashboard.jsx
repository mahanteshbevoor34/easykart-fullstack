import { useEffect } from "react";
import { useDispatch, useSelector } from "react-redux";
import { fetchUsersThunk } from "./thunks/fetchUsers";
import { approveSellerThunk } from "./thunks/approveSeller";
import { removeUserThunk } from "./thunks/removeUser";
import { fetchPendingSellersThunk } from "./thunks/fetchPendingSellers";
import { fetchPendingDeliveryBoysThunk } from "./thunks/fetchPendingDeliveryBoys";
import { approveDeliveryBoyThunk } from "./thunks/approveDeliveryBoy";
import { declineSellerThunk } from "./thunks/declineSeller";
import { declineDeliveryBoyThunk } from "./thunks/declineDeliveryBoy";

const AdminDashboard = () => {
    const dispatch = useDispatch();
    const {
        users,
        pendingSellers,
        pendingDeliveryBoys,
        loadingUsers,
        errorUsers,
        loadingSellers,
        loadingDeliveryBoys,
        errorSellers,
        errorDeliveryBoy
    } = useSelector(state => state.admin);

    useEffect(() => {
        dispatch(fetchUsersThunk());
        dispatch(fetchPendingSellersThunk());
        dispatch(fetchPendingDeliveryBoysThunk());
    }, [dispatch]);

    const handleApprove = async (userId) => {
        await dispatch(approveSellerThunk(userId));
        dispatch(fetchPendingSellersThunk());
        dispatch(fetchUsersThunk());
    };
    const handleRemoveSeller = async (userId) => {
        if (window.confirm("Are you sure to decline this user?")) {
            await dispatch(declineSellerThunk(userId));
            dispatch(fetchPendingSellersThunk());
            dispatch(fetchUsersThunk());
        }
    };
    const handleApproveDelivery = async (userId) => {
        await dispatch(approveDeliveryBoyThunk(userId));
        dispatch(fetchPendingDeliveryBoysThunk());
        dispatch(fetchUsersThunk());
    };
    const handleRemoveDeliveryBoy = async (userId) => {
        if (window.confirm("Are you sure to decline this user?")) {
            await dispatch(declineDeliveryBoyThunk(userId));
            dispatch(fetchPendingDeliveryBoysThunk());
            dispatch(fetchUsersThunk());
        }
    };
    const handleRemove = (userId) => {
        if (window.confirm("Are you sure to decline this user?")) {
            dispatch(removeUserThunk(userId));
            dispatch(fetchUsersThunk());
        }
    };


    console.log("Checking users ", pendingSellers.sellerRequested);

    return (
        <div className="container-fluid py-4 admin-dashboard" style={{ maxWidth: 1200 }}>
            {/* Header */}
            <div className="d-flex justify-content-between align-items-center mb-4">
                <h2 className="fw-bold text-primary">
                    <i className="bi bi-speedometer2 me-2"></i>Admin Dashboard
                </h2>
                <span className="text-muted">Control Panel</span>
            </div>
            {/* Seller Approvals Section */}
            <section className="mb-5">
                <div className="card border-0 shadow-sm">
                    <div className="card-header bg-primary text-white fw-semibold">
                        <i className="bi bi-shop me-2"></i> Pending Seller Approvals
                    </div>
                    <div className="card-body">
                        {loadingSellers && <p>Loading pending approvals...</p>}
                        {errorSellers && <p className="text-danger">{errorSellers}</p>}
                        {!loadingSellers && pendingSellers.length === 0 && (
                            <p className="text-muted">No pending sellers for approval.</p>
                        )}
                        {pendingSellers.length > 0 && (
                            <div className="table-responsive">
                                <table className="table table-hover align-middle">
                                    <thead className="table-light">
                                        <tr>
                                            <th>Seller Name</th>
                                            <th>Email</th>
                                            <th>Applied On</th>
                                            <th className="text-center">Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {pendingSellers.map((seller) => (
                                            <tr key={seller.id}>
                                                <td className="fw-semibold">{seller.username}</td>
                                                <td>{seller.email}</td>
                                                <td>{new Date(seller.appliedOn).toLocaleDateString()}</td>
                                                <td className="text-center">
                                                    <button
                                                        className="btn btn-success btn-sm me-2"
                                                        onClick={() => handleApprove(seller.id)}
                                                    >
                                                        <i className="bi bi-check-circle me-1"></i> Approve
                                                    </button>
                                                    <button
                                                        className="btn btn-danger btn-sm"
                                                        onClick={() => handleRemoveSeller(seller.id)}
                                                    >
                                                        <i className="bi bi-x-circle me-1"></i> Reject
                                                    </button>
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>)}
                    </div>
                </div>
            </section>
            {/* Delivery Boy Approvals */}
            <section className="mb-5">
                <div className="card border-0 shadow-sm">
                    <div className="card-header bg-warning text-dark fw-semibold">
                        <i className="bi bi-bicycle me-2"></i> Pending Delivery Boy Approvals
                    </div>
                    <div className="card-body">
                        {loadingDeliveryBoys && <p>Loading pending approvals...</p>}
                        {errorDeliveryBoy && <p className="text-danger">{errorDeliveryBoy}</p>}
                        {!loadingDeliveryBoys && pendingDeliveryBoys.length === 0 && (
                            <p className="text-muted">No pending delivery boys for approval.</p>
                        )}
                        {pendingDeliveryBoys.length > 0 && (
                            <div className="table-responsive">
                                <table className="table table-hover align-middle">
                                    <thead className="table-light">
                                        <tr>
                                            <th>Delivery Name</th>
                                            <th>Email</th>
                                            <th>Applied On</th>
                                            <th className="text-center">Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {pendingDeliveryBoys.map((delivery) => (
                                            <tr key={delivery.id}>
                                                <td className="fw-semibold">{delivery.username}</td>
                                                <td>{delivery.email}</td>
                                                <td>{new Date(delivery.appliedOn).toLocaleDateString()}</td>
                                                <td className="text-center">
                                                    <button
                                                        className="btn btn-success btn-sm me-2"
                                                        onClick={() => handleApproveDelivery(delivery.id)}
                                                    >
                                                        <i className="bi bi-check-circle me-1"></i> Approve
                                                    </button>
                                                    <button
                                                        className="btn btn-danger btn-sm"
                                                        onClick={() => handleRemoveDeliveryBoy(delivery.id)}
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
                    </div>
                </div>
            </section>
            {/* All Users */}
            <section className="mb-4">
                <div className="card border-0 shadow-sm">
                    <div className="card-header bg-light fw-semibold">
                        <i className="bi bi-people-fill me-2 text-primary"></i> All Users
                    </div>
                    <div className="card-body">
                        {loadingUsers && <p>Loading users...</p>}
                        {errorUsers && <p className="text-danger">{errorUsers}</p>}
                        {!loadingUsers && users.length === 0 && (
                            <p className="text-muted">No users found.</p>
                        )}
                        {users.length > 0 && (
                            <div className="table-responsive">
                                <table className="table table-striped table-hover align-middle">
                                    <thead className="table-light">
                                        <tr>
                                            <th>Username</th>
                                            <th>Email</th>
                                            <th>Role</th>
                                            <th>Seller Approved</th>
                                            <th>Delivery Boy</th>
                                            <th className="text-center">Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {users.map((user) => (
                                            <tr key={user.id}>
                                                <td className="fw-semibold">{user.username}</td>
                                                <td>{user.email}</td>
                                                <td>
                                                    {user.roles.map((r, i) => (
                                                        <span key={i} className="badge bg-secondary me-1">
                                                            {r.name}
                                                        </span>
                                                    ))}
                                                </td>
                                                <td>
                                                    {user.sellerApproved ? (
                                                        <span className="badge bg-success">YES</span>
                                                    ) : (
                                                        <span className="badge bg-danger">NO</span>
                                                    )}
                                                </td>
                                                <td>
                                                    {user.deliveryBoy ? (
                                                        <span className="badge bg-info text-dark">YES</span>
                                                    ) : (
                                                        <span className="badge bg-danger">NO</span>
                                                    )}
                                                </td>
                                                <td className="text-center">
                                                    <button
                                                        className="btn btn-outline-danger btn-sm"
                                                        onClick={() => handleRemove(user.id)}
                                                    >
                                                        <i className="bi bi-trash"></i>
                                                    </button>
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        )}
                    </div>
                </div>
            </section>
        </div>
    );
};
export default AdminDashboard;