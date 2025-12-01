import { Link } from "react-router";
import Button from "@components/ui/button/Button";
import PageMeta from "@components/common/PageMeta";
import { LockIcon } from "@icons/index";

export default function Unauthorized() {
    return (
        <>
            <PageMeta
                title="Acceso Denegado | LibraryNova"
                description="No tienes permisos para ver esta página."
            />

            <div className="flex flex-col items-center justify-center min-h-screen px-6 bg-gray-50 dark:bg-gray-900">
                <div className="w-full max-w-md p-8 text-center bg-white rounded-2xl shadow-theme-lg dark:bg-gray-800 animate-in fade-in zoom-in duration-300">

                    <div className="relative w-20 h-20 mx-auto mb-6 bg-error-50 rounded-full flex items-center justify-center dark:bg-error-500/10">
                        <LockIcon className="w-10 h-10 text-error-500" />
                        <div className="absolute top-0 right-0 -mr-2 -mt-2 w-6 h-6 bg-white dark:bg-gray-800 rounded-full flex items-center justify-center border border-gray-100 dark:border-gray-700 shadow-sm">
                            <span className="text-error-500 font-bold text-xs">!</span>
                        </div>
                    </div>

                    <h1 className="mb-3 text-2xl font-bold text-gray-800 dark:text-white">
                        Acceso Restringido
                    </h1>

                    <p className="mb-8 text-gray-500 dark:text-gray-400">
                        Lo sentimos, no tienes los permisos necesarios para acceder a esta sección.
                    </p>

                    <div className="space-y-3">
                        <Link to="/" className="block w-full">
                            <Button className="w-full justify-center">
                                Volver al Inicio
                            </Button>
                        </Link>

                        <Link
                            to="/signin"
                            className="block w-full text-sm text-gray-500 hover:text-gray-700 dark:text-gray-400 dark:hover:text-gray-200 transition-colors"
                        >
                            ¿Cambiar de cuenta? Iniciar Sesión
                        </Link>
                    </div>
                </div>

                <p className="mt-8 text-sm text-gray-400">
                    Código de error: 403 Forbidden
                </p>
            </div>
        </>
    );
}