import { useSelector } from "react-redux";
import { useNavigate } from "react-router-dom";

export const CategoriesSection = () => {


     const categories = [
            { name: "Mobiles", img: "src/assets/mobile.png" },
            { name: "Fashion", img: "src/assets/Fashion.png" },
            { name: "Grocery", img: "src/assets/Grocery.png" },
            { name: "Electronics", img: "src/assets/Electronics.png" },
            { name: "Appliances", img: "src/assets/Appliance.png" },
            { name: "Beauty", img: "src/assets/Beautys.png" },
            { name: "Shoes", img: "src/assets/shoes.jpg" },
            { name: "Laptops", img: "src/assets/laptops.png" },
            { name: "Ipads", img: "src/assets/ipads.png" }
        ];

    const navigate = useNavigate();

    return <>
    
     {/* 🌈 CATEGORY STRIP */}
                    <div className="d-flex flex-wrap justify-content-between mb-5 category-strip">
                        {categories.map((cat) => (
                            <div
                                className="category-item text-center"
                                key={cat.name}
                                onClick={() => navigate(`/category/${cat.name.toLowerCase()}`)}
                                style={{ cursor: "pointer" }}
                            >
                                <img src={cat.img} alt={cat.name} />
                                <p>{cat.name}</p>
                            </div>
                        ))}
                    </div>
    </>
}

export default CategoriesSection;