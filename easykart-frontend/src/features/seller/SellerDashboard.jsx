import { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { fetchSellerProductsThunk } from "./thunks/fetchSellerProducts";
import { addProductThunk } from "../products/thunks/addProduct";
import { updateProductThunk } from "../products/thunks/updateProduct";
import { deleteProductThunk } from "../products/thunks/deleteProduct";
import { useNavigate } from "react-router-dom";

// const initialForm = {
//     name: "",
//     description: "",
//     price: "",
//     quantity: "",
//     category: "",
//     brand: "",
// };
// const SellerDashboard = () => {
//     const dispatch = useDispatch();
//     const { products, loading, error } = useSelector((state) => state.seller);
//     const [form, setForm] = useState(initialForm);
//     const [imageFile, setImageFile] = useState(null);
//     const [editing, setEditing] = useState(null);
//     const uName = localStorage.getItem("user_name");
//     useEffect(() => {
//         if (uName) dispatch(fetchSellerProductsThunk(uName));
//     }, [dispatch, uName]);
//     // handle field change
//     const handleChange = (e) => {
//         setForm({ ...form, [e.target.name]: e.target.value });
//     };
//     const handleFileChange = (e) => {
//         setImageFile(e.target.files[0]);
//     };
//     // ADD or UPDATE product
//     const handleSubmit = async (e) => {
//         e.preventDefault();
//         const formData = new FormData();
//         formData.append(
//             "product",
//             new Blob([JSON.stringify(form)], { type: "application/json" })
//         );
//         if (imageFile) formData.append("image", imageFile);
//         if (editing) {
//             await dispatch(updateProductThunk({ id: editing, formData }));
//         } else {
//             await dispatch(addProductThunk(formData));
//         }
//         setForm(initialForm);
//         setImageFile(null);
//         setEditing(null);
//         dispatch(fetchSellerProductsThunk(uName));
//     };
//     const handleEdit = (product) => {
//         setEditing(product.id);
//         setForm({
//             name: product.name,
//             description: product.description,
//             price: product.price,
//             quantity: product.quantity,
//             category: product.category,
//             brand: product.brand,
//         });
//     };
//     const handleDelete = async (id) => {
//         if (window.confirm("Are you sure to delete this product?")) {
//             await dispatch(deleteProductThunk(id));
//             dispatch(fetchSellerProductsThunk(uName));
//         }
//     };
//     const handleCancel = () => {
//         setEditing(null);
//         setForm(initialForm);
//         setImageFile(null);
//     };
//     return (
//         <div className="container py-4" style={{ maxWidth: 1000 }}>
//             <h2 className="mb-4 text-center fw-bold">
//                 {editing ? "Edit Product" : "Seller Dashboard"}
//             </h2>
//             {/* Add/Edit Product Form */}
//             <form className="card p-4 shadow-sm mb-4" onSubmit={handleSubmit}>
//                 <div className="row mb-3">
//                     <div className="col-md-6">
//                         <input
//                             type="text"
//                             name="name"
//                             value={form.name}
//                             onChange={handleChange}
//                             placeholder="Product Name"
//                             className="form-control"
//                             required
//                         />
//                     </div>
//                     <div className="col-md-6">
//                         <input
//                             type="text"
//                             name="category"
//                             value={form.category}
//                             onChange={handleChange}
//                             placeholder="Category"
//                             className="form-control"
//                             required
//                         />
//                     </div>
//                 </div>
//                 <div className="row mb-3">
//                     <div className="col-md-6">
//                         <input
//                             type="text"
//                             name="brand"
//                             value={form.brand}
//                             onChange={handleChange}
//                             placeholder="Brand"
//                             className="form-control"
//                             required
//                         />
//                     </div>
//                     <div className="col-md-6">
//                         <input
//                             type="number"
//                             name="price"
//                             value={form.price}
//                             onChange={handleChange}
//                             placeholder="Price"
//                             className="form-control"
//                             required
//                         />
//                     </div>
//                 </div>
//                 <div className="row mb-3">
//                     <div className="col-md-6">
//                         <input
//                             type="number"
//                             name="quantity"
//                             value={form.quantity}
//                             onChange={handleChange}
//                             placeholder="Quantity"
//                             className="form-control"
//                             required
//                         />
//                     </div>
//                     <div className="col-md-6">
//                         <input
//                             type="file"
//                             accept="image/*"
//                             onChange={handleFileChange}
//                             className="form-control"
//                         />
//                     </div>
//                 </div>
//                 <textarea
//                     name="description"
//                     value={form.description}
//                     onChange={handleChange}
//                     placeholder="Description"
//                     className="form-control mb-3"
//                     rows="3"
//                     required
//                 ></textarea>
//                 <div>
//                     <button className="btn btn-primary me-2">
//                         {editing ? "Update Product" : "Add Product"}
//                     </button>
//                     {editing && (
//                         <button
//                             type="button"
//                             className="btn btn-outline-secondary"
//                             onClick={handleCancel}
//                         >
//                             Cancel
//                         </button>
//                     )}
//                 </div>
//             </form>
//             {/* Products Table */}
//             {loading ? (
//                 <p>Loading...</p>
//             ) : error ? (
//                 <p className="text-danger">{error}</p>
//             ) : (
//                 <table className="table table-striped align-middle">
//                     <thead className="table-light">
//                         <tr>
//                             <th>Image</th>
//                             <th>Name</th>
//                             <th>Category</th>
//                             <th>Brand</th>
//                             <th>Price</th>
//                             <th>Qty</th>
//                             <th>Actions</th>
//                         </tr>
//                     </thead>
//                     <tbody>
//                         {products.length > 0 ? (
//                             products.map((p) => (
//                                 <tr key={p.id}>
//                                     <td>
//                                         {p.imageUrl ? (
//                                             <img
//                                                 src={`http://localhost:8080/uploads/product-images/${p.imageUrl}`}
//                                                 alt={p.name}
//                                                 style={{
//                                                     width: 60,
//                                                     height: 60,
//                                                     objectFit: "cover",
//                                                     borderRadius: 5,
//                                                 }}
//                                             />
//                                         ) : (
//                                             "No Image"
//                                         )}
//                                     </td>
//                                     <td>{p.name}</td>
//                                     <td>{p.category}</td>
//                                     <td>{p.brand}</td>
//                                     <td>₹{p.price}</td>
//                                     <td>{p.quantity}</td>
//                                     <td>
//                                         <button
//                                             className="btn btn-outline-primary btn-sm me-2"
//                                             onClick={() => handleEdit(p)}
//                                         >
//                                             Edit
//                                         </button>
//                                         <button
//                                             className="btn btn-outline-danger btn-sm"
//                                             onClick={() => handleDelete(p.id)}
//                                         >
//                                             Delete
//                                         </button>
//                                     </td>
//                                 </tr>
//                             ))
//                         ) : (
//                             <tr>
//                                 <td colSpan="7" className="text-center">
//                                     No products found.
//                                 </td>
//                             </tr>
//                         )}
//                     </tbody>
//                 </table>
//             )}
//         </div>
//     );
// };
// export default SellerDashboard;
















const initialForm = {
    name: "",
    description: "",
    price: "",
    quantity: "",
    category: "",
    brand: "",
};
const SellerDashboard = () => {
    const navigate = useNavigate();
    const dispatch = useDispatch();
    const { products, loading, error } = useSelector((state) => state.seller);
    const [form, setForm] = useState(initialForm);
    const [imageFile, setImageFile] = useState(null);
    const [editing, setEditing] = useState(null);
    const uName = localStorage.getItem("user_name");

    useEffect(() => {
        if (uName) dispatch(fetchSellerProductsThunk(uName));
    }, [dispatch, uName]);

    const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });
    const handleFileChange = (e) => setImageFile(e.target.files[0]);

    const handleSubmit = async (e) => {
        e.preventDefault();
        const formData = new FormData();
        formData.append("product", new Blob([JSON.stringify(form)], { type: "application/json" }));
        if (imageFile) formData.append("image", imageFile);
        if (editing) await dispatch(updateProductThunk({ id: editing, formData }));
        else await dispatch(addProductThunk(formData));
        setForm(initialForm);
        setImageFile(null);
        setEditing(null);
        dispatch(fetchSellerProductsThunk(uName));
        navigate("/seller-dashboard");
    };
    const handleEdit = (p) => {
        setEditing(p.id);
        setForm({
            name: p.name,
            description: p.description,
            price: p.price,
            quantity: p.quantity,
            category: p.category,
            brand: p.brand,
        });
    };
    const handleDelete = async (id) => {
        if (window.confirm("Are you sure to delete this product?")) {
            await dispatch(deleteProductThunk(id));
            dispatch(fetchSellerProductsThunk(uName));
        }
    };
    const handleCancel = () => {
        setEditing(null);
        setForm(initialForm);
        setImageFile(null);
    };
    return (
        <div className="container-fluid py-4" style={{ maxWidth: 1200 }}>
            {/* Header */}
            <div className="d-flex align-items-center justify-content-between mb-4">
                <h2 className="fw-bold text-primary mb-0">
                    <i className="bi bi-box-seam me-2"></i>
                    {editing ? "Edit Product" : "Seller Dashboard"}
                </h2>
                <span className="badge bg-light text-dark px-3 py-2">
                    Logged in as: <strong>{uName}</strong>
                </span>
            </div>
            {/* Form Card */}
            <div className="card shadow-sm border-0 mb-4">
                <div className="card-header bg-primary text-white fw-semibold">
                    {editing ? "Update Product Details" : "Add a New Product"}
                </div>
                <div className="card-body">
                    <form onSubmit={handleSubmit}>
                        <div className="row g-3">
                            <div className="col-md-6">
                                <label className="form-label fw-semibold">Product Name</label>
                                <input
                                    type="text"
                                    name="name"
                                    value={form.name}
                                    onChange={handleChange}
                                    className="form-control"
                                    placeholder="Enter product name"
                                    required
                                />
                            </div>
                            <div className="col-md-6">
                                <label className="form-label fw-semibold">Category</label>
                                <input
                                    type="text"
                                    name="category"
                                    value={form.category}
                                    onChange={handleChange}
                                    className="form-control"
                                    placeholder="Enter category"
                                    required
                                />
                            </div>
                            <div className="col-md-6">
                                <label className="form-label fw-semibold">Brand</label>
                                <input
                                    type="text"
                                    name="brand"
                                    value={form.brand}
                                    onChange={handleChange}
                                    className="form-control"
                                    placeholder="Enter brand name"
                                    required
                                />
                            </div>
                            <div className="col-md-3">
                                <label className="form-label fw-semibold">Price (₹)</label>
                                <input
                                    type="number"
                                    name="price"
                                    value={form.price}
                                    onChange={handleChange}
                                    className="form-control"
                                    placeholder="Enter price"
                                    required
                                />
                            </div>
                            <div className="col-md-3">
                                <label className="form-label fw-semibold">Quantity</label>
                                <input
                                    type="number"
                                    name="quantity"
                                    value={form.quantity}
                                    onChange={handleChange}
                                    className="form-control"
                                    placeholder="Enter quantity"
                                    required
                                />
                            </div>
                            <div className="col-md-6">
                                <label className="form-label fw-semibold">Product Image</label>
                                <input
                                    type="file"
                                    accept="image/*"
                                    onChange={handleFileChange}
                                    className="form-control"
                                />
                            </div>
                            <div className="col-md-12">
                                <label className="form-label fw-semibold">Description</label>
                                <textarea
                                    name="description"
                                    value={form.description}
                                    onChange={handleChange}
                                    className="form-control"
                                    rows="3"
                                    placeholder="Describe the product features and details"
                                    required
                                ></textarea>
                            </div>
                        </div>
                        <div className="mt-4">
                            <button className="btn btn-primary px-4 me-2">
                                <i className="bi bi-check2-circle me-2"></i>
                                {editing ? "Update Product" : "Add Product"}
                            </button>
                            {editing && (
                                <button
                                    type="button"
                                    className="btn btn-outline-secondary px-4"
                                    onClick={handleCancel}
                                >
                                    Cancel
                                </button>
                            )}
                        </div>
                    </form>
                </div>
            </div>
            {/* Products Table */}
            <div className="card shadow-sm border-0">
                <div className="card-header bg-light fw-semibold">
                    <i className="bi bi-list-ul me-2"></i> My Products
                </div>
                <div className="card-body p-0">
                    {loading ? (
                        <p className="p-4">Loading...</p>
                    ) : error ? (
                        <p className="text-danger p-4">{error}</p>
                    ) : (
                        <div className="table-responsive">
                            <table className="table table-hover align-middle mb-0">
                                <thead className="table-light">
                                    <tr>
                                        <th scope="col">Image</th>
                                        <th scope="col">Name</th>
                                        <th scope="col">Category</th>
                                        <th scope="col">Brand</th>
                                        <th scope="col">Price</th>
                                        <th scope="col">Qty</th>
                                        <th scope="col" className="text-center">
                                            Actions
                                        </th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {products.length > 0 ? (
                                        products.map((p) => (
                                            <tr key={p.id}>
                                                <td>
                                                    {p.imageUrl ? (
                                                        <img
                                                            src={`http://localhost:8080/api/uploads/product-images/${p.imageUrl}`}
                                                            alt={p.name}
                                                            style={{
                                                                width: 60,
                                                                height: 60,
                                                                objectFit: "contain",
                                                                borderRadius: 5,
                                                            }}
                                                        />
                                                    ) : (
                                                        <span className="text-muted">No Image</span>
                                                    )}
                                                </td>
                                                <td className="fw-semibold w-50">{p.name}</td>
                                                <td>{p.category}</td>
                                                <td>{p.brand}</td>
                                                <td>₹{p.price}</td>
                                                <td>{p.quantity}</td>
                                                <td className="text-center">
                                                    <button
                                                        className="btn btn-outline-primary btn-sm me-2"
                                                        onClick={() => handleEdit(p)}
                                                    >
                                                        <i className="bi bi-pencil-square"></i>
                                                    </button>
                                                    <button
                                                        className="btn btn-outline-danger btn-sm"
                                                        onClick={() => handleDelete(p.id)}
                                                    >
                                                        <i className="bi bi-trash"></i>
                                                    </button>
                                                </td>
                                            </tr>
                                        ))
                                    ) : (
                                        <tr>
                                            <td colSpan="7" className="text-center p-4 text-muted">
                                                No products found. Add your first product!
                                            </td>
                                        </tr>
                                    )}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
};
export default SellerDashboard;