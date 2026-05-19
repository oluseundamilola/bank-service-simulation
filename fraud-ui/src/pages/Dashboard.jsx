import React, { useEffect, useState, useRef } from "react";
import "./Dashboard.css";
import Card from "../components/Card"; "../components/Card"
import Transaction from "../components/Transaction"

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
    const [selectedColor, setSelectedColor] =
        useState("");
    const [selectedDate, setSelectedDate] =
        useState("");

    const eventSourceRef = useRef(null);

    // =========================
    // FETCH ALL TRANSACTIONS
    // =========================
    const fetchAllTransactions = async (pageNumber = 0, colorFilter = "", dateFilter = "") => {

        try {

            let url =
                `http://localhost:8070/api/user/transactions/search?page=${pageNumber}&size=50`;

            if (colorFilter) {
                url += `&color=${colorFilter}`;
            }
            if (dateFilter) {
                url += `&date=${dateFilter}`;
            }

            const response = await fetch(url);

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

            fetchAllTransactions(
                page,
                selectedColor,
                selectedDate
            );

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

    }, [activeView, page, selectedColor, selectedDate]);

    return (

        <div className="dashboard-container">

            <div className="dashboard-header">
                <div className="dashboard-header">

                    <div className="dashboard-title">

                        <img
                            src="/logo.png"
                            alt="Fraud Engine Logo"
                            className="dashboard-logo"
                        />

                        <div>
                            <h1>Fraud Engine Dashboard</h1>

                            <p>
                                Real-time fraud monitoring system
                            </p>
                        </div>

                    </div>

                </div>

            </div>

            {/* =========================
                VIEW BUTTONS
            ========================= */}

            <div className="view-buttons-container">

                <div className="date-filter-container">

                    <button
                        className="view-btn"
                        onClick={() => {
                            document
                                .getElementById("datePicker")
                                .showPicker();
                        }}
                    >
                        Filter By Date
                    </button>
                    {selectedDate && (

                        <button
                            className="clear-filter-btn"
                            onClick={() => {

                                setSelectedDate("");
                                setPage(0);

                            }}
                        >
                            Clear Date
                        </button>

                    )}

                    <input
                        id="datePicker"
                        type="date"
                        className="hidden-date-input"
                        value={selectedDate}
                        onChange={(e) => {

                            setPage(0);

                            setSelectedDate(
                                e.target.value
                            );
                        }}
                    />

                </div>

                <button
                    className={`view-btn ${activeView === "all"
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
                    className={`view-btn ${activeView === "live"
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

                <Card
                    value={stats.green}
                    label="Green Transactions"
                    color="green"
                    active={selectedColor === "green"}
                    onClick={() => {

                        setPage(0);

                        setSelectedColor((prev) =>
                            prev === "green"
                                ? ""
                                : "green"
                        );
                    }}
                />

                <Card
                    value={stats.yellow}
                    label="Yellow Alerts"
                    color="yellow"
                    active={selectedColor === "yellow"}
                    onClick={() => {

                        setPage(0);

                        setSelectedColor((prev) =>
                            prev === "yellow"
                                ? ""
                                : "yellow"
                        );
                    }}
                />

                <Card
                    value={stats.orange}
                    label="Orange Alerts"
                    color="orange"
                    active={selectedColor === "orange"}
                    onClick={() => {

                        setPage(0);

                        setSelectedColor((prev) =>
                            prev === "orange"
                                ? ""
                                : "orange"
                        );
                    }}
                />

                <Card
                    value={stats.red}
                    label="Blocked Transactions"
                    color="red"
                    active={selectedColor === "red"}
                    onClick={() => {

                        setPage(0);

                        setSelectedColor((prev) =>
                            prev === "red"
                                ? ""
                                : "red"
                        );
                    }}
                />

            </div>

            {/* =========================
                    PAGINATION
                ========================= */}


            {/* =========================
                LOG SECTION
            ========================= */}

            <Transaction
                activeView={activeView}
                transactions={transactions}
                page={page}
                totalPages={totalPages}
                setPage={setPage}
            />

        </div>
    );
};

export default Dashboard;