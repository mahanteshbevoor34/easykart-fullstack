import { Link } from "react-router-dom";
export default function ProductGrid({ products = [], limit, onAdd, onRemove, getQty }) {

    const displayProducts = limit ? products.slice(0, limit) : products;

    if (!products || products.length === 0) return <p className="text-muted">No products found.</p>;

    return (
        <div className="row">
            {displayProducts.map(product => {
                const quantity = getQty ? getQty(product.id) : 0;
                const isInCart = quantity > 0;
                return (
                    <div className="col-md-3 col-sm-6 col-12 mb-4" key={product.id}>
                        <div
                            className={`card h-100 shadow-sm border-0 product-tile ${isInCart ? "border border-success highlight-cart" : ""}`}
                            style={{ transition: "0.25s" }}
                        >
                            <div className="position-relative">
                                <img
                                    src={`http://localhost:8080/api/uploads/product-images/${product.imageUrl}`}
                                    className="card-img-top"
                                    alt={product.name}
                                    style={{ height: "200px", objectFit: "contain" }}
                                />
                                {/* 🔔 Small badge when product exists in cart */}
                                {isInCart && (
                                    <span className="badge bg-success position-absolute top-0 end-0 m-2">
                                        {quantity}
                                    </span>
                                )}
                            </div>
                            <div className="card-body d-flex flex-column">
                                <h6 className="fw-semibold text-dark">{product.name}</h6>
                                <p className="text-muted small">
                                    {product.description?.length > 50
                                        ? product.description.substring(0, 50) + "..."
                                        : product.description}
                                </p>
                                <div className="fw-bold text-success mb-2">₹{product.price}</div>
                                <div className="mt-auto d-flex justify-content-between align-items-center">
                                    <Link className="btn btn-outline-primary btn-sm" to={`/product/${product.id}`}>
                                        <i className="bi bi-eye"></i> Details
                                    </Link>
                                    {onAdd && onRemove && (
                                        <div className="btn-group">
                                            <button
                                                className="btn btn-outline-primary btn-sm"
                                                onClick={() => onRemove(product.id)}
                                                disabled={quantity === 0}
                                            >
                                                <i className="bi bi-dash"></i>
                                            </button>
                                            <button className="btn btn-outline-secondary btn-sm" disabled>
                                                <strong>{quantity}</strong>
                                            </button>
                                            <button
                                                className={`btn btn-sm ${isInCart ? "btn-success" : "btn-outline-primary"
                                                    }`}
                                                onClick={() => onAdd(product.id)}
                                            >
                                                <i className="bi bi-plus"></i>
                                            </button>
                                        </div>
                                    )}
                                </div>
                            </div>
                        </div>
                    </div>
                );
            })}
        </div>
    );
}