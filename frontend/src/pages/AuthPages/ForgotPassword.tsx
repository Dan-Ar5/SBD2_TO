import PageMeta from "@components/common/PageMeta";
import ForgotPasswordForm from "@components/auth/ForgotPasswordForm";

export default function ForgotPassword() {
    return (
        <>
            <PageMeta
                title="Recuperar Contraseña"
                description="Recuperar Contraseña"
            />
            <ForgotPasswordForm />
        </>
    );
}