import { Route, BrowserRouter as Router, Routes } from "react-router";

import AdminLayout from "./layouts/Admin/AdminLayout";
import UserLayout from "./layouts/User/UserLayout";

export default function App() {
    return (
        <Router>
            <Routes>
                <Route element={<UserLayout />}>
                    <Route path="/" element={<>Home</>} />
                </Route>

                <Route path="/admin" element={<AdminLayout />}>
                    <Route index element={<>Admin</>} />
                    <Route path="books" element={<>Books</>} />
                    <Route path="authors" element={<>Authors</>} />
                    <Route path="categories" element={<>Categories</>} />
                    <Route path="publishers" element={<>Publishers</>} />
                    <Route path="loans" element={<>Loans</>} />
                    <Route path="returns" element={<>Returns</>} />
                    <Route path="users" element={<>Users</>} />
                    <Route path="fines" element={<>Fines</>} />
                    <Route path="reports" element={<>Reports</>} />
                </Route>

                <Route path="*" element={<>404</>} />
            </Routes>
        </Router>
    );
}