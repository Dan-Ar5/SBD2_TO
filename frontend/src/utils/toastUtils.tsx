import toast from "react-hot-toast";
import Alert from "@components/ui/alert/Alert";

const toastConfig = {
    duration: 5000,
    position: "bottom-right" as const,
};

export const showSuccess = (title: string, message: string) => {
    toast.custom(() => (
        <div>
            <Alert
                variant="success"
                title={title}
                message={message}
                showLink={false}
            />
        </div>
    ), toastConfig);
};

export const showError = (title: string, message: string) => {
    toast.custom(() => (
        <div>
            <Alert
                variant="error"
                title={title}
                message={message}
                showLink={false}
            />
        </div>
    ), { ...toastConfig, duration: 6000 });
};

export const showWarning = (title: string, message: string) => {
    toast.custom(() => (
        <div>
            <Alert
                variant="warning"
                title={title}
                message={message}
                showLink={false}
            />
        </div>
    ), toastConfig);
};

export const showInfo = (title: string, message: string) => {
    toast.custom(() => (
        <div>
            <Alert
                variant="info"
                title={title}
                message={message}
                showLink={false}
            />
        </div>
    ), toastConfig);
};