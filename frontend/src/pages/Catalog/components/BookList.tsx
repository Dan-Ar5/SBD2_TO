import { useState } from 'react';
import { BookResponse } from '../types';
import BookPlaceholder from './BookPlaceholder';

interface BookListProps {
    books: BookResponse[];
}

export default function BookList({ books }: BookListProps) {
    const [imageErrors, setImageErrors] = useState<Set<number>>(new Set());

    const handleImageError = (bookId: number) => {
        setImageErrors(prev => new Set(prev).add(bookId));
    };

    const getImageUrl = (coverImage: string | null, bookId: number) => {
        if (!coverImage || imageErrors.has(bookId)) {
            return null; // Usar placeholder
        }
        if (coverImage.startsWith('http')) {
            return coverImage;
        }
        return `http://localhost:8080${coverImage}`;
    };

    return (
        <div className="space-y-4">
            {books.map((book) => (
                <div key={book.bookId} className="bg-white rounded-lg shadow-sm border border-gray-200 p-6 hover:shadow-md transition-shadow">
                    <div className="flex gap-6">
                        {/* Book Cover */}
                        <div className="flex-shrink-0 w-24 h-32">
                            {getImageUrl(book.coverImage, book.bookId) ? (
                                <img
                                    src={getImageUrl(book.coverImage, book.bookId)!}
                                    alt={book.title}
                                    onError={() => handleImageError(book.bookId)}
                                    className="w-full h-full object-cover rounded-md"
                                />
                            ) : (
                                <BookPlaceholder 
                                    title={book.title}
                                    className="w-full h-full rounded-md text-xs"
                                />
                            )}
                        </div>

                        {/* Book Info */}
                        <div className="flex-1">
                            <div className="flex items-start justify-between">
                                <div className="flex-1">
                                    <h3 className="text-lg font-semibold text-gray-900 mb-2">
                                        {book.title}
                                    </h3>
                                    
                                    <div className="grid grid-cols-2 gap-4 mb-3 text-sm text-gray-600">
                                        <div>
                                            <span className="font-medium">Autor:</span> 
                                            {book.authors && Array.isArray(book.authors) ? 
                                                book.authors.map(author => author.replace(/\s*\([^)]*\)/, '').trim()).join(', ') :
                                                'Autor desconocido'
                                            }
                                        </div>
                                        <div>
                                            <span className="font-medium">Editorial:</span> {book.publisher}
                                        </div>
                                        <div>
                                            <span className="font-medium">Año:</span> {book.publicationYear}
                                        </div>
                                        <div>
                                            <span className="font-medium">ISBN:</span> {book.isbn}
                                        </div>
                                    </div>

                                    {book.description && (
                                        <p className="text-gray-700 text-sm line-clamp-2 mb-4">
                                            {book.description}
                                        </p>
                                    )}
                                </div>

                                <div className="flex-shrink-0 ml-4">
                                    <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
                                        {book.publicationYear}
                                    </span>
                                </div>
                            </div>

                            {/* Actions */}
                            <div className="flex items-center justify-between pt-4 border-t border-gray-100">
                                <div className="flex gap-2">
                                    <button className="px-4 py-2 bg-blue-600 text-white text-sm rounded-md hover:bg-blue-700 transition-colors font-medium">
                                        Ver Detalles
                                    </button>
                                    <button className="px-4 py-2 bg-gray-100 text-gray-700 text-sm rounded-md hover:bg-gray-200 transition-colors font-medium">
                                        Agregar a Favoritos
                                    </button>
                                </div>
                                
                                <div className="text-xs text-gray-400">
                                    Agregado: {new Date(book.createdAt).toLocaleDateString()}
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            ))}
        </div>
    );
}