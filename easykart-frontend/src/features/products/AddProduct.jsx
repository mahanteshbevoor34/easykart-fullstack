import React, { useState } from "react";
import { Formik, Form, Field, ErrorMessage } from "formik";
import { useDispatch, useSelector } from "react-redux";
import { addProductThunk } from "../../features/products/thunks/addProduct";
import { useNavigate } from "react-router-dom";

// const AddProduct = () => {
//     const dispatch = useDispatch();
//     const navigate = useNavigate();
//     const { loading, error } = useSelector(state => state.product);
//     const validate = values => {
//         const errors = {};
//         if (!values.name) errors.name = "Required";
//         if (!values.description) errors.description = "Required";
//         if (!values.price || Number(values.price) <= 0) errors.price = "Price must be greater than 0";
//         if (!values.quantity || Number(values.quantity) < 0) errors.quantity = "Quantity cannot be negative";
//         return errors;
//     };
//     return (
//         <div className="container py-4" style={{ maxWidth: 500 }}>
//             <h2>Add New Product</h2>
//             <Formik
//                 initialValues={{
//                     name: "",
//                     description: "",
//                     category: "",
//                     brand: "",
//                     price: "",
//                     quantity: "",
//                     sizeOptions: "",
//                     imageUrl: ""
//                 }}
//                 validate={validate}
//                 onSubmit={async (values, { setSubmitting }) => {
//                     const res = await dispatch(addProductThunk(values));
//                     setSubmitting(false);
//                     if (res.meta.requestStatus === "fulfilled") {
//                         navigate("/seller-dashboard");
//                     }
//                 }}
//             >
//                 {({ isSubmitting }) => (
//                     <Form>
//                         {["name", "description", "category", "brand", "price", "quantity", "sizeOptions", "imageUrl"].map(field => (
//                             <div className="mb-3" key={field}>
//                                 <label htmlFor={field} className="form-label">{field.charAt(0).toUpperCase() + field.slice(1)}</label>
//                                 <Field
//                                     name={field}
//                                     className="form-control"
//                                     type={field === "price" || field === "quantity" ? "number" : "text"}
//                                 />
//                                 <ErrorMessage name={field} component="div" className="text-danger" />
//                             </div>
//                         ))}
//                         <button className="btn btn-primary w-100" type="submit" disabled={isSubmitting || loading}>
//                             {loading ? "Adding..." : "Add Product"}
//                         </button>
//                         {error && <div className="alert alert-danger mt-3">{error}</div>}
//                     </Form>
//                 )}
//             </Formik>
//         </div>
//     );
// };
// export default AddProduct;


import api from "../../api/axiosConfig";
const initialForm = {
    name: "",
    description: "",
    price: "",
    quantity: "",
    category: "",
    brand: "",
};
const AddProductForm = ({ onSuccess }) => {
    const dispatch = useDispatch();
    const [form, setForm] = useState(initialForm);
    const [imageFile, setImageFile] = useState(null);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState(false);
    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };
    const handleFileChange = (e) => {
        setImageFile(e.target.files[0]);
    };
    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setSuccess(false);
        if (!form.name || !form.price || !imageFile) {
            setError("Please fill all required fields and select an image.");
            return;
        }
        const formData = new FormData();
        formData.append("product", new Blob([JSON.stringify(form)], { type: "application/json" }));
        formData.append("image", imageFile);

        if (imageFile.size > 10 * 1024 * 1024) {
            alert("File too large! Please upload under 10MB.");
            return;
        }
        try {
           dispatch(addProductThunk(formData));
            setSuccess(true);
            setForm(initialForm);
            setImageFile(null);
            if (onSuccess) onSuccess();
        } catch (err) {
            setError(err.response?.data?.message || "Failed to add product");
        }
    };
    return (
        <form
            onSubmit={handleSubmit}
            className="card shadow-sm p-4 border-0"
            style={{ maxWidth: 600, margin: "40px auto", borderRadius: "10px" }}
        >
            <h4 className="text-center mb-4 text-primary fw-bold">
                Add New Product
            </h4>
            {/* Product Name */}
            <div className="mb-3">
                <label className="form-label fw-semibold">Product Name</label>
                <input
                    name="name"
                    value={form.name}
                    onChange={handleChange}
                    placeholder="Enter product name"
                    required
                    className="form-control form-control-lg"
                />
            </div>
            {/* Category & Brand */}
            <div className="row">
                <div className="col-md-6 mb-3">
                    <label className="form-label fw-semibold">Category</label>
                    <input
                        name="category"
                        value={form.category}
                        onChange={handleChange}
                        placeholder="Enter category"
                        required
                        className="form-control"
                    />
                </div>
                <div className="col-md-6 mb-3">
                    <label className="form-label fw-semibold">Brand</label>
                    <input
                        name="brand"
                        value={form.brand}
                        onChange={handleChange}
                        placeholder="Enter brand"
                        required
                        className="form-control"
                    />
                </div>
            </div>
            {/* Price & Quantity */}
            <div className="row">
                <div className="col-md-6 mb-3">
                    <label className="form-label fw-semibold">Price (₹)</label>
                    <input
                        type="number"
                        name="price"
                        value={form.price}
                        onChange={handleChange}
                        placeholder="0.00"
                        required
                        className="form-control"
                    />
                </div>
                <div className="col-md-6 mb-3">
                    <label className="form-label fw-semibold">Quantity</label>
                    <input
                        type="number"
                        name="quantity"
                        value={form.quantity}
                        onChange={handleChange}
                        placeholder="0"
                        required
                        className="form-control"
                    />
                </div>
            </div>
            {/* Description */}
            <div className="mb-3">
                <label className="form-label fw-semibold">Description</label>
                <textarea
                    name="description"
                    value={form.description}
                    onChange={handleChange}
                    placeholder="Enter product description"
                    required
                    className="form-control"
                    rows="3"
                ></textarea>
            </div>
            {/* File Upload */}
            <div className="mb-4">
                <label className="form-label fw-semibold">Upload Product Image</label>
                <input
                    type="file"
                    name="file"
                    accept="image/*"
                    onChange={handleFileChange}
                    className="form-control"
                />
            </div>
            {/* Buttons */}
            <div className="d-flex justify-content-center">
                <button
                    type="submit"
                    className="btn btn-primary px-4 py-2 fw-semibold"
                    style={{ borderRadius: "30px", minWidth: "150px" }}
                >
                    Add Product
                </button>
            </div>
            {/* Messages */}
            {error && (
                <div className="alert alert-danger mt-3 text-center">{error}</div>
            )}
            {success && (
                <div className="alert alert-success mt-3 text-center">
                    Product added successfully!
                </div>
            )}
        </form>
    );
};
export default AddProductForm;