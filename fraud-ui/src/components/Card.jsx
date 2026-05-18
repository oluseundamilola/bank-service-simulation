import React from "react";
import "./Card.css";

const Card = ({
    value,
    label,
    color,
    onClick,
    active,
}) => {

    return (

        <div
            className={`
                stat-card
                ${color}-card
                ${active ? "active-card" : ""}
            `}
            onClick={onClick}
        >

            <h2>{value}</h2>

            <p>{label}</p>

        </div>
    );
};

export default Card;