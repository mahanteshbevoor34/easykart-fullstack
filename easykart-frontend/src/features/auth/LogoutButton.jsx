import React from 'react';
import { useNavigate } from 'react-router-dom';
const LogoutButton = () => {
    const navigate = useNavigate();
    function logout() {
        localStorage.removeItem('jwt_token');
        navigate('/login');
    }
    return (<button className="btn btn-outline-danger" onClick={logout}>Logout</button>);
};
export default LogoutButton;