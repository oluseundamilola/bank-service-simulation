import React from "react";
import "./Card.css";

const Card = ({ value, label, color }) => {
    return (
        <div className={`stat-card ${color}-card`}>
            <h2>{value}</h2>
            <p>{label}</p>
        </div>
    );
};

export default Card;