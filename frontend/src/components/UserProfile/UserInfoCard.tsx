import { useState, useEffect } from "react";
import { useModal } from "../../hooks/useModal";
import { Modal } from "../ui/modal";
import Button from "../ui/button/Button";
import Input from "../form/input/InputField";
import Label from "../form/Label";
import { useAppDispatch, useAppSelector } from "../../hooks/reduxHooks";
import { fetchUserProfile, updateUserProfile } from "../../store/slices/authSlice";
import { showSuccess, showError } from "../../utils/toastUtils";

export default function UserInfoCard() {
    const { isOpen, openModal, closeModal } = useModal();
    const dispatch = useAppDispatch();

    // Obtenemos los datos reales de Redux
    const { user, isLoading } = useAppSelector((state) => state.auth);

    // Estado local para el formulario (solo lo que se puede editar)
    const [formData, setFormData] = useState({
        first_name: "",
        last_name: "",
    });

    // 1. Cargar perfil al montar (por si no se cargó en el login o se recargó la página)
    useEffect(() => {
        dispatch(fetchUserProfile());
    }, [dispatch]);

    // 2. Sincronizar formulario con datos del backend
    useEffect(() => {
        if (user) {
            setFormData({
                first_name: user.first_name || "",
                last_name: user.last_name || "",
            });
        }
    }, [user]);

    const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const { name, value } = e.target;
        setFormData(prev => ({ ...prev, [name]: value }));
    };

    const handleSave = async (e: React.FormEvent) => {
        e.preventDefault(); // Prevenir reload
        if (!user) return;

        try {
            // Enviamos solo lo que la API permite modificar por ahora
            await dispatch(updateUserProfile({
                first_name: formData.first_name,
                last_name: formData.last_name,
            })).unwrap();

            showSuccess("Perfil actualizado", "Tus datos se han guardado correctamente.");
            closeModal();
        } catch (error: any) {
            showError("Error", error.message || "No se pudieron guardar los cambios.");
        }
    };

    if (isLoading && !user) {
        return <div className="p-6 text-center text-gray-500">Cargando información del perfil...</div>;
    }

    if (!user) return null;

    return (
        <div className="p-5 border border-gray-200 rounded-2xl dark:border-gray-800 lg:p-6">
            <div className="flex flex-col gap-6 lg:flex-row lg:items-start lg:justify-between">
                <div>
                    <h4 className="text-lg font-semibold text-gray-800 dark:text-white/90 lg:mb-6">
                        Información Personal
                    </h4>

                    <div className="grid grid-cols-1 gap-4 lg:grid-cols-2 lg:gap-7 2xl:gap-x-32">
                        {/* NOMBRE */}
                        <div>
                            <p className="mb-2 text-xs leading-normal text-gray-500 dark:text-gray-400">
                                Nombre
                            </p>
                            <p className="text-sm font-medium text-gray-800 dark:text-white/90">
                                {user.first_name}
                            </p>
                        </div>

                        {/* APELLIDO */}
                        <div>
                            <p className="mb-2 text-xs leading-normal text-gray-500 dark:text-gray-400">
                                Apellido
                            </p>
                            <p className="text-sm font-medium text-gray-800 dark:text-white/90">
                                {user.last_name}
                            </p>
                        </div>

                        {/* EMAIL */}
                        <div>
                            <p className="mb-2 text-xs leading-normal text-gray-500 dark:text-gray-400">
                                Correo Electrónico
                            </p>
                            <p className="text-sm font-medium text-gray-800 dark:text-white/90">
                                {user.email}
                            </p>
                        </div>

                        {/* DNI */}
                        <div>
                            <p className="mb-2 text-xs leading-normal text-gray-500 dark:text-gray-400">
                                DNI
                            </p>
                            <p className="text-sm font-medium text-gray-800 dark:text-white/90">
                                {user.dni}
                            </p>
                        </div>

                        {/* ROL */}
                        <div>
                            <p className="mb-2 text-xs leading-normal text-gray-500 dark:text-gray-400">
                                Rol
                            </p>
                            <p className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-brand-50 text-brand-600 dark:bg-brand-500/10 dark:text-brand-400">
                                {user.role}
                            </p>
                        </div>
                    </div>
                </div>

                <button
                    onClick={openModal}
                    className="flex w-full items-center justify-center gap-2 rounded-full border border-gray-300 bg-white px-4 py-3 text-sm font-medium text-gray-700 shadow-theme-xs hover:bg-gray-50 hover:text-gray-800 dark:border-gray-700 dark:bg-gray-800 dark:text-gray-400 dark:hover:bg-white/[0.03] dark:hover:text-gray-200 lg:inline-flex lg:w-auto"
                >
                    <svg className="fill-current" width="18" height="18" viewBox="0 0 18 18" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path fillRule="evenodd" clipRule="evenodd" d="M15.0911 2.78206C14.2125 1.90338 12.7878 1.90338 11.9992 2.78206L4.57524 10.116C4.26682 10.4244 4.0547 10.8158 3.96468 11.2426L3.31231 14.3352C3.25997 14.5833 3.33653 14.841 3.51583 15.0203C3.69512 15.1996 3.95286 15.2761 4.20096 15.2238L7.29355 14.5714C7.72031 14.4814 8.11172 14.2693 8.42013 13.9609L15.7541 6.62695C16.6327 5.74827 16.6327 4.32365 15.7541 3.44497L15.0911 2.78206ZM12.9698 3.84272C13.2627 3.54982 13.7376 3.54982 14.0305 3.84272L14.6934 4.50563C14.9863 4.79852 14.9863 5.2734 14.6934 5.56629L14.044 6.21573L12.3204 4.49215L12.9698 3.84272ZM11.2597 5.55281L5.6359 11.1766C5.53309 11.2794 5.46238 11.4099 5.43238 11.5522L5.01758 13.5185L6.98394 13.1037C7.1262 13.0737 7.25666 13.003 7.35947 12.9002L12.9833 7.27639L11.2597 5.55281Z" fill="" />
                    </svg>
                    Editar
                </button>
            </div>

            {/* --- MODAL DE EDICIÓN --- */}
            <Modal isOpen={isOpen} onClose={closeModal} className="max-w-[500px] m-4">
                <div className="relative w-full max-w-[500px] rounded-3xl bg-white p-6 dark:bg-gray-900 lg:p-10">
                    <div className="mb-6">
                        <h4 className="text-xl font-semibold text-gray-800 dark:text-white/90">
                            Editar Información Personal
                        </h4>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                            Actualiza tu nombre y apellido.
                        </p>
                    </div>

                    <form onSubmit={handleSave} className="flex flex-col gap-5">

                        {/* Campos Editables */}
                        <div>
                            <Label>Nombre</Label>
                            <Input
                                type="text"
                                name="first_name"
                                value={formData.first_name}
                                onChange={handleInputChange}
                            />
                        </div>

                        <div>
                            <Label>Apellido</Label>
                            <Input
                                type="text"
                                name="last_name"
                                value={formData.last_name}
                                onChange={handleInputChange}
                            />
                        </div>

                        {/* Campos de Solo Lectura (Contexto para el usuario) */}
                        <div>
                            <Label>Email <span className="text-xs text-gray-400 font-normal">(No editable)</span></Label>
                            <Input
                                type="text"
                                value={user.email}
                                disabled={true}
                                className="opacity-70 cursor-not-allowed bg-gray-50 dark:bg-gray-800"
                            />
                        </div>

                        <div>
                            <Label>DNI <span className="text-xs text-gray-400 font-normal">(No editable)</span></Label>
                            <Input
                                type="text"
                                value={user.dni}
                                disabled={true}
                                className="opacity-70 cursor-not-allowed bg-gray-50 dark:bg-gray-800"
                            />
                        </div>

                        {/* Botones de Acción */}
                        <div className="flex items-center gap-3 mt-4 justify-end">
                            <Button
                                size="sm"
                                variant="outline"
                                onClick={closeModal}
                            >
                                Cancelar
                            </Button>
                            <Button
                                size="sm"
                                disabled={isLoading}
                            >
                                {isLoading ? "Guardando..." : "Guardar Cambios"}
                            </Button>
                        </div>
                    </form>
                </div>
            </Modal>
        </div>
    );
}