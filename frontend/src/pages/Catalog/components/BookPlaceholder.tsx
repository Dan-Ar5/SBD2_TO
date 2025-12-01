interface BookPlaceholderProps {
    title: string;
    className?: string;
}

export default function BookPlaceholder({ title, className = "" }: BookPlaceholderProps) {
    const getInitials = (title: string) => {
        return title
            .split(' ')
            .slice(0, 2)
            .map(word => word.charAt(0))
            .join('')
            .toUpperCase();
    };

    return (
        <div className={`book-placeholder ${className}`}>
            <div className="text-center">
                <div className="text-2xl font-bold mb-1">
                    {getInitials(title)}
                </div>
                <div className="text-xs opacity-75">
                    Sin Imagen
                </div>
            </div>
        </div>
    );
}