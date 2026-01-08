import React, { useEffect } from "react";
import { useDispatch, useSelector } from "react-redux";
import { updateProfileThunk } from "./thunks/updateProfile";
import { fetchProfileThunk } from "./thunks/fetchProfile";
import { Formik, Form, Field, ErrorMessage } from "formik";

const Profile = () => {
    const dispatch = useDispatch();
    const { profile, loading, error } = useSelector(state => state.profile);
    useEffect(() => {
        dispatch(fetchProfileThunk());
    }, [dispatch]);
    if (loading) return <div className="text-center mt-5">
        <div className="text-center my-5">
            <div className="spinner-border text-primary" role="status">
                <span className="visually-hidden">Loading...</span>
            </div>
        </div>
    </div>;
    if (error) return <div className="alert alert-danger mt-5">{error}</div>;
    if (!profile) return null;
    return (
        <div className="container py-5 d-flex justify-content-center">
            <div className="profile-card shadow-sm p-4 rounded-4">
                {/* Profile Header */}
                <div className="text-center mb-4">
                    <div className="profile-avatar mx-auto mb-3">
                        <i className="bi bi-person-circle text-white" style={{ fontSize: 48 }}></i>
                    </div>
                    <h3 className="fw-bold text-dark mb-1">My Account</h3>
                    <p className="text-muted small">Manage your profile & personal details</p>
                    <hr />
                </div>
                {/* Formik Form */}
                <Formik
                    enableReinitialize
                    initialValues={{
                        username: profile.username || "",
                        email: profile.email || "",
                        address: profile.address || "",
                        pincode: profile.pincode || ""
                    }}
                    validate={(values) => {
                        const errors = {};
                        if (!values.email) errors.email = "Email is required";
                        else if (!/^.+@.+\..+$/.test(values.email)) errors.email = "Invalid email format";
                        if (!values.address) errors.address = "Address is required";
                        if (!values.pincode) errors.pincode = "Pincode is required";
                        else if (!/^\d{6}$/.test(values.pincode)) errors.pincode = "Must be 6 digits";
                        return errors;
                    }}
                    onSubmit={async (values, { setSubmitting }) => {
                        await dispatch(updateProfileThunk(values));
                        setSubmitting(false);
                    }}
                >
                    {({ isSubmitting }) => (
                        <Form className="px-2">
                            {/* Username */}
                            <div className="mb-3">
                                <label className="form-label fw-semibold text-secondary">Username</label>
                                <Field
                                    name="username"
                                    className="form-control profile-input"
                                    disabled
                                />
                                <small className="text-muted">Username cannot be changed</small>
                            </div>
                            {/* Email */}
                            <div className="mb-3">
                                <label className="form-label fw-semibold text-secondary">Email</label>
                                <Field
                                    name="email"
                                    type="email"
                                    className="form-control profile-input"
                                    placeholder="Enter your email"
                                />
                                <ErrorMessage name="email" className="text-danger small" component="div" />
                            </div>
                            {/* Address */}
                            <div className="mb-3">
                                <label className="form-label fw-semibold text-secondary">Address</label>
                                <Field
                                    as="textarea"
                                    name="address"
                                    rows="2"
                                    className="form-control profile-input"
                                    placeholder="Full delivery address"
                                />
                                <ErrorMessage name="address" className="text-danger small" component="div" />
                            </div>
                            {/* Pincode */}
                            <div className="mb-4">
                                <label className="form-label fw-semibold text-secondary">Pincode</label>
                                <Field
                                    name="pincode"
                                    maxLength="6"
                                    className="form-control profile-input"
                                    placeholder="6-digit PIN"
                                />
                                <ErrorMessage name="pincode" className="text-danger small" component="div" />
                            </div>
                            {/* Submit Button */}
                            <button
                                type="submit"
                                className="btn profile-btn w-100 py-2 fw-semibold"
                                disabled={isSubmitting}
                            >
                                {isSubmitting ? "Updating..." : "Update Profile"}
                            </button>
                        </Form>
                    )}
                </Formik>
            </div>
        </div>
    );
};
export default Profile;