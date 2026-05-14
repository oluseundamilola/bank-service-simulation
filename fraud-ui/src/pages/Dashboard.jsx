import React, { useEffect, useState } from "react";
import "./Dashboard.css";

const Dashboard = () => {
  const [transactions, setTransactions] = useState([]);

  const [stats, setStats] = useState({
    green: 0,
    yellow: 0,
    orange: 0,
    red: 0,
  });

  useEffect(() => {
    const eventSource = new EventSource(
      "http://localhost:8070/api/fraud/live-transactions"
    );

    eventSource.addEventListener("transaction", (event) => {
      const tx = JSON.parse(event.data);

      // normalize backend DTO → UI format
      const formattedTx = {
        id: tx.transactionReference,
        ref: tx.transactionReference,
        account: tx.fromAccount,
        amount: `₦${tx.amount}`,
        color: tx.color,
        reason: tx.reason || "No reason",
        time: new Date(tx.createdAt).toLocaleTimeString(),
      };

      // add new transaction on top
      setTransactions((prev) => [formattedTx, ...prev]);

      // update stats
      setStats((prev) => {
        const color = (tx.color || "GREEN").toLowerCase();

        return {
          ...prev,
          [color]: (prev[color] || 0) + 1,
        };
      });
    });

    eventSource.onerror = (err) => {
      console.error("SSE connection error:", err);
      eventSource.close();
    };

    return () => {
      eventSource.close();
    };
  }, []);

  return (
    <div className="dashboard-container">

      {/* HEADER */}
      <div className="dashboard-header">
        <h1>Fraud Engine Dashboard</h1>
        <p>Real-time fraud monitoring system</p>
      </div>

      {/* STATS */}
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

      {/* LIVE STREAM */}
      <div className="logs-section">

        <div className="logs-header">
          <h2>Live Transaction Stream</h2>
        </div>

        <div className="logs-container">

          {transactions.map((tx) => (
            <div className="log-row" key={tx.id}>

              <div className="log-left">
                <span className="transaction-ref">{tx.ref}</span>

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
                  className={`status-badge ${tx.color.toLowerCase()}`}
                >
                  {tx.color}
                </span>

                <span className="transaction-time">
                  {tx.time}
                </span>

              </div>

            </div>
          ))}

        </div>
      </div>
    </div>
  );
};

export default Dashboard;