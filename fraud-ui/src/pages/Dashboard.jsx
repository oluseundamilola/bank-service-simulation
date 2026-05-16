import React, { useEffect, useState, useRef } from "react";
import "./Dashboard.css";

const Dashboard = () => {

    const [transactions, setTransactions] = useState([]);

    const [stats, setStats] = useState({
        green: 0,
        yellow: 0,
        orange: 0,
        red: 0,
    });

    // =========================
    // NEW STATES
    // =========================
    const [activeView, setActiveView] = useState("all");
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    const eventSourceRef = useRef(null);

    // =========================
    // FETCH ALL TRANSACTIONS
    // =========================
    const fetchAllTransactions = async (pageNumber = 0) => {

        try {

            const response = await fetch(
                `http://localhost:8070/api/user/transactions/search?page=${pageNumber}&size=50`
            );

            const data = await response.json();

            const formattedTransactions = data.content.map((tx) => ({
                id: crypto.randomUUID(),
                ref: tx.transactionReference,
                account: tx.fromAccount,
                amount: `₦${tx.amount}`,
                color: (tx.color || "green").toLowerCase(),
                reason: tx.reason || "Safe transaction",
                time: new Date(tx.createdAt).toLocaleTimeString(),
                isNew: false,
            }));

            // set transactions
            setTransactions(formattedTransactions);

            // set stats from endpoint
            setStats({
                green: data.numberOfGreen || 0,
                yellow: data.numberOfYellow || 0,
                orange: data.numberOfOrange || 0,
                red: data.numberOfRed || 0,
            });

            setTotalPages(data.totalPages || 0);

        } catch (error) {

            console.error(
                "Failed to fetch transactions",
                error
            );
        }
    };

    // =========================
    // HANDLE VIEW CHANGES
    // =========================
    useEffect(() => {

        // =========================
        // ALL TRANSACTIONS VIEW
        // =========================
        if (activeView === "all") {

            // stop live stream
            if (eventSourceRef.current) {
                eventSourceRef.current.close();
            }

            fetchAllTransactions(page);

            return;
        }

        // =========================
        // LIVE TRANSACTIONS VIEW
        // =========================

        // clear old transactions
        setTransactions([]);

        // reset live stats
        setStats({
            green: 0,
            yellow: 0,
            orange: 0,
            red: 0,
        });

        const connectSSE = () => {

            const eventSource = new EventSource(
                "http://localhost:8070/api/fraud/live-transactions"
            );

            eventSourceRef.current = eventSource;

            eventSource.onopen = () =>
                console.log("SSE connected");

            eventSource.addEventListener(
                "transaction",
                (event) => {

                    const tx = JSON.parse(event.data);

                    const id = crypto.randomUUID();

                    const formattedTx = {
                        id,
                        ref: tx.transactionReference,
                        account: tx.fromAccount,
                        amount: `₦${tx.amount}`,
                        color: (
                            tx.color || "green"
                        ).toLowerCase(),
                        reason:
                            tx.reason ||
                            "Safe transaction",
                        time: new Date(
                            tx.createdAt
                        ).toLocaleTimeString(),
                        isNew: true,
                    };

                    // add new transaction
                    setTransactions((prev) => [
                        formattedTx,
                        ...prev.slice(0, 49),
                    ]);

                    // remove glow after animation
                    setTimeout(() => {

                        setTransactions((prev) =>
                            prev.map((t) =>
                                t.id === id
                                    ? {
                                          ...t,
                                          isNew: false,
                                      }
                                    : t
                            )
                        );

                    }, 2800);

                    // update LIVE stats ONLY
                    setStats((prev) => ({
                        ...prev,
                        [formattedTx.color]:
                            (
                                prev[
                                    formattedTx.color
                                ] || 0
                            ) + 1,
                    }));
                }
            );

            eventSource.onerror = () => {

                console.error(
                    "SSE error — reconnecting..."
                );

                eventSource.close();

                setTimeout(connectSSE, 3000);
            };
        };

        connectSSE();

        return () => {

            if (eventSourceRef.current) {
                eventSourceRef.current.close();
            }
        };

    }, [activeView, page]);

    return (

        <div className="dashboard-container">

            <div className="dashboard-header">

                <h1>Fraud Engine Dashboard</h1>

                <p>
                    Real-time fraud monitoring system
                </p>

            </div>

            {/* =========================
                VIEW BUTTONS
            ========================= */}

            <div className="view-buttons-container">

                <button
                    className={`view-btn ${
                        activeView === "all"
                            ? "active-view-btn"
                            : ""
                    }`}
                    onClick={() => {

                        setActiveView("all");
                        setPage(0);

                    }}
                >
                    All Transactions
                </button>

                <button
                    className={`view-btn ${
                        activeView === "live"
                            ? "active-view-btn"
                            : ""
                    }`}
                    onClick={() => {

                        setActiveView("live");

                    }}
                >
                    Monitor LIVE Transactions
                </button>

            </div>

            {/* =========================
                STATS GRID
            ========================= */}

            <div className="stats-grid">

                <div className="stat-card green-card">
                    <h2>{stats.green}</h2>
                    <p>Green Transactions</p>
                </div>

                <div className="stat-card yellow-card">
                    <h2>{stats.yellow}</h2>
                    <p>Yellow Alerts</p>
                </div>

                <div className="stat-card orange-card">
                    <h2>{stats.orange}</h2>
                    <p>Orange Alerts</p>
                </div>

                <div className="stat-card red-card">
                    <h2>{stats.red}</h2>
                    <p>Blocked Transactions</p>
                </div>

            </div>

            {/* =========================
                LOG SECTION
            ========================= */}

            <div className="logs-section">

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

            </div>

        </div>
    );
};

export default Dashboard;