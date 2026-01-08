import { useState } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import { useDispatch, useSelector } from "react-redux";
import "bootstrap/dist/js/bootstrap.bundle.min.js";
import { fetchProductsThunk } from "../features/products/thunks/fetchProducts";
import { sendBecomeSellerRequest } from "../features/seller/thunks/sendBecomeSellerRequest";
import { sendBecomeDeliveryBoyRequest } from "../features/delivery/thunks/sendBecomesDeliveryBoyRequest";

const Navbar = () => {
    const location = useLocation();
    const navigate = useNavigate();
    const dispatch = useDispatch();
    const token = localStorage.getItem("jwt_token");
    const username = localStorage.getItem("user_name");
    const roles = localStorage.getItem("user_role") || "";
    const isLoggedIn = !!token;
    const [search, setSearch] = useState("");


    const handleLogout = () => {
        localStorage.removeItem("jwt_token");
        navigate("/login");
    };

    const handleBecomeSeller = () => {
        dispatch(sendBecomeSellerRequest(username));
        alert("Request sent to admin for seller approval!");
    };

    const handleBecomeDeliveryBoy = () => {
        dispatch(sendBecomeDeliveryBoyRequest(username));
        alert("Request sent for delivery boy approval!");
    };

    const handleSearch = () => {
        if (!search.trim()) return;
        dispatch(fetchProductsThunk(search));
    };

    return (
        <nav
            className="navbar navbar-expand-lg navbar-dark"
            style={{
                background: "linear-gradient(90deg, #030303ff, #1c122fff, #1b1c3aff)",
                padding: "0.8rem 0",
                backdropFilter: "blur(10px)",
                borderBottom: "1px solid rgba(255,255,255,0.15)",
            }}
        >
            <div className="container-fluid px-4">
                {/* BRAND */}
                <Link
                    to="/"
                    className="navbar-brand fw-bold d-flex align-items-center"
                    style={{ fontSize: "1.6rem", letterSpacing: "0.5px" }}
                >
                    <i
                        className="bi bi-bag-heart-fill me-2"
                        style={{ fontSize: "1.8rem", color: "#ffdd57" }}
                    ></i>
                    EasyKart
                </Link>
                {/* Mobile Toggle */}
                <button
                    className="navbar-toggler border-0 shadow-sm"
                    style={{ borderRadius: "10px" }}
                    type="button"
                    data-bs-toggle="collapse"
                    data-bs-target="#navMenu"
                >
                    <span className="navbar-toggler-icon"></span>
                </button>
                {/* NAV CONTENT */}
                <div className="collapse navbar-collapse" id="navMenu">
                    {/* LEFT LINKS */}
                    <ul className="navbar-nav me-auto mb-2 mb-lg-0 d-flex align-items-center gap-3">
                        <li className="nav-item">
                            <a className="nav-link fw-semibold" href="/">
                                <i className="bi bi-house me-1"></i> Home
                            </a>
                        </li>
                        {isLoggedIn && (
                            <>
                                <li className="nav-item">
                                    <Link className="nav-link fw-semibold" to="/cart">
                                        <i className="bi bi-cart3 me-1"></i>Cart
                                    </Link>
                                </li>
                                <li className="nav-item">
                                    <Link className="nav-link fw-semibold" to="/orders">
                                        <i className="bi bi-bag me-1"></i>Orders
                                    </Link>
                                </li>
                            </>
                        )}
                    </ul>
                    {/* SEARCH BAR (Only on Home Page) */}
                    {location.pathname === "/" && (
                        <div className="search-wrapper mx-auto d-none d-md-block">
                            <div className="search-box d-flex align-items-center">
                                <input
                                    type="text"
                                    value={search}
                                    onChange={(e) => setSearch(e.target.value)}
                                    onKeyDown={(e) => e.key === "Enter" && search && handleSearch()}
                                    className="search-input"
                                    placeholder="Search for products, brands and more..."
                                />
                                <button
                                    className="search-btn"
                                    onClick={handleSearch}
                                    disabled={!search}
                                >
                                    <i className="bi bi-search"></i>
                                </button>
                            </div>
                        </div>
                    )}
                    {/* ACCOUNT DROPDOWN */}
                    <div className="ms-auto">
                        {isLoggedIn ? (
                            <div className="dropdown">
                                <button
                                    className="btn text-white fw-semibold dropdown-toggle d-flex align-items-center"
                                    data-bs-toggle="dropdown"
                                    style={{
                                        background: "rgba(255,255,255,0.15)",
                                        padding: "0.45rem 1rem",
                                        borderRadius: "2rem",
                                        backdropFilter: "blur(8px)",
                                        border: "1px solid rgba(255,255,255,0.25)",
                                    }}
                                >
                                    <i className="bi bi-person-circle fs-5 me-2 text-warning"></i>
                                    {username}
                                </button>
                                <ul className="dropdown-menu dropdown-menu-end shadow rounded-4" style={{ zIndex: "1000" }}>
                                    {/* Profile */}
                                    <li>
                                        <Link className="dropdown-item py-2" to="/profile">
                                            <i className="bi bi-person me-2 text-primary"></i>
                                            Profile
                                        </Link>
                                    </li>
                                    {/* Seller Dashboard */}
                                    {roles.includes("ROLE_SELLER") && (
                                        <li>
                                            <Link className="dropdown-item py-2" to="/seller-dashboard">
                                                <i className="bi bi-shop me-2 text-success"></i>
                                                Seller Dashboard
                                            </Link>
                                        </li>
                                    )}
                                    {/* Admin Dashboard */}
                                    {roles.includes("ROLE_ADMIN") && (
                                        <>
                                            <li>
                                                <Link className="dropdown-item py-2" to="/admin-dashboard">
                                                    <i className="bi bi-speedometer2 me-2 text-info"></i>
                                                    Admin Panel
                                                </Link>
                                            </li>
                                            <li>
                                                <Link className="dropdown-item py-2" to="/add-product">
                                                    <i className="bi bi-plus-square me-2 text-warning"></i>
                                                    Add Product
                                                </Link>
                                            </li>
                                        </>
                                    )}
                                    {/* Delivery Dashboard */}
                                    {roles.includes("ROLE_DELIVERY") && (
                                        <li>
                                            <Link className="dropdown-item py-2" to="/delivery-dashboard">
                                                <i className="bi bi-truck text-secondary me-2"></i>
                                                Delivery Dashboard
                                            </Link>
                                        </li>
                                    )}
                                    {/* Become Seller */}
                                    {!roles.includes("ROLE_SELLER") && roles.includes("ROLE_USER") && (
                                        <li>
                                            <button className="dropdown-item py-2" onClick={handleBecomeSeller}>
                                                <i className="bi bi-cash-coin me-2 text-success"></i>
                                                Become Seller
                                            </button>
                                        </li>
                                    )}
                                    {/* Become Delivery Boy */}
                                    {!roles.includes("ROLE_DELIVERY") && roles.includes("ROLE_USER") && (
                                        <li>
                                            <button className="dropdown-item py-2" onClick={handleBecomeDeliveryBoy}>
                                                <i className="bi bi-bicycle me-2 text-secondary"></i>
                                                Become Delivery Boy
                                            </button>
                                        </li>
                                    )}
                                    <li><hr className="dropdown-divider" /></li>
                                    <li>
                                        <button
                                            className="dropdown-item text-danger py-2"
                                            onClick={handleLogout}
                                        >
                                            <i className="bi bi-box-arrow-right me-2"></i>
                                            Logout
                                        </button>
                                    </li>
                                </ul>
                            </div>
                        ) : (
                            <div className="d-flex gap-2">
                                <Link
                                    to="/login"
                                    className="btn btn-light fw-semibold rounded-pill px-4"
                                >
                                    Login
                                </Link>
                                <Link
                                    to="/register"
                                    className="btn btn-warning fw-semibold rounded-pill px-4"
                                    style={{ color: "#3a1c00" }}
                                >
                                    Register
                                </Link>
                            </div>
                        )}
                    </div>
                </div>
            </div>
        </nav>
    );
};
export default Navbar;