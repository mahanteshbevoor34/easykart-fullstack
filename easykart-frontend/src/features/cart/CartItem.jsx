import { useState, useEffect } from "react";
import { useSelector } from "react-redux";

const CartItem = ({ item, onRemove, onUpdateQuantity }) => {

    const { cartItems, loading, error } = useSelector((state) => state.cart);
    const [quantity, setQuantity] = useState(item.quantity);


    useEffect(() => {
        setQuantity(item.quantity);
    }, [item.quantity]);

    const handleIncrease = () => {
        if (quantity < 10) {
            const newQty = quantity + 1;
            setQuantity(newQty);
            onUpdateQuantity(item.id, newQty);
        }
    };

    const handleDecrease = () => {
        if (quantity > 0) {
            const newQty = quantity - 1;
            setQuantity(newQty);
            onUpdateQuantity(item.id, newQty);
        }
    };

    if (quantity === 0) onRemove();

    return (
        <tr className="align-middle text-center">

            {loading && (
                <div className="text-center my-5">
                    <div className="spinner-border text-primary" role="status">
                        <span className="visually-hidden">Loading...</span>
                    </div>
                </div>
            )}
            {/* Product Info */}
            <td className="text-start d-flex align-items-center">
                <img
                    src={`http://localhost:8080/api/uploads/product-images/${item.imageUrl}`}
                    alt={item.productName}
                    className="me-3"
                    style={{
                        width: "65px",
                        height: "65px",
                        borderRadius: "8px",
                        objectFit: "contain",
                        boxShadow: "0 0 4px rgba(0,0,0,0.1)",
                    }}
                />
                <div>
                    <div className="fw-semibold text-dark">{item.productName}</div>
                    <div className="text-muted small">{item.brand || "Generic"}</div>
                </div>
            </td>
            {/* Quantity Buttons */}
            <td>
                <div className="btn-group" role="group" aria-label="Quantity Control">
                    <button className="btn btn-outline-danger rounded-circle d-flex justify-content-center align-items-center" style={{ width: "20px", height: "25px" }}
                        onClick={handleDecrease}
                        disabled={quantity <= 0}
                    >
                        <i className="bi bi-dash"></i>
                    </button>
                    <span className="px-3 fw-bold fs-6">{quantity}</span>
                    <button className="btn btn-outline-success rounded-circle d-flex justify-content-center align-items-center" style={{ width: "20px", height: "25px" }}
                        onClick={handleIncrease}
                        disabled={quantity >= 10}
                    >
                        <i className="bi bi-plus"></i>
                    </button>
                </div>
            </td>
            {/* Price & Total */}
            <td className="fw-semibold text-success">₹{item.price.toFixed(2)}</td>
            <td className="fw-bold text-dark">₹{(item.price * quantity).toFixed(2)}</td>
            {/* Remove Button */}
            <td>
                <button
                    className="btn btn-danger btn-sm px-2"
                    onClick={onRemove}>
                    <i className="bi bi-trash"></i>
                </button>
            </td>
        </tr>
    );
};
export default CartItem;