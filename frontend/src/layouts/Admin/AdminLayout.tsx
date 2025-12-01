import { SidebarProvider, useSidebar } from "../../context/SidebarContext";
import { Outlet } from "react-router";
import Backdrop from "../common/Backdrop";
import AppAdminHeader from "./AppAdminHeader";
import AppAdminSidebar from "./AppAdminSidebar";
import Footer from "@components/footer/Footer";

const LayoutContent: React.FC = () => {
    const { isExpanded, isHovered, isMobileOpen } = useSidebar();

    return (
        <>
            <div className="min-h-screen xl:flex">
                <div>
                    <AppAdminSidebar />
                    <Backdrop />
                </div>
                <div
                    className={`flex-1 transition-all duration-300 ease-in-out ${isExpanded || isHovered ? "lg:ml-[290px]" : "lg:ml-[90px]"
                        } ${isMobileOpen ? "ml-0" : ""}`}
                >
                    <AppAdminHeader />
                    <div className="p-4 mx-auto max-w-screen-2xl md:p-6">
                        <Outlet />
                    </div>
                </div>
            </div>
            <Footer />
        </>
    );
};

const AdminLayout: React.FC = () => {
    return (
        <SidebarProvider>
            <LayoutContent />
        </SidebarProvider>
    );
};

export default AdminLayout;
