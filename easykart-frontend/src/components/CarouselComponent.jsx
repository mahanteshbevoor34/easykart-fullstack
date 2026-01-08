import { useSelector } from "react-redux";

export const CarouselComponent = () => {

    const searchQuery = useSelector((state) => state.product?.searchQuery || "");

    if (searchQuery) return null;

    return (
        <div id="heroCarousel" className="carousel slide mb-4 shadow-sm rounded-4 overflow-hidden" data-bs-ride="carousel" data-bs-interval="2500">
            <div className="carousel-inner">
                <div className="carousel-item active">
                    <a href="/category/mobiles">
                        <img
                            src="src/assets/Mobiles_Carousel.png"
                            className="d-block w-100"
                            style={{ height: "200px", objectFit: "cover" }}
                            alt="Mobiles"
                        />
                    </a>
                </div>
                <div className="carousel-item">
                    <a href="/register">
                        <img
                            src="src/assets/Offer_Carousel.png"
                            className="d-block w-100"
                            style={{ height: "200px", objectFit: "cover" }}
                            alt="Offer"
                        />
                    </a>
                </div>
                <div className="carousel-item">
                    <a href="/category/fashion">
                        <img
                            src="src/assets/Handbag_Carousel.png"
                            className="d-block w-100"
                            style={{ height: "200px", objectFit: "cover" }}
                            alt="Handbag"
                        />
                    </a>
                </div>
                <div className="carousel-item">
                    <a href="/register">
                        <img
                            src="src/assets/FashionOffer_Carousel.png"
                            className="d-block w-100"
                            style={{ height: "200px", objectFit: "cover" }}
                            alt="Fashion Offer"
                        />
                    </a>
                </div>
            </div>
            <button
                className="carousel-control-prev"
                type="button"
                data-bs-target="#heroCarousel"
                data-bs-slide="prev"
            >
                <span className="carousel-control-prev-icon"></span>
            </button>
            <button
                className="carousel-control-next"
                type="button"
                data-bs-target="#heroCarousel"
                data-bs-slide="next"
            >
                <span className="carousel-control-next-icon"></span>
            </button>
        </div>
    );
};
export default CarouselComponent;