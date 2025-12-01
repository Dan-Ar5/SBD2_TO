import { useState, useEffect } from "react";
import { Link, useNavigate } from "react-router";
import { useAppDispatch, useAppSelector } from "../../hooks/reduxHooks";
import { loginUser, resetAuthState } from "../../store/slices/authSlice";

import { ChevronLeftIcon, EyeCloseIcon, EyeIcon } from "../../icons";
import Label from "../form/Label";
import Input from "../form/input/InputField";
import Checkbox from "../form/input/Checkbox";
import Button from "../ui/button/Button";
import { showSuccess, showError } from "../../utils/toastUtils";

export default function SignInForm() {
    const dispatch = useAppDispatch();
    const navigate = useNavigate();

    const { isLoading, error, isAuthenticated, user } = useAppSelector((state) => state.auth);

    const [showPassword, setShowPassword] = useState(false);
    const [isChecked, setIsChecked] = useState(false);

    const [formData, setFormData] = useState({
        email: "",
        password: ""
    });

    useEffect(() => {
        return () => { dispatch(resetAuthState()); };
    }, [dispatch]);

    useEffect(() => {
        if (isAuthenticated && user) {
            showSuccess("Bienvenido", `Hola de nuevo, ${user.first_name}`);
            navigate("/");
        }

        if (error) {
            showError("Error de Inicio de Sesión", error);
            dispatch(resetAuthState());
        }
    }, [isAuthenticated, user, error, navigate, dispatch]);

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault();
        if (!formData.email || !formData.password) {
            return showError("Campos vacíos", "Por favor ingresa correo y contraseña");
        }
        dispatch(loginUser(formData));
    };

    return (
        <div className="flex flex-col flex-1">
            <div className="w-full max-w-md pt-10 mx-auto">
                <Link to="/" className="inline-flex items-center text-sm text-gray-500 hover:text-gray-700 dark:text-gray-400 dark:hover:text-gray-300">
                    <ChevronLeftIcon className="size-5" />
                    Regresar al inicio
                </Link>
            </div>
            <div className="flex flex-col justify-center flex-1 w-full max-w-md mx-auto">
                <div>
                    <div className="mb-5 sm:mb-8">
                        <h1 className="mb-2 font-semibold text-gray-800 text-title-sm dark:text-white/90 sm:text-title-md">
                            Iniciar sesión
                        </h1>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                            Ingrese su correo y contraseña para iniciar sesión
                        </p>
                    </div>
                    <div>
                        <form onSubmit={handleSubmit}>
                            <div className="space-y-6">
                                <div>
                                    <Label>Email <span className="text-error-500">*</span></Label>
                                    <Input
                                        type="email"
                                        name="email"
                                        value={formData.email}
                                        onChange={handleChange}
                                        placeholder="info@gmail.com"
                                    />
                                </div>
                                <div>
                                    <Label>Contraseña <span className="text-error-500">*</span></Label>
                                    <div className="relative">
                                        <Input
                                            type={showPassword ? "text" : "password"}
                                            name="password"
                                            value={formData.password}
                                            onChange={handleChange}
                                            placeholder="Ingrese su contraseña"
                                        />
                                        <span onClick={() => setShowPassword(!showPassword)} className="absolute z-30 -translate-y-1/2 cursor-pointer right-4 top-1/2">
                                            {showPassword ? <EyeIcon className="fill-gray-500 dark:fill-gray-400 size-5" /> : <EyeCloseIcon className="fill-gray-500 dark:fill-gray-400 size-5" />}
                                        </span>
                                    </div>
                                </div>
                                <div className="flex items-center justify-between">
                                    <div className="flex items-center gap-3">
                                        <Checkbox checked={isChecked} onChange={setIsChecked} />
                                        <span className="block font-normal text-gray-700 text-theme-sm dark:text-gray-400">
                                            Mantenerme conectado
                                        </span>
                                    </div>
                                    <Link to="/forgot-password" className="text-sm text-brand-500 hover:text-brand-600 dark:text-brand-400">
                                        ¿Olvidó su contraseña?
                                    </Link>
                                </div>
                                <div>
                                    <Button className="w-full" size="sm" disabled={isLoading}>
                                        {isLoading ? "Iniciando..." : "Iniciar sesión"}
                                    </Button>
                                </div>
                            </div>
                        </form>

                        <div className="mt-5">
                            <p className="text-sm font-normal text-center text-gray-700 dark:text-gray-400 sm:text-start">
                                ¿No tiene una cuenta?{" "}
                                <Link to="/signup" className="text-brand-500 hover:text-brand-600 dark:text-brand-400">
                                    Registrate
                                </Link>
                            </p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}