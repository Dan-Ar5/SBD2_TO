import { useState, useEffect } from 'react';
import { BookFilters as BookFiltersType, Category, Author } from '../types';
import api from '../../../api/axios';

interface BookFiltersProps {
    filters: BookFiltersType;
    onFiltersChange: (filters: BookFiltersType) => void;
    books?: any[]; // Para extraer publishers de los datos existentes
}

export default function BookFilters({ filters, onFiltersChange, books = [] }: BookFiltersProps) {
    const [categories, setCategories] = useState<Category[]>([]);
    const [publishers, setPublishers] = useState<string[]>([]);
    const [authors, setAuthors] = useState<Author[]>([]);
    const [loadingFilters, setLoadingFilters] = useState(false);
    const [expandedSections, setExpandedSections] = useState({
        categories: true,
        publishers: true,
        authors: true,
        year: true
    });

    // Fetch categories from API
    const fetchCategories = async () => {
        try {
            const response = await api.get('/categories');
            if (response.data.success && response.data.data && response.data.data.data) {
                // Mapear los datos de la API al formato esperado por el frontend
                const mappedCategories = response.data.data.data.map((cat: any) => ({
                    categoryId: cat.category_id,
                    name: cat.name,
                    description: cat.description
                }));
                setCategories(mappedCategories);
            }
        } catch (error: any) {
            console.error('Error fetching categories:', error);
            // Fallback a categorías de ejemplo si hay error
            setCategories([
                { categoryId: 1, name: 'Ficción' },
                { categoryId: 2, name: 'No Ficción' },
                { categoryId: 3, name: 'Ciencia' },
                { categoryId: 4, name: 'Historia' },
                { categoryId: 5, name: 'Literatura' },
                { categoryId: 6, name: 'Biografías' }
            ]);
        }
    };

    // Fetch authors from API
    const fetchAuthors = async () => {
        try {
            const response = await api.get('/authors');
            if (response.data.success && response.data.data && response.data.data.data) {
                // Mapear los datos de la API al formato esperado por el frontend
                const mappedAuthors = response.data.data.data.map((author: any) => ({
                    authorId: author.author_id,
                    firstName: author.first_name,
                    lastName: author.last_name,
                    biography: author.biography
                }));
                setAuthors(mappedAuthors);
            }
        } catch (error: any) {
            console.error('Error fetching authors:', error);
            // Fallback a autores de ejemplo si hay error
            setAuthors([
                { authorId: 1, firstName: 'Gabriel', lastName: 'García Márquez' },
                { authorId: 2, firstName: 'Isabel', lastName: 'Allende' },
                { authorId: 3, firstName: 'Mario', lastName: 'Vargas Llosa' },
                { authorId: 4, firstName: 'Julio', lastName: 'Cortázar' },
                { authorId: 5, firstName: 'Pablo', lastName: 'Neruda' },
                { authorId: 6, firstName: 'Octavio', lastName: 'Paz' }
            ]);
        }
    };

    // Extract publishers from current books data
    const extractPublishers = () => {
        const uniquePublishers = [...new Set(books.map(book => book.publisher).filter(Boolean))];
        setPublishers(uniquePublishers.sort());
    };

    // Extract authors from current books data as fallback
    const extractAuthorsFromBooks = () => {
        if (authors.length === 0 && books.length > 0) {
            console.log('Extracting authors from books:', books);
            
            // Extract unique author names from all books
            const allAuthors = new Set<string>();
            books.forEach(book => {
                if (book.authors && Array.isArray(book.authors)) {
                    book.authors.forEach((author: string) => {
                        // Remove (Role) part and get clean author name
                        const cleanName = author.replace(/\s*\([^)]*\)/, '').trim();
                        if (cleanName) {
                            allAuthors.add(cleanName);
                        }
                    });
                }
            });

            const fallbackAuthors = Array.from(allAuthors).map((authorName, index) => ({
                authorId: -(index + 1), // negative IDs for fallback authors
                firstName: authorName.split(' ')[0] || '',
                lastName: authorName.split(' ').slice(1).join(' ') || ''
            }));
            
            console.log('Using fallback authors from books:', fallbackAuthors);
            setAuthors(fallbackAuthors);
        }
    };

    // Fetch filter options
    useEffect(() => {
        const loadFilterData = async () => {
            setLoadingFilters(true);
            await Promise.all([
                fetchCategories(),
                fetchAuthors()
            ]);
            setLoadingFilters(false);
        };

        loadFilterData();
    }, []);

    // Update publishers when books change
    useEffect(() => {
        if (books.length > 0) {
            extractPublishers();
            extractAuthorsFromBooks();
        }
    }, [books]);

    const handleCategoryChange = (categoryId: number) => {
        console.log('Category change:', { categoryId, currentFilters: filters.categories });
        
        const newCategories = filters.categories.includes(categoryId)
            ? filters.categories.filter(id => id !== categoryId)
            : [...filters.categories, categoryId];
        
        console.log('New categories:', newCategories);
        onFiltersChange({ ...filters, categories: newCategories });
    };

    const handlePublisherChange = (publisher: string) => {
        const newPublishers = filters.publishers.includes(publisher)
            ? filters.publishers.filter(p => p !== publisher)
            : [...filters.publishers, publisher];
        
        onFiltersChange({ ...filters, publishers: newPublishers });
    };

    const handleAuthorChange = (authorId: number) => {
        const authorName = authors.find(a => a.authorId === authorId);
        if (!authorName) return;

        const fullName = `${authorName.firstName} ${authorName.lastName}`.trim();
        
        // For negative IDs (fallback authors), use the original book author name
        const authorToFilter = authorId < 0 ? 
            `${authorName.firstName} ${authorName.lastName}`.trim() : 
            fullName;

        console.log('Author change:', { authorId, fullName, authorToFilter });

        const newAuthors = filters.authors.includes(authorToFilter)
            ? filters.authors.filter(a => a !== authorToFilter)
            : [...filters.authors, authorToFilter];
        
        onFiltersChange({ ...filters, authors: newAuthors });
    };

    const handleYearRangeChange = (min: number, max: number) => {
        onFiltersChange({ ...filters, yearRange: [min, max] });
    };

    const clearFilters = () => {
        onFiltersChange({
            categories: [],
            publishers: [],
            authors: [],
            yearRange: [1900, 2024]
        });
    };

    const toggleSection = (section: keyof typeof expandedSections) => {
        setExpandedSections(prev => ({
            ...prev,
            [section]: !prev[section]
        }));
    };

    const hasActiveFilters = filters.categories.length > 0 || 
                           filters.publishers.length > 0 || 
                           filters.authors.length > 0 || 
                           filters.yearRange[0] !== 1900 || 
                           filters.yearRange[1] !== 2024;

    return (
        <div className="space-y-6 p-4 bg-gray-50 rounded-lg border border-gray-200">
            {/* Header */}
            <div className="flex items-center justify-between pb-2 border-b border-gray-200">
                <h2 className="text-lg font-semibold text-gray-900">Filtros</h2>
                {hasActiveFilters && (
                    <button
                        onClick={clearFilters}
                        className="text-sm text-blue-600 hover:text-blue-700 font-medium px-2 py-1 rounded hover:bg-blue-50 transition-colors"
                    >
                        Limpiar todo
                    </button>
                )}
            </div>

            {/* Categories Filter */}
            <div className="space-y-3 p-4 bg-white rounded-md border border-gray-100">
                <button
                    onClick={() => toggleSection('categories')}
                    className="flex items-center justify-between w-full text-left p-2 hover:bg-gray-50 rounded transition-colors"
                >
                    <h3 className="font-medium text-gray-900">Categorías</h3>
                    <span className="text-gray-400 text-lg font-bold">
                        {expandedSections.categories ? '−' : '+'}
                    </span>
                </button>
                
                {expandedSections.categories && (
                    <div className="space-y-2 max-h-48 overflow-y-auto px-2">
                        {loadingFilters ? (
                            <div className="text-sm text-gray-500 p-2">Cargando categorías...</div>
                        ) : categories.length === 0 ? (
                            <div className="text-sm text-gray-500 p-2">No hay categorías disponibles</div>
                        ) : (
                            categories.map((category) => (
                                <label key={category.categoryId} className="flex items-center p-2 hover:bg-gray-50 rounded cursor-pointer transition-colors">
                                    <input
                                        type="checkbox"
                                        checked={filters.categories.includes(category.categoryId)}
                                        onChange={() => handleCategoryChange(category.categoryId)}
                                        className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
                                    />
                                    <span className="ml-3 text-sm text-gray-700">{category.name}</span>
                                </label>
                            ))
                        )}
                    </div>
                )}
            </div>

            {/* Publishers Filter */}
            <div className="space-y-3 p-4 bg-white rounded-md border border-gray-100">
                <button
                    onClick={() => toggleSection('publishers')}
                    className="flex items-center justify-between w-full text-left p-2 hover:bg-gray-50 rounded transition-colors"
                >
                    <h3 className="font-medium text-gray-900">Editoriales</h3>
                    <span className="text-gray-400 text-lg font-bold">
                        {expandedSections.publishers ? '−' : '+'}
                    </span>
                </button>
                
                {expandedSections.publishers && (
                    <div className="space-y-2 max-h-48 overflow-y-auto px-2">
                        {publishers.length === 0 ? (
                            <div className="text-sm text-gray-500 p-2">
                                {books.length === 0 ? 'No hay datos de editoriales' : 'Cargando editoriales...'}
                            </div>
                        ) : (
                            publishers.map((publisher) => (
                                <label key={publisher} className="flex items-center p-2 hover:bg-gray-50 rounded cursor-pointer transition-colors">
                                    <input
                                        type="checkbox"
                                        checked={filters.publishers.includes(publisher)}
                                        onChange={() => handlePublisherChange(publisher)}
                                        className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
                                    />
                                    <span className="ml-3 text-sm text-gray-700">{publisher}</span>
                                </label>
                            ))
                        )}
                    </div>
                )}
            </div>

            {/* Authors Filter */}
            <div className="space-y-3 p-4 bg-white rounded-md border border-gray-100">
                <button
                    onClick={() => toggleSection('authors')}
                    className="flex items-center justify-between w-full text-left p-2 hover:bg-gray-50 rounded transition-colors"
                >
                    <h3 className="font-medium text-gray-900">Autores</h3>
                    <span className="text-gray-400 text-lg font-bold">
                        {expandedSections.authors ? '−' : '+'}
                    </span>
                </button>
                
                {expandedSections.authors && (
                    <div className="space-y-2 max-h-48 overflow-y-auto px-2">
                        {loadingFilters ? (
                            <div className="text-sm text-gray-500 p-2">Cargando autores...</div>
                        ) : authors.length === 0 ? (
                            <div className="text-sm text-gray-500 p-2">No hay autores disponibles</div>
                        ) : (
                            authors.map((author) => {
                                const fullName = `${author.firstName} ${author.lastName}`;
                                return (
                                    <label key={author.authorId} className="flex items-center p-2 hover:bg-gray-50 rounded cursor-pointer transition-colors">
                                        <input
                                            type="checkbox"
                                            checked={filters.authors.includes(fullName)}
                                            onChange={() => handleAuthorChange(author.authorId)}
                                            className="h-4 w-4 text-blue-600 focus:ring-blue-500 border-gray-300 rounded"
                                        />
                                        <span className="ml-3 text-sm text-gray-700">{fullName}</span>
                                    </label>
                                );
                            })
                        )}
                    </div>
                )}
            </div>

            {/* Year Range Filter */}
            <div className="space-y-3 p-4 bg-white rounded-md border border-gray-100">
                <button
                    onClick={() => toggleSection('year')}
                    className="flex items-center justify-between w-full text-left p-2 hover:bg-gray-50 rounded transition-colors"
                >
                    <h3 className="font-medium text-gray-900">Año de Publicación</h3>
                    <span className="text-gray-400 text-lg font-bold">
                        {expandedSections.year ? '−' : '+'}
                    </span>
                </button>
                
                {expandedSections.year && (
                    <div className="space-y-4 px-2">
                        <div className="flex items-center space-x-3">
                            <div className="flex-1">
                                <label className="block text-xs text-gray-500 mb-1 font-medium">Desde</label>
                                <input
                                    type="number"
                                    min="1900"
                                    max="2024"
                                    value={filters.yearRange[0]}
                                    onChange={(e) => handleYearRangeChange(parseInt(e.target.value), filters.yearRange[1])}
                                    className="w-full px-3 py-2 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
                                />
                            </div>
                            <div className="flex-1">
                                <label className="block text-xs text-gray-500 mb-1 font-medium">Hasta</label>
                                <input
                                    type="number"
                                    min="1900"
                                    max="2024"
                                    value={filters.yearRange[1]}
                                    onChange={(e) => handleYearRangeChange(filters.yearRange[0], parseInt(e.target.value))}
                                    className="w-full px-3 py-2 text-sm border border-gray-300 rounded focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
                                />
                            </div>
                        </div>
                        
                        <div className="text-xs text-gray-500 text-center bg-gray-50 p-2 rounded">
                            Rango: {filters.yearRange[0]} - {filters.yearRange[1]}
                        </div>
                    </div>
                )}
            </div>

            {/* Active Filters Summary */}
            {hasActiveFilters && (
                <div className="pt-4 p-4 bg-blue-50 rounded-md border border-blue-200">
                    <h4 className="text-sm font-medium text-blue-900 mb-3">Filtros activos:</h4>
                    <div className="space-y-2 text-sm text-blue-700">
                        {filters.categories.length > 0 && (
                            <div className="flex items-center">
                                <span className="inline-block w-2 h-2 bg-blue-500 rounded-full mr-2"></span>
                                {filters.categories.length} categoría(s) seleccionada(s)
                            </div>
                        )}
                        {filters.publishers.length > 0 && (
                            <div className="flex items-center">
                                <span className="inline-block w-2 h-2 bg-blue-500 rounded-full mr-2"></span>
                                {filters.publishers.length} editorial(es) seleccionada(s)
                            </div>
                        )}
                        {filters.authors.length > 0 && (
                            <div className="flex items-center">
                                <span className="inline-block w-2 h-2 bg-blue-500 rounded-full mr-2"></span>
                                {filters.authors.length} autor(es) seleccionado(s)
                            </div>
                        )}
                        {(filters.yearRange[0] !== 1900 || filters.yearRange[1] !== 2024) && (
                            <div className="flex items-center">
                                <span className="inline-block w-2 h-2 bg-blue-500 rounded-full mr-2"></span>
                                Años: {filters.yearRange[0]} - {filters.yearRange[1]}
                            </div>
                        )}
                    </div>
                </div>
            )}
        </div>
    );
}