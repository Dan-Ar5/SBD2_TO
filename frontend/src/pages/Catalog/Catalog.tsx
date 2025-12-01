import { useState, useEffect } from 'react';
import { Search, Grid, List, SlidersHorizontal } from 'lucide-react';
import BookCard from './components/BookCard';
import BookFilters from './components/BookFilters';
import BookList from './components/BookList';
import BookSkeleton from './components/BookSkeleton';
import { useBooks } from './hooks/useBooks';
import { BookFilters as BookFiltersType } from './types';
import './catalog.css';

export default function Catalog() {
    const [searchQuery, setSearchQuery] = useState('');
    const [filters, setFilters] = useState<BookFiltersType>({
        categories: [],
        publishers: [],
        yearRange: [1900, 2024],
        authors: []
    });
    const [viewMode, setViewMode] = useState<'grid' | 'list'>('grid');
    const [showFilters, setShowFilters] = useState(true);
    const [currentPage, setCurrentPage] = useState(1);
    const pageSize = 12;

    const { books, loading, error, totalPages, totalElements, refetch } = useBooks({
        page: currentPage,
        size: pageSize,
        search: searchQuery,
        filters
    });

    useEffect(() => {
        setCurrentPage(1);
    }, [searchQuery, filters]);

    const handleFilterChange = (newFilters: BookFiltersType) => {
        setFilters(newFilters);
    };

    const handleSearch = (query: string) => {
        setSearchQuery(query);
    };

    const handlePageChange = (page: number) => {
        setCurrentPage(page);
    };

    return (
        <div className="min-h-screen bg-gray-50">
            {/* Header */}
            <div className="bg-white border-b border-gray-200 sticky top-0 z-40">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                    <div className="flex items-center justify-between h-16">
                        <div className="flex items-center space-x-4">
                            <h1 className="text-2xl font-bold text-gray-900">Catálogo de Libros</h1>
                            <span className="text-sm text-gray-500">
                                {totalElements > 0 && `${totalElements} libros encontrados`}
                            </span>
                        </div>

                        <div className="flex items-center space-x-4">
                            {/* Search Bar */}
                            <div className="relative">
                                <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                    <Search className="h-5 w-5 text-gray-400" />
                                </div>
                                <input
                                    type="text"
                                    placeholder="Buscar libros, autores..."
                                    value={searchQuery}
                                    onChange={(e) => handleSearch(e.target.value)}
                                    className="block w-80 pl-10 pr-3 py-2 border border-gray-300 rounded-md leading-5 bg-white placeholder-gray-500 focus:outline-none focus:placeholder-gray-400 focus:ring-1 focus:ring-blue-500 focus:border-blue-500"
                                />
                            </div>

                            {/* View Toggle */}
                            <div className="flex items-center bg-gray-100 rounded-lg p-1">
                                <button
                                    onClick={() => setViewMode('grid')}
                                    className={`p-2 rounded-md ${
                                        viewMode === 'grid'
                                            ? 'bg-white text-blue-600 shadow-sm'
                                            : 'text-gray-400 hover:text-gray-600'
                                    }`}
                                >
                                    <Grid className="h-4 w-4" />
                                </button>
                                <button
                                    onClick={() => setViewMode('list')}
                                    className={`p-2 rounded-md ${
                                        viewMode === 'list'
                                            ? 'bg-white text-blue-600 shadow-sm'
                                            : 'text-gray-400 hover:text-gray-600'
                                    }`}
                                >
                                    <List className="h-4 w-4" />
                                </button>
                            </div>

                            {/* Filter Toggle */}
                            <button
                                onClick={() => setShowFilters(!showFilters)}
                                className="lg:hidden flex items-center px-3 py-2 border border-gray-300 rounded-md text-sm font-medium text-gray-700 bg-white hover:bg-gray-50"
                            >
                                <SlidersHorizontal className="h-4 w-4 mr-2" />
                                Filtros
                            </button>
                        </div>
                    </div>
                </div>
            </div>

            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                <div className="flex gap-8">
                    {/* Sidebar - Filters */}
                    <div className={`${showFilters ? 'block' : 'hidden'} lg:block w-80 flex-shrink-0`}>
                        <div className="bg-white rounded-lg shadow-sm border border-gray-200 sticky top-24">
                            <BookFilters
                                filters={filters}
                                onFiltersChange={handleFilterChange}
                                books={books}
                            />
                        </div>
                    </div>

                    {/* Main Content */}
                    <div className="flex-1">
                        {loading ? (
                            <BookSkeleton mode={viewMode} />
                        ) : error ? (
                            <div className="text-center py-12">
                                <div className="text-red-500 text-lg font-medium">Error al cargar los libros</div>
                                <p className="text-gray-500 mt-2">{error}</p>
                                <button
                                    onClick={() => refetch()}
                                    className="mt-4 px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700"
                                >
                                    Reintentar
                                </button>
                            </div>
                        ) : books.length === 0 ? (
                            <div className="text-center py-12">
                                <div className="text-gray-500 text-lg font-medium">No se encontraron libros</div>
                                <p className="text-gray-400 mt-2">
                                    Intenta ajustar los filtros o realizar una búsqueda diferente
                                </p>
                            </div>
                        ) : (
                            <>
                                {viewMode === 'grid' ? (
                                    <div className="catalog-grid grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-6">
                                        {books.map((book) => (
                                            <BookCard key={book.bookId} book={book} />
                                        ))}
                                    </div>
                                ) : (
                                    <BookList books={books} />
                                )}

                                {/* Pagination */}
                                {totalPages > 1 && (
                                    <div className="flex justify-center mt-12">
                                        <nav className="flex items-center space-x-2">
                                            <button
                                                onClick={() => handlePageChange(currentPage - 1)}
                                                disabled={currentPage === 1}
                                                className="px-3 py-2 text-sm font-medium text-gray-500 bg-white border border-gray-300 rounded-md hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
                                            >
                                                Anterior
                                            </button>
                                            
                                            {Array.from({ length: totalPages }, (_, i) => i + 1).map((page) => (
                                                <button
                                                    key={page}
                                                    onClick={() => handlePageChange(page)}
                                                    className={`px-3 py-2 text-sm font-medium rounded-md ${
                                                        page === currentPage
                                                            ? 'bg-blue-600 text-white'
                                                            : 'text-gray-700 bg-white border border-gray-300 hover:bg-gray-50'
                                                    }`}
                                                >
                                                    {page}
                                                </button>
                                            ))}
                                            
                                            <button
                                                onClick={() => handlePageChange(currentPage + 1)}
                                                disabled={currentPage === totalPages}
                                                className="px-3 py-2 text-sm font-medium text-gray-500 bg-white border border-gray-300 rounded-md hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed"
                                            >
                                                Siguiente
                                            </button>
                                        </nav>
                                    </div>
                                )}
                            </>
                        )}
                    </div>
                </div>
            </div>
        </div>
    );
}