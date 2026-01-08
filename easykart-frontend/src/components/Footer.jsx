
const Footer = () => (
    <>
    
    <footer className="footer-section text-light pt-5 mt-5 bg-dark">
        <div className="container">
            <div className="row gy-4">
                <div className="col-lg-3 col-md-6">
                    <h4 className="fw-bold mb-3">
                        <i className="bi bi-bag-heart-fill me-2"></i> EasyKart
                    </h4>
                    <p className="small opacity-75">
                        Your trusted marketplace for quality products with fast delivery,
                        secure payments and a shopping experience you’ll love.
                    </p>
                    <div className="d-flex gap-2 mt-3">
                        <a className="text-light fs-5" href="#"><i className="bi bi-facebook"></i></a>
                        <a className="text-light fs-5" href="#"><i className="bi bi-twitter"></i></a>
                        <a className="text-light fs-5" href="#"><i className="bi bi-instagram"></i></a>
                        <a className="text-light fs-5" href="#"><i className="bi bi-youtube"></i></a>
                    </div>
                </div>
                <div className="col-lg-2 col-md-6">
                    <h6 className="fw-semibold mb-3">Quick Links</h6>
                    <ul className="list-unstyled small">
                        <li><a href="/" className="footer-link">Home</a></li>
                        <li><a href="/cart" className="footer-link">My Cart</a></li>
                        <li><a href="/orders" className="footer-link">Track Orders</a></li>
                        <li><a href="/products" className="footer-link">All Products</a></li>
                    </ul>
                </div>
                <div className="col-lg-3 col-md-6">
                    <h6 className="fw-semibold mb-3">Partner With Us</h6>
                    <ul className="list-unstyled small">
                        <li><a href="/become-seller" className="footer-link">Become a Seller</a></li>
                        <li><a href="/become-delivery" className="footer-link">Become Delivery Partner</a></li>
                        <li><a href="/seller-dashboard" className="footer-link">Seller Dashboard</a></li>
                        <li><a href="/delivery-dashboard" className="footer-link">Delivery Dashboard</a></li>
                    </ul>
                </div>
                <div className="col-lg-4 col-md-6">
                    <h6 className="fw-semibold mb-3">Customer Support</h6>
                    <p className="small mb-1"><i className="bi bi-envelope me-2"></i>support@easykart.com</p>
                    <p className="small mb-1"><i className="bi bi-telephone me-2"></i>+91 98765 43210</p>
                    <p className="small"><i className="bi bi-geo-alt me-2"></i>Mumbai, India</p>

                    <div className="d-flex gap-2 mt-2">
                        <img src="https://upload.wikimedia.org/wikipedia/commons/7/78/Google_Play_Store_badge_EN.svg"
                            height="38" style={{cursor:"pointer"}}/>
                            <img src="https://developer.apple.com/assets/elements/badges/download-on-the-app-store.svg"
                                height="38" style={{cursor:"pointer"}}/>
                            </div>
                    </div>
                </div>
                <div className="text-center mt-4 pt-3 border-top border-secondary">
                    <span className="small opacity-75 me-2">We accept: </span>
                    <img src="https://upload.wikimedia.org/wikipedia/commons/0/04/Visa.svg" height="22" className="mx-2" />
                    <img src="https://upload.wikimedia.org/wikipedia/commons/a/a4/Mastercard_2019_logo.svg" height="22" className="mx-2" />
                    <img src="https://upload.wikimedia.org/wikipedia/commons/6/6f/UPI_logo.svg" height="22" className="mx-2" />
                    <img src="https://upload.wikimedia.org/wikipedia/commons/2/24/Paytm_Logo_%28standalone%29.svg" height="22" className="mx-2" />
                    <img src="https://upload.wikimedia.org/wikipedia/commons/8/89/Razorpay_logo.svg" height="22" className="mx-2" />
                </div>

                <div className="text-center small opacity-75 mt-3 pb-3">
                    © 2025 EasyKart Pvt Ltd. All Rights Reserved ·
                    <a href="/privacy" className="footer-link">Privacy Policy</a> ·
                    <a href="/terms" className="footer-link">Terms</a> ·
                    <a href="/refunds" className="footer-link">Refund Policy</a>
                </div>
            </div>
    </footer></>
);
export default Footer;