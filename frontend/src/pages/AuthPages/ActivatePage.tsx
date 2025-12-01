import PageMeta from "@components/common/PageMeta";
import ActivateForm from "@components/auth/ActivateForm";

export default function ActivatePage() {
    return (
        <>
            <PageMeta
                title="Activar Cuenta"
                description="Activar Cuenta"
            />
            <ActivateForm />
        </>
    );
}