import React from "react";
import { Link, useLocation } from "react-router";
import { ThemeToggleButton } from "@components/common/ThemeToggleButton";
import NotificationDropdown from "@components/header/NotificationDropdown";
import UserDropdown from "@components/header/UserDropdown";
import { useSidebar } from "../../context/SidebarContext";
import { GridIcon } from "../../icons";
import { userNavItems } from "../../layouts/common/menuData";
import { useAppSelector } from "../../hooks/reduxHooks";

const AppUserHeader: React.FC = () => {
    const { toggleMobileSidebar } = useSidebar();
    const location = useLocation();

    const { user } = useAppSelector((state) => state.auth);
    const { isAuthenticated } = useAppSelector((state) => state.auth);
    const role = user?.role;

    const visibleNavItems = userNavItems.filter(item => {
        return !(item.requiresAuth && !isAuthenticated)
    });

    return (
        <header className="sticky top-0 z-40 flex w-full bg-white border-b border-gray-200 dark:border-gray-800 dark:bg-gray-900 transition-colors">
            <div className="flex flex-grow items-center justify-between px-4 py-3 shadow-md md:px-6 2xl:px-11">

                <div className="flex items-center gap-4">
                    <button
                        onClick={toggleMobileSidebar}
                        className="items-center justify-center w-10 h-10 text-gray-500 border-gray-200 rounded-lg z-99999 dark:border-gray-800 lg:flex dark:text-gray-400 lg:h-11 lg:w-11 lg:border lg:hidden"
                    >
                        <svg
                            width="16"
                            height="12"
                            viewBox="0 0 16 12"
                            fill="none"
                            xmlns="http://www.w3.org/2000/svg"
                        >
                            <path
                                fillRule="evenodd"
                                clipRule="evenodd"
                                d="M0.583252 1C0.583252 0.585788 0.919038 0.25 1.33325 0.25H14.6666C15.0808 0.25 15.4166 0.585786 15.4166 1C15.4166 1.41421 15.0808 1.75 14.6666 1.75L1.33325 1.75C0.919038 1.75 0.583252 1.41422 0.583252 1ZM0.583252 11C0.583252 10.5858 0.919038 10.25 1.33325 10.25L14.6666 10.25C15.0808 10.25 15.4166 10.5858 15.4166 11C15.4166 11.4142 15.0808 11.75 14.6666 11.75L1.33325 11.75C0.919038 11.75 0.583252 11.4142 0.583252 11ZM1.33325 5.25C0.919038 5.25 0.583252 5.58579 0.583252 6C0.583252 6.41421 0.919038 6.75 1.33325 6.75L7.99992 6.75C8.41413 6.75 8.74992 6.41421 8.74992 6C8.74992 5.58579 8.41413 5.25 7.99992 5.25L1.33325 5.25Z"
                                fill="currentColor"
                            />
                        </svg>
                    </button>

                    <Link to="/" className="flex items-center gap-2">
                        <img src="/images/logo/logo-icon.svg" alt="Logo" className="w-8 h-8" />
                        <span className="text-xl font-bold text-gray-800 dark:text-white hidden sm:block">LibraryNova</span>
                    </Link>

                    <nav className="hidden lg:flex items-center gap-6 ml-6">
                        {visibleNavItems.map((item) => (
                            <Link
                                key={item.name}
                                to={item.path || "#"}
                                className={`text-sm font-medium transition-colors hover:text-brand-500
                                    ${location.pathname === item.path
                                        ? "text-brand-500"
                                        : "text-gray-600 dark:text-gray-300"
                                    }`}
                            >
                                {item.name}
                            </Link>
                        ))}
                    </nav>
                </div>

                <div className="flex items-center gap-3 2xsm:gap-4">
                    {isAuthenticated && role === 'ADMIN' && (
                        <Link
                            to="/admin"
                            className="hidden sm:flex items-center gap-2 px-3 py-1.5 text-xs font-medium text-brand-500 bg-brand-50 rounded-lg border border-brand-100 hover:bg-brand-100 dark:bg-brand-500/15 dark:text-brand-400 dark:border-brand-500/20 dark:hover:bg-brand-500/25 transition-all"
                        >
                            <GridIcon className="w-4 h-4" />
                            Panel de Administrador
                        </Link>
                    )}

                    <ThemeToggleButton />

                    {isAuthenticated ? (
                        <>
                            <NotificationDropdown />
                            <UserDropdown />
                        </>
                    ) : (
                        <div className="flex items-center gap-2 sm:gap-4">
                            <Link
                                to="/signin"
                                className="hidden sm:block text-sm font-medium text-gray-700 hover:text-brand-500 dark:text-gray-300 dark:hover:text-brand-400 transition-colors"
                            >
                                Iniciar Sesión
                            </Link>

                            <Link
                                to="/signup"
                                className="px-4 py-2 text-sm font-medium text-white bg-brand-500 rounded-lg hover:bg-brand-600 transition-colors shadow-theme-xs"
                            >
                                Registrarse
                            </Link>
                        </div>
                    )}
                </div>
            </div>
        </header>
    );
};

export default AppUserHeader;