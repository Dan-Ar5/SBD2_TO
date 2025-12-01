import { Link, useNavigate } from "react-router";
import Button from "@components/ui/button/Button";
import PageMeta from "@components/common/PageMeta";
import { ChevronLeftIcon } from "@icons/index";

export default function NotFound() {
    const navigate = useNavigate();

    return (
        <>
            <PageMeta
                title="404 No Encontrado | LibraryNova"
                description="La página que buscas no existe."
            />

            <div className="relative flex flex-col items-center justify-center min-h-screen p-6 overflow-hidden bg-white z-1 dark:bg-gray-900">
                <div className="mx-auto w-full max-w-[600px] text-center">
                    <div className="mx-auto mb-8 w-full max-w-[400px]">
                        <img
                            src="/images/error/404.svg"
                            alt="404 Error"
                            className="dark:hidden w-full"
                        />
                        <img
                            src="/images/error/404-dark.svg"
                            alt="404 Error"
                            className="hidden dark:block w-full"
                        />
                    </div>

                    <h1 className="mb-4 text-3xl font-bold text-gray-800 dark:text-white lg:text-4xl">
                        ¡Ups! Página no encontrada
                    </h1>

                    <p className="mb-8 text-base text-gray-500 dark:text-gray-400 sm:text-lg">
                        La página que estás buscando podría haber sido eliminada,
                        cambió de nombre o no está disponible temporalmente.
                    </p>

                    <div className="flex flex-col items-center justify-center gap-4 sm:flex-row">
                        <Button onClick={() => navigate(-1)} className="w-full sm:w-auto" variant="outline">
                            <ChevronLeftIcon className="mr-2 h-5 w-5" />
                            Regresar
                        </Button>

                        <Link to="/" className="w-full sm:w-auto">
                            <Button className="w-full">
                                Ir al Inicio
                            </Button>
                        </Link>
                    </div>
                </div>

                <div className="absolute top-0 left-0 w-full h-full -z-10 overflow-hidden">
                    <div className="absolute top-0 left-1/2 -translate-x-1/2 w-[1000px] h-[500px] bg-brand-500/10 blur-[100px] rounded-full opacity-50 pointer-events-none"></div>
                </div>
            </div>
        </>
    );
}