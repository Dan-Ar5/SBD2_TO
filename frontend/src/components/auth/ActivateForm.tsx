import { useState, useEffect } from "react";
import { Link, useNavigate, useSearchParams } from "react-router";
import { useAppDispatch, useAppSelector } from "../../hooks/reduxHooks";
import { activateAccount, resendActivationEmail, resetAuthState } from "../../store/slices/authSlice";

import { CheckCircleIcon, EnvelopeIcon } from "../../icons";
import Input from "../form/input/InputField";
import Label from "../form/Label";
import { showSuccess, showError } from "../../utils/toastUtils";

export default function ActivateForm() {
    const [searchParams] = useSearchParams();
    const navigate = useNavigate();
    const dispatch = useAppDispatch();

    const token = searchParams.get("token");

    const [email, setEmail] = useState("");

    const { isLoading, error, success } = useAppSelector((state) => state.auth);

    useEffect(() => {
        dispatch(resetAuthState());
        return () => { dispatch(resetAuthState()); };
    }, [dispatch]);

    useEffect(() => {
        if (success) {
            if (token && !email) {
                setTimeout(() => navigate("/signin"), 3000);
            } else {
                showSuccess("Correo Enviado", "Si el correo existe, recibirás un nuevo enlace.");
                dispatch(resetAuthState());
            }
        }

        if (error) {
            showError("Error", error);
            dispatch(resetAuthState());
        }
    }, [success, error, navigate, dispatch, token, email]);


    const handleActivateClick = () => {
        if (token) {
            setEmail("");
            dispatch(activateAccount(token));
        }
    };

    const handleResendClick = (e: React.FormEvent) => {
        e.preventDefault();
        if (!email) return showError("Error", "Por favor ingresa tu correo");

        dispatch(resendActivationEmail(email));
    };

    if (success && token && !email) {
        return (
            <div className="flex items-center justify-center min-h-screen bg-gray-50 dark:bg-gray-900 px-4">
                <div className="w-full max-w-md p-8 bg-white rounded-2xl shadow-lg dark:bg-gray-800 text-center animate-in fade-in zoom-in">
                    <div className="w-16 h-16 bg-success-100 text-success-500 rounded-full flex items-center justify-center mx-auto mb-4 dark:bg-success-500/20">
                        <CheckCircleIcon className="w-10 h-10" />
                    </div>
                    <h2 className="text-2xl font-bold text-gray-800 dark:text-white mb-2">¡Cuenta Activada!</h2>
                    <p className="text-gray-600 dark:text-gray-300 mb-6">
                        Ya puedes acceder a la plataforma. Redirigiendo...
                    </p>
                    <Link to="/signin" className="px-6 py-2.5 bg-brand-500 text-white rounded-lg hover:bg-brand-600 transition shadow-theme-xs">
                        Ir al Login ahora
                    </Link>
                </div>
            </div>
        );
    }

    return (
        <div className="flex items-center justify-center min-h-screen bg-gray-50 dark:bg-gray-900 px-4 py-12">
            <div className="w-full max-w-lg space-y-8">

                {token && (
                    <div className="p-6 bg-white rounded-2xl shadow-theme-lg dark:bg-gray-800 text-center">
                        <h1 className="text-2xl font-bold text-gray-800 dark:text-white mb-2">
                            Activar Cuenta
                        </h1>
                        <p className="text-gray-500 dark:text-gray-400 text-sm mb-6">
                            Haz clic en el botón para confirmar tu correo electrónico.
                        </p>

                        <button
                            onClick={handleActivateClick}
                            disabled={isLoading}
                            className={`w-full py-3 px-4 bg-brand-500 hover:bg-brand-600 text-white text-center font-medium rounded-lg transition shadow-theme-xs flex items-center justify-center gap-2 ${isLoading ? "opacity-70 cursor-not-allowed" : ""
                                }`}
                        >
                            {isLoading && !email ? (
                                <div className="animate-spin rounded-full h-5 w-5 border-2 border-white border-t-transparent" />
                            ) : (
                                <CheckCircleIcon className="w-5 h-5" />
                            )}
                            {isLoading && !email ? "Activando..." : "Activar mi Cuenta"}
                        </button>
                    </div>
                )}

                {token && (
                    <div className="relative flex items-center py-2">
                        <div className="flex-grow border-t border-gray-300 dark:border-gray-700"></div>
                        <span className="flex-shrink-0 mx-4 text-gray-400 text-sm">O si tienes problemas</span>
                        <div className="flex-grow border-t border-gray-300 dark:border-gray-700"></div>
                    </div>
                )}

                <div className="p-6 bg-white rounded-2xl shadow-theme-lg dark:bg-gray-800">
                    <div className="text-center mb-5">
                        <h2 className="text-lg font-semibold text-gray-800 dark:text-white">
                            ¿Enlace expirado o no recibido?
                        </h2>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                            Ingresa tu correo para recibir un nuevo enlace de activación.
                        </p>
                    </div>

                    <form onSubmit={handleResendClick} className="space-y-4">
                        <div>
                            <Label>Correo Electrónico</Label>
                            <div className="relative">
                                <Input
                                    type="email"
                                    placeholder="ejemplo@correo.com"
                                    value={email}
                                    onChange={(e) => setEmail(e.target.value)}
                                    className="pl-10"
                                />
                                <span className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-500">
                                    <EnvelopeIcon className="w-5 h-5" />
                                </span>
                            </div>
                        </div>

                        <button
                            type="submit"
                            disabled={isLoading}
                            className={`w-full py-2.5 px-4 bg-white border border-gray-300 text-gray-700 hover:bg-gray-50 dark:bg-gray-700 dark:border-gray-600 dark:text-gray-200 dark:hover:bg-gray-600 font-medium rounded-lg transition flex items-center justify-center gap-2 ${isLoading ? "opacity-70 cursor-not-allowed" : ""
                                }`}
                        >
                            {isLoading && email ? (
                                <div className="animate-spin rounded-full h-4 w-4 border-2 border-gray-600 border-t-transparent dark:border-gray-300" />
                            ) : null}
                            {isLoading && email ? "Enviando..." : "Reenviar enlace de activación"}
                        </button>
                    </form>

                    <div className="mt-6 text-center">
                        <Link to="/signin" className="text-sm text-brand-500 hover:underline">
                            Volver al Inicio de Sesión
                        </Link>
                    </div>
                </div>

            </div>
        </div>
    );
}