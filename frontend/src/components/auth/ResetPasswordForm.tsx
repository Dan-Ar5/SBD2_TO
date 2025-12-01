import { useState, useEffect } from "react";
import { Link, useNavigate, useSearchParams } from "react-router";
import { useAppDispatch, useAppSelector } from "../../hooks/reduxHooks";
import { confirmPasswordReset, resetAuthState } from "../../store/slices/authSlice";
import { EyeCloseIcon, EyeIcon, LockIcon } from "../../icons";
import Label from "../form/Label";
import Input from "../form/input/InputField";
import Button from "../ui/button/Button";
import Alert from "../ui/alert/Alert";
import { showSuccess, showError, showWarning } from "../../utils/toastUtils";

export default function ResetPasswordForm() {
    const [searchParams] = useSearchParams();
    const token = searchParams.get("token");
    const navigate = useNavigate();
    const dispatch = useAppDispatch();

    const { isLoading, success, error } = useAppSelector((state) => state.auth);

    const [showPass, setShowPass] = useState(false);
    const [showConfirmPass, setShowConfirmPass] = useState(false);

    const [passwords, setPasswords] = useState({
        new_password: "",
        confirm_new_password: ""
    });

    useEffect(() => {
        dispatch(resetAuthState());
        return () => { dispatch(resetAuthState()); };
    }, [dispatch]);

    useEffect(() => {
        if (success) {
            showSuccess("Contraseña Restablecida", "Tu contraseña ha sido actualizada correctamente.");
            navigate("/signin");
        }
        if (error) {
            showError("Error", error);
        }
    }, [success, error, navigate]);

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault();

        if (!token) return showError("Error", "Token de seguridad no encontrado.");

        if (passwords.new_password.length < 8) {
            return showWarning("Contraseña débil", "La contraseña debe tener al menos 8 caracteres.");
        }

        if (passwords.new_password !== passwords.confirm_new_password) {
            return showError("Error", "Las contraseñas no coinciden.");
        }

        dispatch(confirmPasswordReset({
            token,
            new_password: passwords.new_password,
            confirm_new_password: passwords.confirm_new_password
        }));
    };

    if (!token) {
        return (
            <div className="flex flex-col items-center justify-center min-h-screen bg-gray-50 dark:bg-gray-900 px-4">
                <div className="w-full max-w-md">
                    <Alert variant="error" title="Enlace inválido" message="El enlace de recuperación es inválido o no contiene un token." />
                    <Link to="/forgot-password" className="block text-center mt-4 text-brand-500 hover:underline">
                        Solicitar nuevo enlace
                    </Link>
                </div>
            </div>
        );
    }

    return (
        <div className="flex flex-col flex-1 min-h-screen bg-gray-50 dark:bg-gray-900 justify-center items-center px-4">
            <div className="w-full max-w-md bg-white dark:bg-gray-800 p-8 rounded-2xl shadow-theme-lg">
                <div className="text-center mb-8">
                    <div className="w-12 h-12 bg-brand-50 text-brand-500 rounded-full flex items-center justify-center mx-auto mb-4 dark:bg-brand-500/20">
                        <LockIcon className="size-6" />
                    </div>
                    <h1 className="text-2xl font-bold text-gray-800 dark:text-white">Nueva Contraseña</h1>
                    <p className="text-gray-500 text-sm mt-2 dark:text-gray-400">
                        Crea una contraseña nueva y segura para tu cuenta.
                    </p>
                </div>

                <form onSubmit={handleSubmit} className="space-y-5">
                    <div>
                        <Label>Nueva Contraseña <span className="text-error-500">*</span></Label>
                        <div className="relative">
                            <Input
                                type={showPass ? "text" : "password"}
                                placeholder="Mínimo 8 caracteres"
                                value={passwords.new_password}
                                onChange={(e) => setPasswords({ ...passwords, new_password: e.target.value })}
                            />
                            <button type="button" onClick={() => setShowPass(!showPass)} className="absolute right-4 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600">
                                {showPass ? <EyeIcon className="fill-gray-500 dark:fill-gray-400 size-5" /> : <EyeCloseIcon className="fill-gray-500 dark:fill-gray-400 size-5" />}
                            </button>
                        </div>
                    </div>

                    <div>
                        <Label>Confirmar Contraseña <span className="text-error-500">*</span></Label>
                        <div className="relative">
                            <Input
                                type={showConfirmPass ? "text" : "password"}
                                placeholder="Repite la contraseña"
                                value={passwords.confirm_new_password}
                                onChange={(e) => setPasswords({ ...passwords, confirm_new_password: e.target.value })}
                            />
                            <button type="button" onClick={() => setShowConfirmPass(!showConfirmPass)} className="absolute right-4 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600">
                                {showConfirmPass ? <EyeIcon className="fill-gray-500 dark:fill-gray-400 size-5" /> : <EyeCloseIcon className="fill-gray-500 dark:fill-gray-400 size-5" />}
                            </button>
                        </div>
                    </div>

                    <Button className="w-full mt-4" disabled={isLoading}>
                        {isLoading ? "Restableciendo..." : "Cambiar Contraseña"}
                    </Button>
                </form>
            </div>
        </div>
    );
}