import { useState } from 'react';
import { useNavigate } from 'react-router';
import { BookOpen, Calendar, User, Building2, Eye, Heart } from 'lucide-react';
import { BookResponse } from '../types';
import BookPlaceholder from './BookPlaceholder';

interface BookCardProps {
    book: BookResponse;
}

export default function BookCard({ book }: BookCardProps) {
    const navigate = useNavigate();
    const [imageError, setImageError] = useState(false);
    const [isFavorite, setIsFavorite] = useState(false);

    const handleImageError = () => {
        setImageError(true);
    };

    const toggleFavorite = () => {
        setIsFavorite(!isFavorite);
    };

    const handleViewDetails = () => {
        navigate(`/book/${book.book_id}`);
    };

    const getImageUrl = (coverImage: string | null) => {
        if (!coverImage || imageError) {
            return null; // Usar placeholder
        }
        if (coverImage.startsWith('http')) {
            return coverImage;
        }
        return `http://localhost:8080${coverImage}`;
    };

    const imageUrl = getImageUrl(book.coverImage);

    return (
        <div className="bg-white rounded-lg shadow-sm hover:shadow-md transition-shadow duration-200 border border-gray-200 overflow-hidden group book-card-hover">
            {/* Book Cover */}
            <div className="relative aspect-[3/4] bg-gray-100">
                {imageUrl ? (
                    <img
                        src={imageUrl}
                        alt={book.title}
                        onError={handleImageError}
                        className="w-full h-full object-cover transition-transform duration-200 group-hover:scale-105"
                    />
                ) : (
                    <BookPlaceholder 
                        title={book.title}
                        className="w-full h-full"
                    />
                )}
                
                {/* Overlay Actions */}
                <div className="absolute inset-0 bg-black bg-opacity-0 group-hover:bg-opacity-20 transition-all duration-200 flex items-center justify-center opacity-0 group-hover:opacity-100">
                    <div className="flex space-x-2">
                        <button 
                            onClick={handleViewDetails}
                            className="p-2 bg-white rounded-full shadow-lg hover:bg-gray-50 transition-colors"
                        >
                            <Eye className="h-4 w-4 text-gray-700" />
                        </button>
                        <button 
                            onClick={toggleFavorite}
                            className="p-2 bg-white rounded-full shadow-lg hover:bg-gray-50 transition-colors"
                        >
                            <Heart className={`h-4 w-4 ${isFavorite ? 'text-red-500 fill-current' : 'text-gray-700'}`} />
                        </button>
                    </div>
                </div>

                {/* Publication Year Badge */}
                <div className="absolute top-2 right-2 bg-black bg-opacity-70 text-white text-xs px-2 py-1 rounded">
                    {book.publicationYear}
                </div>
            </div>

            {/* Book Info */}
            <div className="p-4">
                <h3 className="font-semibold text-gray-900 text-sm line-clamp-2 mb-2 min-h-[2.5rem]">
                    {book.title}
                </h3>

                <div className="space-y-1 text-xs text-gray-600 mb-3">
                    <div className="flex items-center">
                        <User className="h-3 w-3 mr-1" />
                        <span className="truncate">
                            {book.authors && Array.isArray(book.authors) ? 
                                book.authors.map(author => author.replace(/\s*\([^)]*\)/, '').trim()).join(', ') :
                                'Autor desconocido'
                            }
                        </span>
                    </div>
                    <div className="flex items-center">
                        <Building2 className="h-3 w-3 mr-1" />
                        <span className="truncate">{book.publisher}</span>
                    </div>
                    <div className="flex items-center">
                        <Calendar className="h-3 w-3 mr-1" />
                        <span>{book.publicationYear}</span>
                    </div>
                </div>

                {/* Description Preview */}
                {book.description && (
                    <p className="text-xs text-gray-500 line-clamp-2 mb-3">
                        {book.description}
                    </p>
                )}

                {/* Action Buttons */}
                <div className="flex gap-2">
                    <button 
                        onClick={handleViewDetails}
                        className="flex-1 bg-blue-600 text-white text-xs py-2 px-3 rounded-md hover:bg-blue-700 transition-colors font-medium"
                    >
                        <BookOpen className="h-3 w-3 inline mr-1" />
                        Ver Detalles
                    </button>
                </div>

                {/* ISBN */}
                <div className="mt-2 pt-2 border-t border-gray-100">
                    <span className="text-xs text-gray-400">ISBN: {book.isbn}</span>
                </div>
            </div>
        </div>
    );
}