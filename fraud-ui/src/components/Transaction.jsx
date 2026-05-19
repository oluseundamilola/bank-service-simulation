import React from "react";
import "./Transaction.css";
import { useNavigate } from "react-router-dom";

const Transaction = ({
    activeView,
    transactions,
    page,
    totalPages,
    setPage,
}) => {

    const navigate = useNavigate();

    const handleTransactionClick = (tx) => {
        navigate(`/user/transactions/${tx.account}`);
    };

    return (

        <div className="logs-section">

            {/* =========================
                PAGINATION
            ========================= */}

            {activeView === "all" && (

                <div className="pagination-container">

                    <button
                        className="pagination-btn"
                        disabled={page === 0}
                        onClick={() =>
                            setPage((prev) => prev - 1)
                        }
                    >
                        Previous
                    </button>

                    <span className="pagination-text">
                        Page {page + 1} of {totalPages}
                    </span>

                    <button
                        className="pagination-btn"
                        disabled={
                            page + 1 >= totalPages
                        }
                        onClick={() =>
                            setPage((prev) => prev + 1)
                        }
                    >
                        Next
                    </button>

                </div>

            )}

            <div className="logs-header">

                <h2>
                    {activeView === "all"
                        ? "All Transactions"
                        : "Live Transaction Stream"}
                </h2>

            </div>

            <div className="logs-container">

                {transactions.map((tx) => (

                    <div
                        key={tx.id}
                        className={`log-row ${
                            tx.isNew
                                ? "highlight-new"
                                : ""
                        }`}
                         onClick={() => handleTransactionClick(tx)}
                        style={{ cursor: "pointer" }}
                    >

                        <div className="log-left">

                            <span className="transaction-ref">
                                {tx.ref}
                            </span>

                            <span className="transaction-account">
                                Account: {tx.account}
                            </span>

                            <span className="transaction-amount">
                                {tx.amount}
                            </span>

                            <span className="transaction-reason">
                                {tx.reason}
                            </span>

                        </div>

                        <div className="log-right">

                            <span
                                className={`status-badge ${tx.color}`}
                            >
                                {tx.color.toUpperCase()}
                            </span>

                            <span className="transaction-time">
                                {tx.time}
                            </span>

                        </div>

                    </div>

                ))}

            </div>

            

        </div>
    );
};

export default Transaction;