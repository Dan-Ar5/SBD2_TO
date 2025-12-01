import { Link, useLocation } from "react-router";
import { useSidebar } from "../../context/SidebarContext";
import { GridIcon, CloseIcon } from "../../icons";
import { userNavItems } from "../../layouts/common/menuData";

const AppUserSidebar: React.FC = () => {
    const { isMobileOpen, toggleMobileSidebar } = useSidebar();
    const location = useLocation();

    const isAuthenticated = false;
    const userRole = 'admin';

    const visibleNavItems = userNavItems.filter(item => {
        return !(item.requiresAuth && !isAuthenticated)
    });

    const renderMenuItems = () => (
        <ul className="flex flex-col gap-4">
            {visibleNavItems.map((nav) => (
                <li key={nav.name}>
                    <Link
                        to={nav.path || "#"}
                        onClick={() => toggleMobileSidebar()}
                        className={`menu-item group ${location.pathname === nav.path ? "menu-item-active" : "menu-item-inactive"
                            }`}
                    >
                        <span className="menu-item-icon-size">{nav.icon}</span>
                        <span className="menu-item-text">{nav.name}</span>
                    </Link>
                </li>
            ))}
            {isAuthenticated && userRole === 'admin' && (
                <>
                    <div className="my-2 border-t border-gray-100 dark:border-gray-800"></div>
                    <li>
                        <Link
                            to="/admin"
                            className="menu-item group menu-item-inactive text-brand-500 dark:text-brand-400"
                        >
                            <span className="menu-item-icon-size">
                                <GridIcon />
                            </span>
                            <span className="menu-item-text">Ir al Panel Administrador</span>
                        </Link>
                    </li>
                </>
            )}
        </ul>
    );

    return (
        <aside
            className={`fixed top-0 left-0 z-50 h-screen w-[290px] bg-white dark:bg-gray-900 dark:border-gray-800 border-r border-gray-200 transition-transform duration-300 ease-in-out 
            ${isMobileOpen ? "translate-x-0" : "-translate-x-full"}
            lg:hidden`}
        >
            <div className="flex items-center justify-between px-6 py-8">
                <Link to="/">
                    <img src="/images/logo/logo.svg" alt="Logo" className="dark:hidden" width={150} />
                    <img src="/images/logo/logo-dark.svg" alt="Logo" className="hidden dark:block" width={150} />
                </Link>
                <button onClick={toggleMobileSidebar} className="text-gray-500 lg:hidden">
                    <CloseIcon className="w-6 h-6" />
                </button>
            </div>

            <div className="px-6 pb-6 overflow-y-auto custom-scrollbar">
                <nav>
                    {renderMenuItems()}
                </nav>
            </div>
        </aside>
    );
};

export default AppUserSidebar;