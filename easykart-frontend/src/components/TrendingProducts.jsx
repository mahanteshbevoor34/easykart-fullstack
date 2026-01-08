import { useSelector } from "react-redux";
import { Link } from "react-router-dom";

export const TrendingProducts = () => {

    const {products} = useSelector(state => state.product);

    return <>
     {/* 🔥 SECTION: TRENDING PRODUCTS */}
                    <h3 className="fw-bold mb-3 text-primary">🔥 Trending Deals</h3>
                    <div className="scroll-container mb-5">
                        {products.slice(0, 10).map((product) => (
                            <Link to={`/product/${product.id}`} style={{ textDecoration: "none" }} key={product.id}> 
                            <div className="scroll-card shadow-sm" key={product.id}>
                                <img src={`http://localhost:8080/api/uploads/product-images/${product.imageUrl}`} alt={product.name} />
                                <h6 className="fw-semibold mt-2">{product.name.slice(0, 15)}</h6>
                                <span className="text-success fw-bold">₹{product.price}</span>
                            </div></Link>
                        ))}
                    </div>
    
    </>
}

export default TrendingProducts;