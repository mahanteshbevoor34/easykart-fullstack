import React from 'react';
const ErrorPage = ({ message = "Page not found." }) => (
    <div className="d-flex flex-column align-items-center justify-content-center" style={{ minHeight: "60vh" }}>
        <h1 className="display-1 fw-bold text-danger">404</h1>
        <p className="lead">{message}</p>
        <a href="/" className="btn btn-primary mt-3">Go Home</a>
    </div>
);
export default ErrorPage;