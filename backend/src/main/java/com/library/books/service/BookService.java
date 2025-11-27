package com.library.books.service;

import java.util.List;
import java.util.stream.Collectors;

import com.library.books.dto.book.BookDetailResponse;
import com.library.books.dto.book.BookResponse;
import com.library.books.dto.book.CreateUpdateBookWithImageRequest;
import com.library.books.dto.book.FilterBookRequest;
import com.library.books.model.Book;
import com.library.books.repository.book.BookRepository;
import com.library.books.repository.category.CategoryRepository;
import com.library.books.repository.ratings.RatingRepository;
import com.library.common.dto.PaginatedResponse;
import com.library.common.dto.PaginationRequest;
import com.library.common.storage.ImageService;
import com.library.notifications.service.NotificationService;
import com.library.common.exception.ResourceNotFoundException; // Asumo que creaste esta excepción

public class BookService {
    
    // 1. Inyección de Dependencias: Fundamental para Testabilidad
    private final BookRepository bookRepository;
    private final NotificationService notificationService;
    private final RatingRepository ratingRepository;
    //private final LoansRepository loansRepository;
    public BookService(BookRepository bookRepository, RatingRepository ratingRepository,CategoryRepository categoryRepository, NotificationService notificationService) {
        this.bookRepository = bookRepository;
        this.ratingRepository = ratingRepository;
        this.notificationService = notificationService;
    }

    public void createBook(CreateUpdateBookWithImageRequest request) {
        validateBookRequest(request);

        Book book = new Book();
        mapRequestToEntity(request, book);

        // Lógica de Imagen encapsulada
        handleImageUpload(book, request.coverImage);
        bookRepository.save(book);
        // Notificar a usuarios activos sobre el nuevo libro
        notificationService.notifyNewBookAdded(book);
    }

    public void updateBook(long bookId, CreateUpdateBookWithImageRequest request) {
        validateBookRequest(request);

        Book book = bookRepository.findById(bookId);
        if (book == null) {
            throw new ResourceNotFoundException("Libro no encontrado con ID: " + bookId);
        }

        mapRequestToEntity(request, book);
        
        // Lógica de reemplazo/eliminación de imagen
        handleImageUpdate(book, request);

        bookRepository.update(book);
    }

    public void deleteBook(long bookId) {
        Book book = bookRepository.findById(bookId);
        if (book == null) {
            // Idempotencia: Si ya no existe, consideramos que el borrado fue exitoso
            return; 
        }

        // Limpieza de recursos (Imagen)
        if (book.getCoverImage() != null) {
            ImageService.deleteImage(book.getCoverImage());
        }
        
        bookRepository.delete(bookId);
    }

    public BookDetailResponse getBookById(long bookId) {
        Book book = bookRepository.findById(bookId);
        if (book == null) {
            throw new ResourceNotFoundException("Libro no encontrado con ID: " + bookId);
        }
        BookDetailResponse response = new BookDetailResponse();
        response.bookId = book.getBookId();
        response.title = book.getTitle();
        response.publisher = book.getPublisher();
        response.publicationYear = book.getPublicationYear();
        response.isbn = book.getIsbn();
        response.categoryId = book.getCategoryId();
        response.coverImage = book.getCoverImage(); // Aquí podrías generar una URL completa si fuera necesario
        response.description = book.getDescription();
        response.createdAt = book.getCreatedAt();
        response.updatedAt = book.getUpdatedAt();
        response.authors = bookRepository.getAuthorsByBookId(bookId);
        response.ratings = ratingRepository.findByBookId(bookId);
        //response.isAvailable = loansRepository.isBookAvailable(bookId);
        return response;
    }

    public List<BookResponse> filterBooks(FilterBookRequest request) {
        List<Book> booksList = bookRepository.filter(request.title, request.author, request.categoryId);
        return booksList.stream()
                .map(this::mapToResponse) // Referencia a método: mucho más limpio
                .collect(Collectors.toList());
    }

    public PaginatedResponse<BookResponse> getAllBooks(PaginationRequest paginationRequest) {
        List<Book> booksList = bookRepository.findAll(
                paginationRequest.getOffset(),
                paginationRequest.size,
                paginationRequest.sortBy,
                paginationRequest.sortDir);

        List<BookResponse> booksResponse = booksList.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        long totalElements = bookRepository.countAll();

        return new PaginatedResponse<>(
                booksResponse,
                paginationRequest.page,
                paginationRequest.size,
                totalElements,
                paginationRequest.sortBy,
                paginationRequest.sortDir);
    }

    // --- Métodos Helper Privados (Clean Code) ---

    // 2. Mapper Centralizado: Evita copiar/pegar el bloque de asignación 5 veces
    private BookResponse mapToResponse(Book book) {
        BookResponse response = new BookResponse();
        response.bookId = book.getBookId();
        response.title = book.getTitle();
        response.publisher = book.getPublisher();
        response.publicationYear = book.getPublicationYear();
        response.isbn = book.getIsbn();
        response.categoryId = book.getCategoryId();
        response.coverImage = book.getCoverImage(); // Aquí podrías generar una URL completa si fuera necesario
        response.description = book.getDescription();
        response.createdAt = book.getCreatedAt();
        response.updatedAt = book.getUpdatedAt();
        return response;
    }

    private void mapRequestToEntity(CreateUpdateBookWithImageRequest request, Book book) {
        book.setTitle(request.title);
        book.setPublisher(request.publisher);
        book.setPublicationYear(request.publicationYear);
        book.setIsbn(request.isbn);
        book.setCategoryId(request.categoryId);
        book.setDescription(request.description);
    }

    private void handleImageUpload(Book book, String base64Image) {
        if (base64Image != null && !base64Image.trim().isEmpty()) {
            String fileName = "cover_" + System.currentTimeMillis() + ".jpg";
            String imagePath = ImageService.saveBookImage(base64Image, fileName);
            book.setCoverImage(imagePath);
        }
    }

    private void handleImageUpdate(Book book, CreateUpdateBookWithImageRequest request) {
        // 1. Solicitud de eliminar imagen actual
        if (request.removeCoverImage && book.getCoverImage() != null) {
            ImageService.deleteImage(book.getCoverImage());
            book.setCoverImage(null);
        }

        // 2. Solicitud de nueva imagen (Reemplazo)
        if (request.coverImage != null && !request.coverImage.trim().isEmpty()) {
            // Si ya tenía imagen y no se pidió borrar explícitamente antes, la borramos igual para reemplazarla
            if (book.getCoverImage() != null) {
                ImageService.deleteImage(book.getCoverImage());
            }
            handleImageUpload(book, request.coverImage);
        }
    }

    private void validateBookRequest(CreateUpdateBookWithImageRequest request) {
        if (request == null) throw new IllegalArgumentException("La petición no puede ser nula");
        if (request.title == null || request.title.trim().isEmpty()) {
            throw new IllegalArgumentException("El título del libro es obligatorio");
        }
        if (request.author == null || request.author.trim().isEmpty()) {
            throw new IllegalArgumentException("El autor del libro es obligatorio");
        }
        // Validaciones adicionales (ISBN, Año, etc.) irían aquí
    }
}