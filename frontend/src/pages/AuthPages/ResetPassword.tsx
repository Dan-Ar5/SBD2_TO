import PageMeta from "@components/common/PageMeta";
import ResetPasswordForm from "@components/auth/ResetPasswordForm";

export default function ResetPasswordPage() {

    return (
        <>
            <PageMeta
                title="Restablecer Contraseña"
                description="Restablecer Contraseña"
            />
            <ResetPasswordForm />
        </>
    );
}