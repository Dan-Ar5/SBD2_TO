import { useState, useEffect } from "react";
import { Link } from "react-router";
import { useAppDispatch, useAppSelector } from "../../hooks/reduxHooks";
import { requestPasswordReset, resetAuthState } from "../../store/slices/authSlice";
import { ChevronLeftIcon } from "../../icons";
import Label from "../form/Label";
import Input from "../form/input/InputField";
import Button from "../ui/button/Button";
import Alert from "../ui/alert/Alert";

export default function ForgotPasswordForm() {
    const dispatch = useAppDispatch();
    const { isLoading, success, message, error } = useAppSelector((state) => state.auth);
    const [email, setEmail] = useState("");

    useEffect(() => {
        dispatch(resetAuthState());
        return () => { dispatch(resetAuthState()); };
    }, [dispatch]);

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault();
        dispatch(requestPasswordReset({ email }));
    };

    return (
        <div className="flex flex-col flex-1 min-h-screen bg-gray-50 dark:bg-gray-900 justify-center items-center px-4">
            <div className="w-full max-w-md bg-white dark:bg-gray-800 p-8 rounded-2xl shadow-lg">
                <div className="mb-6 text-center">
                    <h1 className="text-2xl font-bold text-gray-800 dark:text-white">Recuperar Contraseña</h1>
                    <p className="text-gray-500 text-sm mt-2">
                        Ingresa tu correo y te enviaremos las instrucciones.
                    </p>
                </div>

                {success ? (
                    <div className="space-y-6">
                        <Alert
                            variant="success"
                            title="Correo Enviado"
                            message={message || "Si el correo existe, recibirás un enlace."}
                            showLink={false}
                        />
                        <Link to="/signin" className="block w-full text-center text-brand-500 font-medium hover:underline">
                            Volver al Login
                        </Link>
                    </div>
                ) : (
                    <form onSubmit={handleSubmit} className="space-y-6">
                        {error && <Alert variant="error" title="Error" message={error} />}

                        <div>
                            <Label>Email</Label>
                            <Input
                                type="email"
                                placeholder="ejemplo@correo.com"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                            />
                        </div>

                        <Button className="w-full" disabled={isLoading}>
                            {isLoading ? "Enviando..." : "Enviar enlace"}
                        </Button>

                        <div className="text-center">
                            <Link to="/signin" className="flex items-center justify-center gap-2 text-sm text-gray-500 hover:text-gray-700 dark:text-gray-400">
                                <ChevronLeftIcon className="w-4 h-4" />
                                Volver al inicio de sesión
                            </Link>
                        </div>
                    </form>
                )}
            </div>
        </div>
    );
}