import { Routes, Route } from "react-router-dom";

import Dashboard from "./pages/Dashboard";
import UserTransactions from "./pages/UserTransactions";

function App() {

    return (

        <Routes>

            {/* MAIN DASHBOARD */}
            <Route
                path="/"
                element={<Dashboard />}
            />

            {/* USER TRANSACTION PAGE */}
            <Route
                path="/user/transactions/:accountNumber"
                element={<UserTransactions />}
            />

        </Routes>
    );
}

export default App;