import { useState, useEffect } from "react";
import { Link } from "react-router";
import { useAppDispatch, useAppSelector } from "../../hooks/reduxHooks";
import { registerUser, resetAuthState } from "../../store/slices/authSlice";

import { ChevronLeftIcon, EyeCloseIcon, EyeIcon } from "../../icons";
import Label from "../form/Label";
import Input from "../form/input/InputField";
import Checkbox from "../form/input/Checkbox";
import { showSuccess, showError, showWarning } from "../../utils/toastUtils";

export default function SignUpForm() {
    const dispatch = useAppDispatch();

    const { isLoading, error, success } = useAppSelector((state) => state.auth);

    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);
    const [isChecked, setIsChecked] = useState(false);
    const [isChecked2, setIsChecked2] = useState(false);

    const initialFormState = {
        first_name: "",
        last_name: "",
        dni: "",
        email: "",
        password: "",
        confirm_password: "",
        accepted_terms: false,
        email_recommendations: false
    };

    const [formData, setFormData] = useState(initialFormState);

    useEffect(() => {
        if (success) {
            showSuccess(
                "¡Registro Exitoso!",
                "Cuenta creada. Revisa tu correo para activar la cuenta."
            );
            setFormData(initialFormState);
            setIsChecked(false);
            setIsChecked2(false);

            dispatch(resetAuthState());
        }

        if (error) {
            showError("Error de Registro", error || "Ocurrió un error inesperado");
            dispatch(resetAuthState());
        }
    }, [success, error, dispatch]);

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        setFormData((prev) => ({ ...prev, [name]: value }));
    };

    const handleDniChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const value = e.target.value;
        if (value === "" || /^\d+$/.test(value)) {
            if (value.length <= 8) {
                setFormData((prev) => ({ ...prev, dni: value }));
            }
        }
    };

    const handleSubmit = (e: React.FormEvent) => {
        e.preventDefault();

        if (!isChecked) {
            return showWarning("Atención", "Debes aceptar los términos y condiciones");
        }
        if (formData.password !== formData.confirm_password) {
            return showError("Error", "Las contraseñas no coinciden");
        }
        if (formData.dni.length !== 8) {
            return showWarning("DNI Inválido", "El DNI debe tener 8 dígitos");
        }

        dispatch(registerUser({
            first_name: formData.first_name,
            last_name: formData.last_name,
            dni: formData.dni,
            email: formData.email,
            password: formData.password,
            confirm_password: formData.confirm_password,
            accepted_terms: isChecked,
            email_recommendations: isChecked2
        }));
    };

    return (
        <div className="flex flex-col flex-1 w-full overflow-y-auto lg:w-1/2 no-scrollbar">
            <div className="w-full max-w-md mx-auto mb-5 sm:pt-10">
                <Link
                    to="/"
                    className="inline-flex items-center text-sm text-gray-500 transition-colors hover:text-gray-700 dark:text-gray-400 dark:hover:text-gray-300"
                >
                    <ChevronLeftIcon className="size-5" />
                    Regresar al inicio
                </Link>
            </div>
            <div className="flex flex-col justify-center flex-1 w-full max-w-md mx-auto">
                <div>
                    <div className="mb-5 sm:mb-8">
                        <h1 className="mb-2 font-semibold text-gray-800 text-title-sm dark:text-white/90 sm:text-title-md">
                            Registro
                        </h1>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                            Ingrese su correo electrónico y contraseña para registrarse!
                        </p>
                    </div>
                    <div>
                        <form onSubmit={handleSubmit}>
                            <div className="space-y-5">
                                <div className="grid grid-cols-1 gap-5 sm:grid-cols-2">
                                    {/* Nombre */}
                                    <div className="sm:col-span-1">
                                        <Label>
                                            Nombre<span className="text-error-500">*</span>
                                        </Label>
                                        <Input
                                            type="text"
                                            id="first_name"
                                            name="first_name"
                                            value={formData.first_name}
                                            onChange={handleChange}
                                            placeholder="Ingrese su nombre"
                                        />
                                    </div>
                                    {/* Apellido */}
                                    <div className="sm:col-span-1">
                                        <Label>
                                            Apellido<span className="text-error-500">*</span>
                                        </Label>
                                        <Input
                                            type="text"
                                            id="last_name"
                                            name="last_name"
                                            value={formData.last_name}
                                            onChange={handleChange}
                                            placeholder="Ingrese su apellido"
                                        />
                                    </div>
                                </div>

                                {/* DNI */}
                                <div>
                                    <Label>
                                        DNI<span className="text-error-500">*</span>
                                    </Label>
                                    <Input
                                        type="text"
                                        id="dni"
                                        name="dni"
                                        value={formData.dni}
                                        onChange={handleDniChange}
                                        placeholder="Ingrese su DNI"
                                        hint={formData.dni.length > 0 && formData.dni.length < 8 ? "Debe tener 8 dígitos" : ""}
                                    />
                                </div>

                                {/* Email */}
                                <div>
                                    <Label>
                                        Email<span className="text-error-500">*</span>
                                    </Label>
                                    <Input
                                        type="email"
                                        id="email"
                                        name="email"
                                        value={formData.email}
                                        onChange={handleChange}
                                        placeholder="Ingrese su correo electrónico"
                                    />
                                </div>

                                {/* Contraseña */}
                                <div>
                                    <Label>
                                        Contraseña<span className="text-error-500">*</span>
                                    </Label>
                                    <div className="relative">
                                        <Input
                                            id="password"
                                            name="password"
                                            placeholder="Ingrese su contraseña"
                                            type={showPassword ? "text" : "password"}
                                            value={formData.password}
                                            onChange={handleChange}
                                        />
                                        <span
                                            onClick={() => setShowPassword(!showPassword)}
                                            className="absolute z-30 -translate-y-1/2 cursor-pointer right-4 top-1/2"
                                        >
                                            {showPassword ? (
                                                <EyeCloseIcon className="fill-gray-500 dark:fill-gray-400 size-5" />
                                            ) : (
                                                <EyeIcon className="fill-gray-500 dark:fill-gray-400 size-5" />
                                            )}
                                        </span>
                                    </div>
                                </div>

                                {/* Confirmar Contraseña */}
                                <div>
                                    <Label>
                                        Confirmar Contraseña<span className="text-error-500">*</span>
                                    </Label>
                                    <div className="relative">
                                        <Input
                                            id="confirm_password"
                                            name="confirm_password"
                                            placeholder="Repita su contraseña"
                                            type={showConfirmPassword ? "text" : "password"}
                                            value={formData.confirm_password}
                                            onChange={handleChange}
                                        />
                                        <span
                                            onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                                            className="absolute z-30 -translate-y-1/2 cursor-pointer right-4 top-1/2"
                                        >
                                            {showConfirmPassword ? (
                                                <EyeCloseIcon className="fill-gray-500 dark:fill-gray-400 size-5" />
                                            ) : (
                                                <EyeIcon className="fill-gray-500 dark:fill-gray-400 size-5" />
                                            )}
                                        </span>
                                    </div>
                                </div>

                                {/* Checkbox Términos */}
                                <div className="flex items-center gap-3">
                                    <Checkbox
                                        className="w-5 h-5"
                                        checked={isChecked}
                                        onChange={setIsChecked}
                                    />
                                    <p className="inline-block font-normal text-gray-500 dark:text-gray-400">
                                        Acepto los{" "}
                                        <span className="text-gray-800 dark:text-white/90">
                                            Términos y Condiciones
                                        </span>
                                        <span className="text-error-500">*</span>
                                    </p>
                                </div>

                                {/* Checkbox Recomendaciones */}
                                <div className="flex items-center gap-3">
                                    <Checkbox
                                        className="w-5 h-5"
                                        checked={isChecked2}
                                        onChange={setIsChecked2}
                                    />
                                    <p className="inline-block font-normal text-gray-500 dark:text-gray-400">
                                        Deseo recibir ofertas y promociones por correo electrónico
                                    </p>
                                </div>


                                {/* Botón Submit */}
                                <div>
                                    <button
                                        disabled={isLoading}
                                        className={`flex items-center justify-center w-full px-4 py-3 text-sm font-medium text-white transition rounded-lg bg-brand-500 shadow-theme-xs hover:bg-brand-600 ${isLoading ? "opacity-70 cursor-not-allowed" : ""
                                            }`}
                                    >
                                        {isLoading ? "Registrando..." : "Registrarse"}
                                    </button>
                                </div>
                            </div>
                        </form>

                        <div className="mt-5">
                            <p className="text-sm font-normal text-center text-gray-700 dark:text-gray-400 sm:text-start">
                                ¿Ya tienes una cuenta?{" "}
                                <Link
                                    to="/signin"
                                    className="text-brand-500 hover:text-brand-600 dark:text-brand-400"
                                >
                                    Iniciar Sesión
                                </Link>
                            </p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}