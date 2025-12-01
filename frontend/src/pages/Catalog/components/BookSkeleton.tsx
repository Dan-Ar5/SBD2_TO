export function BookCardSkeleton() {
    return (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 overflow-hidden">
            <div className="aspect-[3/4] bg-gray-200 skeleton"></div>
            <div className="p-4 space-y-3">
                <div className="h-4 bg-gray-200 skeleton rounded"></div>
                <div className="h-3 bg-gray-200 skeleton rounded w-2/3"></div>
                <div className="h-3 bg-gray-200 skeleton rounded w-1/2"></div>
                <div className="h-8 bg-gray-200 skeleton rounded"></div>
            </div>
        </div>
    );
}

export function BookListSkeleton() {
    return (
        <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
            <div className="flex gap-6">
                <div className="flex-shrink-0 w-24 h-32 bg-gray-200 skeleton rounded-md"></div>
                <div className="flex-1 space-y-3">
                    <div className="h-5 bg-gray-200 skeleton rounded"></div>
                    <div className="grid grid-cols-2 gap-4">
                        <div className="h-3 bg-gray-200 skeleton rounded"></div>
                        <div className="h-3 bg-gray-200 skeleton rounded"></div>
                        <div className="h-3 bg-gray-200 skeleton rounded"></div>
                        <div className="h-3 bg-gray-200 skeleton rounded"></div>
                    </div>
                    <div className="h-3 bg-gray-200 skeleton rounded w-3/4"></div>
                    <div className="flex gap-2 pt-4">
                        <div className="h-8 w-24 bg-gray-200 skeleton rounded"></div>
                        <div className="h-8 w-32 bg-gray-200 skeleton rounded"></div>
                    </div>
                </div>
            </div>
        </div>
    );
}

interface BookSkeletonProps {
    mode: 'grid' | 'list';
    count?: number;
}

export default function BookSkeleton({ mode, count = 12 }: BookSkeletonProps) {
    if (mode === 'grid') {
        return (
            <div className="catalog-grid grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
                {Array.from({ length: count }).map((_, index) => (
                    <BookCardSkeleton key={index} />
                ))}
            </div>
        );
    }

    return (
        <div className="space-y-4">
            {Array.from({ length: count }).map((_, index) => (
                <BookListSkeleton key={index} />
            ))}
        </div>
    );
}