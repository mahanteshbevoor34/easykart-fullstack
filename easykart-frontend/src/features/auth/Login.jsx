import React from 'react';
import { Formik, Form, Field } from 'formik';
import { useDispatch, useSelector } from 'react-redux';
import { loginUserThunk } from './thunks/loginUser';
import { useNavigate, Link } from 'react-router-dom';
const Login = () => {
    const dispatch = useDispatch();
    const navigate = useNavigate();
    const { loading, error } = useSelector(state => state.auth);
    return (
       
        <div className="container d-flex justify-content-center align-items-center vh-100">
            <div
                className="card border-0 p-4"
                style={{
                    maxWidth: "420px",
                    width: "100%",
                    borderRadius: "1rem",
                }}
            >
                <div className="text-center mb-4">
                    <div
                        className="rounded-circle bg-primary bg-opacity-10 d-inline-flex align-items-center justify-content-center mb-3"
                        style={{ width: "70px", height: "70px" }}
                    >
                        <i className="bi bi-person-circle fs-1 text-primary"></i>
                    </div>
                    <h3 className="fw-bold text-primary mb-0">Welcome Back</h3>
                    <p className="text-muted small">Login to continue your journey</p>
                </div>
                <Formik
                    initialValues={{ username: "", password: "" }}
                    onSubmit={async (values, { setSubmitting }) => {
                        const res = await dispatch(loginUserThunk(values));
                        setSubmitting(false);
                        if (res.meta.requestStatus === "fulfilled") {
                            navigate("/");
                        }
                    }}
                >
                    {({ isSubmitting }) => (
                        <Form>
                            <div className="mb-3">
                                <label className="form-label fw-semibold">
                                    <i className="bi bi-person-fill me-2 text-primary"></i>Username
                                </label>
                                <Field
                                    name="username"
                                    className="form-control shadow-sm"
                                    required
                                    minLength={3}
                                    placeholder="Enter your username"
                                />
                            </div>
                            <div className="mb-3">
                                <label className="form-label fw-semibold">
                                    <i className="bi bi-lock-fill me-2 text-primary"></i>Password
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
                            <button
                                className="btn btn-primary w-100 py-2 fw-semibold rounded-pill shadow-sm"
                                type="submit"
                                disabled={isSubmitting || loading}
                            >
                                {loading ? (
                                    <>
                                        <span
                                            className="spinner-border spinner-border-sm me-2"
                                            role="status"
                                        ></span>
                                        Logging in...
                                    </>
                                ) : (
                                    <>
                                        <i className="bi bi-box-arrow-in-right me-2"></i>Login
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
                <div className="text-center mt-4">
                    <p className="text-muted mb-0">
                        Don’t have an account?{" "}
                        <Link to="/register" className="text-primary fw-semibold text-decoration-none">
                            Register here
                        </Link>
                    </p>
                </div>
            </div>
        </div>
    );
};
export default Login;