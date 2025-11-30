import {
    GridIcon,
    BoxCubeIcon,
    UserCircleIcon,
    TaskIcon,
    PieChartIcon,
    PlugInIcon,
} from "../../icons";

export type NavItem = {
    name: string;
    path?: string;
    icon: React.ReactNode;
    requiresAuth?: boolean;
    subItems?: { name: string; path: string; }[];
}

export const userNavItems: NavItem[] = [
    {
        name: "Inicio",
        path: "/",
        icon: <GridIcon />,
        requiresAuth: false
    },
    {
        name: "Mis Préstamos",
        path: "/my-loans",
        icon: <BoxCubeIcon />,
        requiresAuth: true
    },
    {
        name: "Catálogo",
        path: "/catalog",
        icon: <BoxCubeIcon />,
        requiresAuth: false
    },
];

export const adminNavItems: NavItem[] = [
    {
        icon: <GridIcon />,
        name: "Dashboard",
        path: "/admin",
    },
    {
        name: "Catálogo",
        icon: <BoxCubeIcon />,
        subItems: [
            { name: "Libros", path: "books" },
            { name: "Autores", path: "authors" },
            { name: "Categorías", path: "categories" },
            { name: "Editoriales", path: "publishers" },
        ],
    },
    {
        name: "Circulación",
        icon: <TaskIcon />,
        subItems: [
            { name: "Préstamos", path: "loans" },
            { name: "Devoluciones", path: "returns" },
            { name: "Sanciones", path: "fines" },
        ],
    },
    {
        name: "Usuarios",
        icon: <UserCircleIcon />,
        path: "users",
    },
    {
        name: "Reportes",
        icon: <PieChartIcon />,
        path: "reports",
        // subItems: [
        //     { name: "Más Prestados", path: "reports/top-books" },
        //     { name: "Actividad Mensual", path: "reports/monthly" },
        // ],
    },
];

export const othersItems: NavItem[] = [
    {
        name: "Configuración",
        icon: <PlugInIcon />,
        subItems: [
            { name: "General", path: "settings/general" },
            { name: "Reglas de Préstamo", path: "settings/rules" },
            { name: "Notificaciones", path: "settings/notifications" },
        ],
    },
    {
        name: "Cuenta",
        icon: <UserCircleIcon />,
        subItems: [
            { name: "Mi Perfil", path: "profile" },
            { name: "Cambiar Contraseña", path: "profile/security" },
        ],
    },
];