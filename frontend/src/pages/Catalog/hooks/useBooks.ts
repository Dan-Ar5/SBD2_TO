import { useState, useEffect } from 'react';
import { BookResponse, BookFilters } from '../types';
import api from '../../../api/axios';

interface UseBooksParams {
    page: number;
    size: number;
    search: string;
    filters: BookFilters;
}

interface UseBooksReturn {
    books: BookResponse[];
    loading: boolean;
    error: string | null;
    totalPages: number;
    totalElements: number;
    refetch: () => void;
}

export function useBooks({ page, size, search, filters }: UseBooksParams): UseBooksReturn {
    const [allBooks, setAllBooks] = useState<BookResponse[]>([]);
    const [filteredBooks, setFilteredBooks] = useState<BookResponse[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);

    // Fetch all books once
    const fetchAllBooks = async () => {
        setLoading(true);
        setError(null);

        try {
            // Obtener todos los libros sin paginación
            const response = await api.get('/books', { 
                params: { 
                    page: '1',
                    size: '1000', // Número grande para obtener todos los libros
                    sortBy: 'title',
                    sortDir: 'asc'
                }
            });

            if (response.data.success && response.data.data) {
                setAllBooks(response.data.data.data);
            } else {
                throw new Error(response.data.message || 'Error al obtener los libros');
            }
        } catch (err: any) {
            console.error('Error fetching books:', err);
            const errorMessage = err.response?.data?.message || err.message || 'Error desconocido';
            setError(errorMessage);
            setAllBooks([]);
        } finally {
            setLoading(false);
        }
    };

    // Apply filters and search locally
    const applyFiltersAndSearch = () => {
        let filtered = [...allBooks];

        // Debug: Log sample data
        if (allBooks.length > 0 && (filters.categories.length > 0 || filters.authors.length > 0)) {
            console.log('Sample book data:', allBooks[0]);
            console.log('Categories filter:', filters.categories);
            console.log('Authors filter:', filters.authors);
        }

        // Apply search filter
        if (search.trim()) {
            const searchLower = search.toLowerCase();
            filtered = filtered.filter(book => {
                // Extract author names from the authors array
                const authorNames = book.authors?.map(author => 
                    author.replace(/\s*\([^)]*\)/, '').trim() // Remove (Role) part
                ).join(' ') || '';

                return book.title.toLowerCase().includes(searchLower) ||
                       authorNames.toLowerCase().includes(searchLower) ||
                       book.publisher.toLowerCase().includes(searchLower) ||
                       book.description.toLowerCase().includes(searchLower);
            });
        }

        // Apply category filter
        if (filters.categories.length > 0) {
            console.log('Filtering by categories:', filters.categories);
            const beforeCount = filtered.length;
            filtered = filtered.filter(book => {
                // Use category_id instead of categoryId
                const bookCategoryId = book.category_id || book.categoryId;
                const match = filters.categories.includes(bookCategoryId);
                if (!match) {
                    console.log(`Book "${book.title}" categoryId ${bookCategoryId} not in filter`, filters.categories);
                }
                return match;
            });
            console.log(`Category filter: ${beforeCount} → ${filtered.length} books`);
        }

        // Apply publisher filter
        if (filters.publishers.length > 0) {
            filtered = filtered.filter(book => 
                filters.publishers.includes(book.publisher)
            );
        }

        // Apply author filter
        if (filters.authors.length > 0) {
            console.log('Filtering by authors:', filters.authors);
            const beforeCount = filtered.length;
            filtered = filtered.filter(book => {
                if (!book.authors || !Array.isArray(book.authors)) {
                    console.log(`Book "${book.title}" has no authors array:`, book.authors);
                    return false;
                }

                // Extract clean author names from the authors array
                const bookAuthors = book.authors.map(author => 
                    author.replace(/\s*\([^)]*\)/, '').trim() // Remove (Role) part
                );

                // Check if any of the book's authors matches any of the selected filters
                const match = filters.authors.some(filterAuthor => {
                    const filterAuthorClean = filterAuthor.trim();
                    return bookAuthors.some(bookAuthor => 
                        bookAuthor.toLowerCase().includes(filterAuthorClean.toLowerCase()) ||
                        filterAuthorClean.toLowerCase().includes(bookAuthor.toLowerCase())
                    );
                });

                if (!match) {
                    console.log(`Book "${book.title}" authors ${JSON.stringify(bookAuthors)} not matching filter`, filters.authors);
                }
                return match;
            });
            console.log(`Author filter: ${beforeCount} → ${filtered.length} books`);
        }

        // Apply year range filter
        if (filters.yearRange[0] !== 1900 || filters.yearRange[1] !== 2024) {
            filtered = filtered.filter(book => 
                book.publicationYear >= filters.yearRange[0] && 
                book.publicationYear <= filters.yearRange[1]
            );
        }

        setFilteredBooks(filtered);
    };

    // Calculate pagination
    const totalElements = filteredBooks.length;
    const totalPages = Math.ceil(totalElements / size);
    const startIndex = (page - 1) * size;
    const endIndex = startIndex + size;
    const paginatedBooks = filteredBooks.slice(startIndex, endIndex);

    // Initial fetch
    useEffect(() => {
        fetchAllBooks();
    }, []);

    // Apply filters when dependencies change
    useEffect(() => {
        applyFiltersAndSearch();
    }, [allBooks, search, filters]);

    return {
        books: paginatedBooks,
        loading,
        error,
        totalPages,
        totalElements,
        refetch: fetchAllBooks
    };
}