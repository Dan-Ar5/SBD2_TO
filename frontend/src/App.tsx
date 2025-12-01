import { Route, BrowserRouter as Router, Routes } from "react-router";
import { Toaster } from 'react-hot-toast';

import AdminLayout from "./layouts/Admin/AdminLayout";
import UserLayout from "./layouts/User/UserLayout";

import NotFound from "./components/error/NotFound";
import Unauthorized from "./components/error/Unauthorized";

import ProtectedRoute from "./components/auth/ProtectedRoute";

import SignUp from "./pages/AuthPages/SignUp";
import SignIn from "./pages/AuthPages/SignIn";
import Activate from "./pages/AuthPages/ActivatePage";
import ForgotPassword from "./pages/AuthPages/ForgotPassword";
import ResetPassword from "./pages/AuthPages/ResetPassword";
import UserProfiles from "./pages/UserProfiles";
import MyLoans from "./pages/MyLoans";
import AdminUsersPage from "./pages/AdminUsersPage";
import Catalog from "./pages/Catalog/Catalog";
import BookDetail from "./pages/BookDetail";


export default function App() {
    return (
        <Router>
            <Toaster />
            <Routes>
                {/* User Routes */}
                <Route element={<UserLayout />}>
                    <Route path="/" element={<>Home</>} />
                    <Route path="/profile" element={<UserProfiles />} />
                    <Route path="/catalog" element={<Catalog />} />
                    <Route path="/book/:id" element={<BookDetail />} />
                    <Route path="/my-loans" element={<MyLoans />} />
                </Route>

                {/* Admin Routes */}
                <Route element={<ProtectedRoute allowedRoles={["ADMIN"]} />}>
                    <Route path="/admin" element={<AdminLayout />}>
                        <Route index element={<>Admin</>} />
                        <Route path="books" element={<>Books</>} />
                        <Route path="authors" element={<>Authors</>} />
                        <Route path="categories" element={<>Categories</>} />
                        <Route path="publishers" element={<>Publishers</>} />
                        <Route path="loans" element={<>Loans</>} />
                        <Route path="returns" element={<>Returns</>} />
                        <Route path="users" element={<AdminUsersPage />} />
                        <Route path="fines" element={<>Fines</>} />
                        <Route path="reports" element={<>Reports</>} />
                    </Route>
                </Route>

                {/* Auth Routes */}
                <Route path="signin" element={<SignIn />} />
                <Route path="signup" element={<SignUp />} />
                <Route path="activate" element={<Activate />} />
                <Route path="forgot-password" element={<ForgotPassword />} />
                <Route path="reset-password" element={<ResetPassword />} />

                {/* 404 Route */}
                <Route path="*" element={<NotFound />} />
                {/* 403 Route */}
                <Route path="unauthorized" element={<Unauthorized />} />
            </Routes>
        </Router>
    );
}