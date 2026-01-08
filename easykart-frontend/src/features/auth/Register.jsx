import React from 'react';
import { Formik, Form, Field } from 'formik';
import { useDispatch, useSelector } from 'react-redux';
import { registerUserThunk } from './thunks/registerUser';
import { useNavigate, Link } from 'react-router-dom';
const Register = () => {
    const dispatch = useDispatch();
    const navigate = useNavigate();
    const { loading, error } = useSelector(state => state.auth);
    return (
        // <div className="container mt-5" style={{ maxWidth: 500 }}>
        //     <h2 className="mb-3">Register</h2>
        //     <Formik
        //         initialValues={{
        //             username: '',
        //             password: '',
        //             email: '',
        //             address: '',
        //             pincode: '',
        //             roles: ['ROLE_USER']
        //         }}
        //         onSubmit={async (values, { setSubmitting }) => {
        //             const res = await dispatch(registerUserThunk(values));
        //             setSubmitting(false);
        //             if (res.meta.requestStatus === 'fulfilled') {
        //                 navigate('/login');
        //             }
        //         }}
        //     >
        //         {({ values, setFieldValue, isSubmitting }) => (
        //             <Form>
        //                 <div className="mb-3">
        //                     <label className="form-label">Username</label>
        //                     <Field name="username" className="form-control" required minLength={3} />
        //                 </div>
        //                 <div className="mb-3">
        //                     <label className="form-label">Password</label>
        //                     <Field name="password" type="password" className="form-control" required minLength={6} />
        //                 </div>
        //                 <div className="mb-3">
        //                     <label className="form-label">Email</label>
        //                     <Field name="email" type="email" className="form-control" required />
        //                 </div>
        //                 <div className="mb-3">
        //                     <label className="form-label">Address</label>
        //                     <Field name="address" className="form-control" required />
        //                 </div>
        //                 <div className="mb-3">
        //                     <label className="form-label">Pincode</label>
        //                     <Field name="pincode" className="form-control" pattern="\d{6}" maxLength={6} required />
        //                 </div>
        //                 <div className="mb-3">
        //                     <label className="form-label">Roles</label><br />
        //                     <label className="me-3">
        //                         <input
        //                             type="checkbox"
        //                             checked={values.roles.includes('ROLE_USER')}
        //                             onChange={e => {
        //                                 if (e.target.checked)
        //                                     setFieldValue('roles', [...values.roles, 'ROLE_USER']);
        //                                 else
        //                                     setFieldValue('roles', values.roles.filter((r) => r !== 'ROLE_USER'));
        //                             }}
        //                         /> User
        //                     </label>
        //                     <label className="me-3">
        //                         <input
        //                             type="checkbox"
        //                             checked={values.roles.includes('ROLE_SELLER')}
        //                             onChange={e => {
        //                                 if (e.target.checked)
        //                                     setFieldValue('roles', [...values.roles, 'ROLE_SELLER']);
        //                                 else
        //                                     setFieldValue('roles', values.roles.filter((r) => r !== 'ROLE_SELLER'));
        //                             }}
        //                         /> Seller
        //                     </label>
        //                     <label>
        //                         <input
        //                             type="checkbox"
        //                             checked={values.roles.includes('ROLE_DELIVERY')}
        //                             onChange={e => {
        //                                 if (e.target.checked)
        //                                     setFieldValue('roles', [...values.roles, 'ROLE_DELIVERY']);
        //                                 else
        //                                     setFieldValue('roles', values.roles.filter((r) => r !== 'ROLE_DELIVERY'));
        //                             }}
        //                         /> Delivery
        //                     </label>
        //                 </div>
        //                 <button className="btn btn-success w-100" type="submit" disabled={isSubmitting || loading}>
        //                     {loading ? "Registering..." : "Register"}
        //                 </button>
        //                 {error && <div className="alert alert-danger mt-3">{error}</div>}
        //             </Form>
        //         )}
        //     </Formik>
        //     <div className="text-center mt-3">
        //         <Link to="/login">Already have an account? Login</Link>
        //     </div>
        // </div>

        <div className="container d-flex justify-content-center align-items-center">
            <div
                className="card border-0 p-4"
                style={{
                    maxWidth: "500px",
                    width: "100%",
                    borderRadius: "1rem",
                }}
            >
                {/* Header Section */}
                <div className="text-center mb-4">
                    <div
                        className="rounded-circle bg-success bg-opacity-10 d-inline-flex align-items-center justify-content-center mb-3"
                        style={{ width: "70px", height: "70px" }}
                    >
                        <i className="bi bi-person-plus-fill fs-1 text-success"></i>
                    </div>
                    <h3 className="fw-bold text-success mb-0">Create Account</h3>
                    <p className="text-muted small">Join us to start your shopping journey</p>
                </div>
                <Formik
                    initialValues={{
                        username: "",
                        password: "",
                        email: "",
                        address: "",
                        pincode: "",
                        roles: ["ROLE_USER"],
                    }}
                    onSubmit={async (values, { setSubmitting }) => {
                        const res = await dispatch(registerUserThunk(values));
                        setSubmitting(false);
                        if (res.meta.requestStatus === "fulfilled") {
                            navigate("/login");
                        }
                    }}
                >
                    {({ values, setFieldValue, isSubmitting }) => (
                        <Form>
                            {/* Username */}
                            <div className="mb-3">
                                <label className="form-label fw-semibold">
                                    <i className="bi bi-person-fill me-2 text-success"></i>Username
                                </label>
                                <Field
                                    name="username"
                                    className="form-control shadow-sm"
                                    required
                                    minLength={3}
                                    placeholder="Enter your username"
                                />
                            </div>
                            {/* Password */}
                            <div className="mb-3">
                                <label className="form-label fw-semibold">
                                    <i className="bi bi-lock-fill me-2 text-success"></i>Password
                                </label>
                                <Field
                                    name="password"
                                    type="password"
                                    className="form-control shadow-sm"
                                    required
                                    minLength={6}
                                    placeholder="Enter your password"
                                />
                            </div>
                            {/* Email */}
                            <div className="mb-3">
                                <label className="form-label fw-semibold">
                                    <i className="bi bi-envelope-fill me-2 text-success"></i>Email
                                </label>
                                <Field
                                    name="email"
                                    type="email"
                                    className="form-control shadow-sm"
                                    required
                                    placeholder="Enter your email"
                                />
                            </div>
                            {/* Address */}
                            <div className="mb-3">
                                <label className="form-label fw-semibold">
                                    <i className="bi bi-geo-alt-fill me-2 text-success"></i>Address
                                </label>
                                <Field
                                    name="address"
                                    className="form-control shadow-sm"
                                    required
                                    placeholder="Enter your address"
                                />
                            </div>
                            {/* Pincode */}
                            <div className="mb-3">
                                <label className="form-label fw-semibold">
                                    <i className="bi bi-123 me-2 text-success"></i>PIN Code
                                </label>
                                <Field
                                    name="pincode"
                                    className="form-control shadow-sm"
                                    pattern="\d{6}"
                                    maxLength={6}
                                    required
                                    placeholder="Enter 6-digit PIN"
                                />
                            </div>
                            {/* Roles Section */}
                            {/* <div className="mb-4">
                                <label className="form-label fw-semibold d-block">
                                    <i className="bi bi-person-badge-fill me-2 text-success"></i>Select Role(s)
                                </label>
                                <div className="d-flex flex-wrap gap-3">
                                    <div className="form-check">
                                        <input
                                            className="form-check-input"
                                            type="checkbox"
                                            checked={values.roles.includes("ROLE_USER")}
                                            onChange={(e) => {
                                                if (e.target.checked)
                                                    setFieldValue("roles", [...values.roles, "ROLE_USER"]);
                                                else
                                                    setFieldValue(
                                                        "roles",
                                                        values.roles.filter((r) => r !== "ROLE_USER")
                                                    );
                                            }}
                                            id="roleUser"
                                        />
                                        <label className="form-check-label" htmlFor="roleUser">
                                            User
                                        </label>
                                    </div>
                                    <div className="form-check">
                                        <input
                                            className="form-check-input"
                                            type="checkbox"
                                            checked={values.roles.includes("ROLE_SELLER")}
                                            onChange={(e) => {
                                                if (e.target.checked)
                                                    setFieldValue("roles", [...values.roles, "ROLE_SELLER"]);
                                                else
                                                    setFieldValue(
                                                        "roles",
                                                        values.roles.filter((r) => r !== "ROLE_SELLER")
                                                    );
                                            }}
                                            id="roleSeller"
                                        />
                                        <label className="form-check-label" htmlFor="roleSeller">
                                            Seller
                                        </label>
                                    </div>
                                    <div className="form-check">
                                        <input
                                            className="form-check-input"
                                            type="checkbox"
                                            checked={values.roles.includes("ROLE_DELIVERY")}
                                            onChange={(e) => {
                                                if (e.target.checked)
                                                    setFieldValue("roles", [
                                                        ...values.roles,
                                                        "ROLE_DELIVERY",
                                                    ]);
                                                else
                                                    setFieldValue(
                                                        "roles",
                                                        values.roles.filter((r) => r !== "ROLE_DELIVERY")
                                                    );
                                            }}
                                            id="roleDelivery"
                                        />
                                        <label className="form-check-label" htmlFor="roleDelivery">
                                            Delivery
                                        </label>
                                    </div>
                                </div>
                            </div> */}
                            {/* Submit Button */}
                            <button
                                className="btn btn-success w-100 py-2 fw-semibold rounded-pill shadow-sm"
                                type="submit"
                                disabled={isSubmitting || loading}
                            >
                                {loading ? (
                                    <>
                                        <span
                                            className="spinner-border spinner-border-sm me-2"
                                            role="status"
                                        ></span>
                                        Registering...
                                    </>
                                ) : (
                                    <>
                                        <i className="bi bi-person-check-fill me-2"></i>Register
                                    </>
                                )}
                            </button>
                            {error && (
                                <div className="alert alert-danger mt-3 small text-center">
                                    <i className="bi bi-exclamation-triangle me-2"></i>
                                    {error}
                                </div>
                            )}
                        </Form>
                    )}
                </Formik>
                {/* Footer */}
                <div className="text-center mt-4">
                    <p className="text-muted mb-0">
                        Already have an account?{" "}
                        <Link
                            to="/login"
                            className="text-success fw-semibold text-decoration-none"
                        >
                            Login here
                        </Link>
                    </p>
                </div>
            </div>
        </div>
    );
};
export default Register;