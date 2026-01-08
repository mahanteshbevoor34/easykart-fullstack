
import React, { useCallback } from "react";
import { useDispatch, useSelector } from "react-redux";
import { createOrderThunk } from "./thunks/createOrderThunk";
import { verifyPaymentThunk } from "./thunks/verifyPaymentThunk";
const RAZORPAY_KEY = "rzp_test_Rf5lCj36szwc4R"; // your test key
const loadRazorpayScript = (src) =>
    new Promise((resolve) => {
        if (document.querySelector(`script[src="${src}"]`)) return resolve(true);
        const script = document.createElement("script");
        script.src = src;
        script.onload = () => resolve(true);
        script.onerror = () => resolve(false);
        document.body.appendChild(script);
    });
const PaymentComponent = ({ amount, orderId, onSuccess, onError }) => {
    const dispatch = useDispatch();
    const { loading, paymentVerified, error } = useSelector((s) => s.payment);
    const displayRazorpay = useCallback(async () => {
        if (!amount || !orderId) {
            const msg = "Missing amount or orderId for payment";
            console.error(msg, { amount, orderId });
            onError?.(msg);
            return;
        }
        const loaded = await loadRazorpayScript("https://checkout.razorpay.com/v1/checkout.js");
        if (!loaded) {
            onError?.("Failed to load Razorpay SDK");
            return;
        }
        try {
            // create order on backend (sends amount + orderId)
            const action = await dispatch(createOrderThunk({ amount, orderId }));
            if (action.type !== "payment/createOrder/fulfilled") {
                const errMsg = action.payload || action.error?.message || "Failed to create order";
                console.error("Create order failed:", errMsg);
                onError?.(errMsg);
                return;
            }
            const orderData = action.payload;
            console.log("Created razorpay order:", orderData);
            // Prepare razorpay options
            const options = {
                key: RAZORPAY_KEY,
                amount: orderData.amount, // in paisa
                currency: orderData.currency || "INR",
                order_id: orderData.id,
                name: "EasyKart",
                description: "Order Payment",
                handler: function (response) {
                    console.log("Razorpay response:", response);
                    // dispatch verification
                    dispatch(
                        verifyPaymentThunk({
                            razorpay_order_id: response.razorpay_order_id,
                            razorpay_payment_id: response.razorpay_payment_id,
                            razorpay_signature: response.razorpay_signature,
                        })
                    )
                        .unwrap()
                        .then((res) => {
                            console.log("Payment verified:", res);
                            onSuccess?.(res);
                        })
                        .catch((verifyErr) => {
                            console.error("verifyPaymentThunk failed:", verifyErr);
                            onError?.(verifyErr?.message || "Payment verification failed");
                        });
                },
                prefill: { name: "", email: "", contact: "" },
                theme: { color: "#0d6efd" },
                modal: { ondismiss: () => onError?.("Payment popup closed by user") },
            };
            const rzp = new window.Razorpay(options);
            rzp.open();
        } catch (err) {
            console.error("displayRazorpay error:", err);
            onError?.(err?.message || "Payment initiation failed");
        }
    }, [dispatch, amount, orderId, onSuccess, onError]);
    return (
        <div className="text-center mt-3">
            <button
                onClick={displayRazorpay}
                disabled={loading || paymentVerified}
                className="btn btn-success px-4 py-2"
            >
                {loading ? "Processing..." : paymentVerified ? "Payment Successful" : `Pay ₹${amount}`}
            </button>
            {error && <div className="text-danger mt-2">{error}</div>}
        </div>
    );
};
export default PaymentComponent;