import React, { useEffect } from "react";
import { Formik, Form, Field, ErrorMessage } from "formik";
import { useDispatch, useSelector } from "react-redux";
import updateProductThunk from "./thunks/updateProduct";
import fetchProductByIdThunk from "./thunks/fetchProductsById";
import { useNavigate, useParams } from "react-router-dom";

const EditProduct = () => {
    const dispatch = useDispatch();
    const navigate = useNavigate();
    const { id } = useParams();
    const { currentProduct, loading, error } = useSelector(state => state.product);
    useEffect(() => {
        dispatch(fetchProductByIdThunk(id));
    }, [dispatch, id]);
    const validate = values => {
        const errors = {};
        if (!values.name) errors.name = "Required";
        if (!values.description) errors.description = "Required";
        if (!values.price || Number(values.price) <= 0) errors.price = "Price must be greater than 0";
        if (!values.quantity || Number(values.quantity) < 0) errors.quantity = "Quantity cannot be negative";
        return errors;
    };
    if (!currentProduct) return <div className="text-center mt-5">Loading product...</div>;
    return (
        <div className="container py-4" style={{ maxWidth: 500 }}>
            <h2>Edit Product</h2>
            <Formik
                enableReinitialize
                initialValues={{
                    name: currentProduct.name || "",
                    description: currentProduct.description || "",
                    category: currentProduct.category || "",
                    brand: currentProduct.brand || "",
                    price: currentProduct.price || "",
                    quantity: currentProduct.quantity || "",
                    sizeOptions: currentProduct.sizeOptions || "",
                    imageUrl: currentProduct.imageUrl || "",
                }}
                validate={validate}
                onSubmit={async (values, { setSubmitting }) => {
                    const res = await dispatch(updateProductThunk({ id, ...values }));
                    setSubmitting(false);
                    if (res.meta.requestStatus === "fulfilled") {
                        navigate("/seller-dashboard");
                    }
                }}
            >
                {({ isSubmitting }) => (
                    <Form>
                        {["name", "description", "category", "brand", "price", "quantity", "sizeOptions", "imageUrl"].map(field => (
                            <div className="mb-3" key={field}>
                                <label htmlFor={field} className="form-label">{field.charAt(0).toUpperCase() + field.slice(1)}</label>
                                <Field
                                    name={field}
                                    className="form-control"
                                    type={field === "price" || field === "quantity" ? "number" : "text"}
                                />
                                <ErrorMessage name={field} component="div" className="text-danger" />
                            </div>
                        ))}
                        <button className="btn btn-primary w-100" type="submit" disabled={isSubmitting || loading}>
                            {loading ? "Saving..." : "Save Changes"}
                        </button>
                        {error && <div className="alert alert-danger mt-3">{error}</div>}
                    </Form>
                )}
            </Formik>
        </div>
    );
};
export default EditProduct;