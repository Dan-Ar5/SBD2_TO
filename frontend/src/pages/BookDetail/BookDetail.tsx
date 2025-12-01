import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router';
import { ArrowLeft, BookOpen, Calendar, User, Building2, Hash, Heart, Share2 } from 'lucide-react';
import api from '../../api/axios';
import { BookResponse } from '../Catalog/types';
import BookPlaceholder from '../Catalog/components/BookPlaceholder';

export default function BookDetail() {
    const { id } = useParams<{ id: string }>();
    const navigate = useNavigate();
    const [book, setBook] = useState<BookResponse | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [imageError, setImageError] = useState(false);
    const [isFavorite, setIsFavorite] = useState(false);
    const [requestingLoan, setRequestingLoan] = useState(false);
    const [loanMessage, setLoanMessage] = useState<string | null>(null);
    const [isBookAvailable, setIsBookAvailable] = useState<boolean | null>(null);

    // Debug log for initial state
    console.log('Component rendered - isBookAvailable:', isBookAvailable, 'requestingLoan:', requestingLoan);

    useEffect(() => {
        if (!id) return;

        const fetchBook = async () => {
            try {
                setLoading(true);
                setError(null);
                
                const response = await api.get(`/books/${id}`);
                
                if (response.data.success && response.data.data) {
                    setBook(response.data.data);
                    console.log('Book loaded successfully, calling checkBookAvailability...');
                    // Check book availability after loading book details
                    await checkBookAvailability();
                } else {
                    throw new Error(response.data.message || 'Error al obtener el libro');
                }
            } catch (err: any) {
                console.error('Error fetching book:', err);
                const errorMessage = err.response?.data?.message || err.message || 'Error desconocido';
                setError(errorMessage);
            } finally {
                setLoading(false);
            }
        };

        fetchBook();
    }, [id]);

    const checkBookAvailability = async () => {
        if (!id) return;
        
        console.log('Checking book availability for book ID:', id);
        
        try {
            const response = await api.get(`/loans/check-availability/${id}`);
            console.log('Availability response:', response.data);
            if (response.data.success && response.data.data) {
                const available = response.data.data.available;
                console.log('Setting isBookAvailable to:', available);
                setIsBookAvailable(available);
            }
        } catch (err: any) {
            console.error('Error checking book availability:', err);
            setIsBookAvailable(null);
        }
    };

    const handleRequestLoan = async () => {
        console.log('handleRequestLoan called');
        console.log('book:', book);
        console.log('id:', id);
        
        if (!book || !id) {
            console.log('Missing book or id');
            return;
        }

        // Get user from localStorage
        const storedUser = localStorage.getItem("user");
        console.log('storedUser:', storedUser);
        
        if (!storedUser) {
            console.log('No user found in localStorage');
            setLoanMessage("Debes iniciar sesión para solicitar un préstamo");
            return;
        }

        const user = JSON.parse(storedUser);
        const userId = user.user_id;
        console.log('userId:', userId);

        try {
            console.log('Starting loan request...');
            setRequestingLoan(true);
            setLoanMessage(null);

            const payload = {
                user_id: userId,
                book_id: parseInt(id)
            };
            console.log('Payload:', payload);

            const response = await api.post('/loans/request', payload);
            console.log('Response:', response);

            if (response.data.success) {
                console.log('Loan request successful');
                setLoanMessage("¡Préstamo solicitado exitosamente!");
                setIsBookAvailable(false); // Book is no longer available
                
                // Redirect to loans page after 2 seconds
                setTimeout(() => {
                    navigate('/my-loans');
                }, 2000);
            } else {
                throw new Error(response.data.message || 'Error al solicitar el préstamo');
            }
        } catch (err: any) {
            console.error('Error requesting loan:', err);
            console.error('Error response:', err.response);
            const errorMessage = err.response?.data?.message || err.message || 'Error al solicitar el préstamo';
            setLoanMessage(errorMessage);
        } finally {
            setRequestingLoan(false);
        }
    };

    const handleImageError = () => {
        setImageError(true);
    };

    const toggleFavorite = () => {
        setIsFavorite(!isFavorite);
    };

    const getImageUrl = (coverImage: string | null) => {
        if (!coverImage || imageError) {
            return null;
        }
        if (coverImage.startsWith('http')) {
            return coverImage;
        }
        return `http://localhost:8080${coverImage}`;
    };

    const goBack = () => {
        navigate(-1);
    };

    if (loading) {
        return (
            <div className="min-h-screen bg-gray-50">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                    <div className="flex justify-center items-center py-12">
                        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
                        <span className="ml-3 text-gray-600">Cargando detalles del libro...</span>
                    </div>
                </div>
            </div>
        );
    }

    if (error || !book) {
        return (
            <div className="min-h-screen bg-gray-50">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                    <div className="text-center py-12">
                        <div className="text-red-500 text-lg font-medium mb-4">
                            {error || 'Libro no encontrado'}
                        </div>
                        <button
                            onClick={goBack}
                            className="inline-flex items-center px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700"
                        >
                            <ArrowLeft className="h-4 w-4 mr-2" />
                            Volver
                        </button>
                    </div>
                </div>
            </div>
        );
    }

    const imageUrl = getImageUrl(book.coverImage);

    return (
        <div className="min-h-screen bg-gray-50">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                {/* Header with back button */}
                <div className="mb-8">
                    <button
                        onClick={goBack}
                        className="inline-flex items-center text-gray-600 hover:text-gray-900 mb-4"
                    >
                        <ArrowLeft className="h-4 w-4 mr-2" />
                        Volver al catálogo
                    </button>
                </div>

                {/* Book Details */}
                <div className="bg-white rounded-lg shadow-sm border border-gray-200 overflow-hidden">
                    <div className="grid grid-cols-1 lg:grid-cols-3 gap-8 p-8">
                        {/* Book Cover */}
                        <div className="lg:col-span-1">
                            <div className="aspect-[3/4] bg-gray-100 rounded-lg overflow-hidden">
                                {imageUrl ? (
                                    <img
                                        src={imageUrl}
                                        alt={book.title}
                                        onError={handleImageError}
                                        className="w-full h-full object-cover"
                                    />
                                ) : (
                                    <BookPlaceholder 
                                        title={book.title}
                                        className="w-full h-full"
                                    />
                                )}
                            </div>
                        </div>

                        {/* Book Information */}
                        <div className="lg:col-span-2 space-y-6">
                            {/* Title and Actions */}
                            <div className="flex justify-between items-start">
                                <div className="flex-1">
                                    <h1 className="text-3xl font-bold text-gray-900 mb-2">
                                        {book.title}
                                    </h1>
                                    <div className="inline-flex items-center px-3 py-1 rounded-full text-sm font-medium bg-blue-100 text-blue-800">
                                        {book.category_name || 'Sin categoría'}
                                    </div>
                                </div>
                                <div className="flex space-x-2 ml-4">
                                    <button
                                        onClick={toggleFavorite}
                                        className="p-2 border border-gray-300 rounded-md hover:bg-gray-50"
                                    >
                                        <Heart className={`h-5 w-5 ${isFavorite ? 'text-red-500 fill-current' : 'text-gray-500'}`} />
                                    </button>
                                    <button className="p-2 border border-gray-300 rounded-md hover:bg-gray-50">
                                        <Share2 className="h-5 w-5 text-gray-500" />
                                    </button>
                                </div>
                            </div>

                            {/* Book Meta Information */}
                            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                                <div className="space-y-4">
                                    <div className="flex items-center space-x-3">
                                        <User className="h-5 w-5 text-gray-400" />
                                        <div>
                                            <span className="text-sm text-gray-500">Autor(es)</span>
                                            <p className="font-medium text-gray-900">
                                                {book.authors && Array.isArray(book.authors) ? 
                                                    book.authors.map(author => author.replace(/\s*\([^)]*\)/, '').trim()).join(', ') :
                                                    'Autor desconocido'
                                                }
                                            </p>
                                        </div>
                                    </div>
                                    
                                    <div className="flex items-center space-x-3">
                                        <Building2 className="h-5 w-5 text-gray-400" />
                                        <div>
                                            <span className="text-sm text-gray-500">Editorial</span>
                                            <p className="font-medium text-gray-900">{book.publisher}</p>
                                        </div>
                                    </div>
                                </div>

                                <div className="space-y-4">
                                    <div className="flex items-center space-x-3">
                                        <Calendar className="h-5 w-5 text-gray-400" />
                                        <div>
                                            <span className="text-sm text-gray-500">Año de publicación</span>
                                            <p className="font-medium text-gray-900">{book.publicationYear}</p>
                                        </div>
                                    </div>

                                    <div className="flex items-center space-x-3">
                                        <Hash className="h-5 w-5 text-gray-400" />
                                        <div>
                                            <span className="text-sm text-gray-500">ISBN</span>
                                            <p className="font-medium text-gray-900 font-mono text-sm">{book.isbn}</p>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            {/* Description */}
                            {book.description && (
                                <div>
                                    <h3 className="text-lg font-semibold text-gray-900 mb-3">Descripción</h3>
                                    <p className="text-gray-700 leading-relaxed">
                                        {book.description}
                                    </p>
                                </div>
                            )}

                            {/* Loan Status Message */}
                            {loanMessage && (
                                <div className={`p-4 rounded-md ${
                                    loanMessage.includes('exitosamente') 
                                        ? 'bg-green-50 border border-green-200 text-green-700' 
                                        : 'bg-red-50 border border-red-200 text-red-700'
                                }`}>
                                    {loanMessage}
                                </div>
                            )}

                            {/* Action Buttons */}
                            <div className="flex flex-col sm:flex-row gap-3 pt-6 border-t border-gray-200">
                                {(() => {
                                    console.log('Rendering button section:');
                                    console.log('- isBookAvailable:', isBookAvailable);
                                    console.log('- requestingLoan:', requestingLoan);
                                    console.log('- Button disabled would be:', requestingLoan || (isBookAvailable === false));
                                    return null;
                                })()}
                                {isBookAvailable === false ? (
                                    <div className="flex-1 bg-gray-300 text-gray-600 py-3 px-6 rounded-md font-medium flex items-center justify-center cursor-not-allowed">
                                        <BookOpen className="h-5 w-5 mr-2" />
                                        No Disponible
                                    </div>
                                ) : (
                                    <button 
                                        onClick={() => {
                                            console.log('Button clicked!');
                                            console.log('requestingLoan:', requestingLoan);
                                            console.log('isBookAvailable:', isBookAvailable);
                                            console.log('disabled:', requestingLoan || (isBookAvailable === false));
                                            handleRequestLoan();
                                        }}
                                        disabled={requestingLoan || (isBookAvailable === false)}
                                        className={`flex-1 py-3 px-6 rounded-md font-medium flex items-center justify-center transition-colors ${
                                            requestingLoan 
                                                ? 'bg-blue-400 cursor-not-allowed' 
                                                : 'bg-blue-600 hover:bg-blue-700'
                                        } text-white`}
                                    >
                                        {requestingLoan ? (
                                            <>
                                                <div className="animate-spin rounded-full h-5 w-5 border-b-2 border-white mr-2"></div>
                                                Solicitando...
                                            </>
                                        ) : (
                                            <>
                                                <BookOpen className="h-5 w-5 mr-2" />
                                                Solicitar Préstamo
                                            </>
                                        )}
                                    </button>
                                )}
                            </div>

                            {/* Availability Status */}
                            {isBookAvailable !== null && (
                                <div className={`flex items-center space-x-2 text-sm ${
                                    isBookAvailable ? 'text-green-600' : 'text-red-600'
                                }`}>
                                    <div className={`w-2 h-2 rounded-full ${
                                        isBookAvailable ? 'bg-green-500' : 'bg-red-500'
                                    }`}></div>
                                    <span>
                                        {isBookAvailable ? 'Disponible para préstamo' : 'No disponible actualmente'}
                                    </span>
                                </div>
                            )}

                            {/* Book Metadata */}
                            <div className="text-xs text-gray-500 pt-4 border-t border-gray-200">
                                <p>Agregado el {new Date(book.createdAt).toLocaleDateString()}</p>
                                {book.updatedAt !== book.createdAt && (
                                    <p>Última actualización: {new Date(book.updatedAt).toLocaleDateString()}</p>
                                )}
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}