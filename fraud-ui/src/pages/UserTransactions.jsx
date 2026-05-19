import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import "./UserTransactions.css";

const UserTransactions = () => {

    const { accountNumber } = useParams();

    const [transactions, setTransactions] = useState([]);

    const [loading, setLoading] = useState(true);

    const [error, setError] = useState("");

    useEffect(() => {

        const fetchTransactions = async () => {

            try {

                setLoading(true);

                const response = await fetch(
                    `http://localhost:8070/api/user/transactions/${accountNumber}`
                );

                if (!response.ok) {
                    throw new Error("Failed to fetch transactions");
                }

                const data = await response.json();

                const sortedTransactions = [...data].sort(
                    (a, b) =>
                        new Date(b.createdAt) - new Date(a.createdAt)
                );

                setTransactions(sortedTransactions);

            } catch (err) {

                console.error(err);

                setError("Failed to load transactions");

            } finally {

                setLoading(false);
            }
        };

        fetchTransactions();

    }, [accountNumber]);

    const getBadgeClass = (color) => {

        switch ((color || "").toLowerCase()) {

            case "green":
                return "green";

            case "yellow":
                return "yellow";

            case "orange":
                return "orange";

            case "red":
                return "red";

            default:
                return "green";
        }
    };

    return (

        <div className="user-dashboard-container">

            {/* HEADER */}
            <div className="user-dashboard-header">

                <h1>
                    User Transaction Investigation
                </h1>

                <p>
                    Account Number: {accountNumber}
                </p>

            </div>

            {/* LOADING */}
            {loading && (

                <div className="loading-box">
                    Loading transactions...
                </div>
            )}

            {/* ERROR */}
            {error && (

                <div className="error-box">
                    {error}
                </div>
            )}

            {/* TRANSACTIONS */}
            {!loading && !error && (

                <div className="user-transactions-container">

                    {transactions.length === 0 ? (

                        <div className="empty-box">
                            No transactions found
                        </div>

                    ) : (

                        transactions.map((tx) => (

                            <div
                                key={tx.id}
                                className="user-transaction-row"
                            >

                                {/* LEFT */}
                                <div className="user-transaction-left">

                                    <span className="tx-ref">
                                        {tx.transactionReference}
                                    </span>

                                    <span className="tx-detail">
                                        From: {tx.fromAccount}
                                    </span>

                                    <span className="tx-detail">
                                        To: {tx.toAccount}
                                    </span>

                                    <span className="tx-detail">
                                        Amount: ₦{tx.amount}
                                    </span>

                                    <span className="tx-detail">
                                        Type: {tx.transactionType}
                                    </span>

                                    <span className="tx-detail">
                                        Narration: {tx.narration}
                                    </span>

                                    <span className="tx-detail">
                                        Device ID: {tx.deviceId}
                                    </span>

                                    <span className="tx-detail">
                                        IP Address: {tx.ipAddress}
                                    </span>

                                    <span className="tx-detail">
                                        Location: {tx.location}
                                    </span>

                                    <span className="tx-detail">
                                        Fraud Score: {tx.fraudScore}
                                    </span>

                                    <span className="tx-detail">
                                        Reason: {tx.reason || "Safe transaction"}
                                    </span>

                                </div>

                                {/* RIGHT */}
                                <div className="user-transaction-right">

                                    <span
                                        className={`status-badge ${getBadgeClass(tx.color)}`}
                                    >
                                        {tx.color}
                                    </span>

                                    <span className="status-text">
                                        {tx.status}
                                    </span>

                                    <span className="time-text">
                                        {
                                            new Date(
                                                tx.createdAt
                                            ).toLocaleString()
                                        }
                                    </span>

                                </div>

                            </div>
                        ))
                    )}

                </div>
            )}

        </div>
    );
};

export default UserTransactions;