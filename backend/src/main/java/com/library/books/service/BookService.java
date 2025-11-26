package com.library.books.service;

import java.util.List;

import com.library.books.dto.book.BookResponse;
import com.library.books.dto.book.CreateUpdateBookWithImageRequest;
import com.library.books.dto.book.FilterBookRequest;
import com.library.books.model.Book;
import com.library.books.repository.BookRepository;
import com.library.common.dto.PaginatedResponse;
import com.library.common.dto.PaginationRequest;
import com.library.common.storage.ImageService;

public class BookService {
    private final BookRepository bookRepository = new BookRepository();

    public void createBook(CreateUpdateBookWithImageRequest request) {
        
        Book book = new Book();
            book.setTitle(request.title);
            book.setAuthor(request.author);
            book.setPublisher(request.publisher);
            book.setPublicationYear(request.publicationYear);
            book.setIsbn(request.isbn);
            book.setCategoryId(request.categoryId);
            
            // Procesar imagen si se proporciona
            String imagePath = null;
            if (request.coverImage != null && !request.coverImage.trim().isEmpty()) {
                // Si viene en Base64, usar el método específico para libros
                String fileName = "cover_" + System.currentTimeMillis() + ".jpg";
                imagePath = ImageService.saveBookImage(request.coverImage, fileName);
            }
            book.setCoverImage(imagePath);
            
            book.setDescription(request.description);
        bookRepository.save(book);
    }
    
    public void updateBook(long bookId, CreateUpdateBookWithImageRequest request) {
        Book book = bookRepository.findById(bookId);
        if (book != null) {
            book.setTitle(request.title);
            book.setAuthor(request.author);
            book.setPublisher(request.publisher);
            book.setPublicationYear(request.publicationYear);
            book.setIsbn(request.isbn);
            book.setCategoryId(request.categoryId);
            
            if (request.removeCoverImage) {
                // Eliminar imagen si se indica
                if (book.getCoverImage() != null) {
                    ImageService.deleteImage(book.getCoverImage());
                    book.setCoverImage(null);
                }
            }
            // Procesar imagen si se proporciona una nueva
            if (request.coverImage != null && !request.coverImage.trim().isEmpty()) {
                // Eliminar imagen anterior si existe
                if (book.getCoverImage() != null) {
                    ImageService.deleteImage(book.getCoverImage());
                }
                
                // Guardar nueva imagen usando método específico para libros
                String fileName = "cover_" + System.currentTimeMillis() + ".jpg";
                String imagePath = ImageService.saveBookImage(request.coverImage, fileName);
                book.setCoverImage(imagePath);
            }
            // Si request.coverImage es null o vacío, mantener la imagen actual
            
            book.setDescription(request.description);
            bookRepository.update(book);
        }
    }

    public void deleteBook(long bookId) {
        Book book = bookRepository.findById(bookId);
        if (book != null) {
            // Eliminar imagen asociada si existe
            if (book.getCoverImage() != null) {
                ImageService.deleteImage(book.getCoverImage());
            }
            bookRepository.delete(bookId);
        }
    }

    public List<BookResponse> filterBooks(FilterBookRequest request) {
        List<Book>booksList= bookRepository.filter(request.title, request.author, request.categoryId);
        return booksList.stream().map(book -> {
            BookResponse response = new BookResponse();
            response.bookId = book.getBookId();
            response.title = book.getTitle();
            response.author = book.getAuthor();
            response.publisher = book.getPublisher();
            response.publicationYear = book.getPublicationYear();
            response.isbn = book.getIsbn();
            response.categoryId = book.getCategoryId();
            response.coverImage = book.getCoverImage();
            response.description = book.getDescription();
            response.createdAt = book.getCreatedAt();
            response.updatedAt = book.getUpdatedAt();
            return response;
        }).toList();
    }

    public BookResponse getBookById(long bookId) {
        Book book = bookRepository.findById(bookId);
        if (book != null) {
            BookResponse response = new BookResponse();
            response.bookId = book.getBookId();
            response.title = book.getTitle();
            response.author = book.getAuthor();
            response.publisher = book.getPublisher();
            response.publicationYear = book.getPublicationYear();
            response.isbn = book.getIsbn();
            response.categoryId = book.getCategoryId();
            response.coverImage = book.getCoverImage();
            response.description = book.getDescription();
            response.createdAt = book.getCreatedAt();
            response.updatedAt = book.getUpdatedAt();
            return response;
        }
        return null;
    }

    public PaginatedResponse<BookResponse> getAllBooks(PaginationRequest paginationRequest) {
        // Obtener libros paginados
        List<Book> booksList = bookRepository.findAll(
            paginationRequest.getOffset(), 
            paginationRequest.size, 
            paginationRequest.sortBy, 
            paginationRequest.sortDir
        );
        
        // Convertir a DTO
        List<BookResponse> booksResponse = booksList.stream().map(book -> {
            BookResponse response = new BookResponse();
            response.bookId = book.getBookId();
            response.title = book.getTitle();
            response.author = book.getAuthor();
            response.publisher = book.getPublisher();
            response.publicationYear = book.getPublicationYear();
            response.isbn = book.getIsbn();
            response.categoryId = book.getCategoryId();
            response.coverImage = book.getCoverImage();
            response.description = book.getDescription();
            response.createdAt = book.getCreatedAt();
            response.updatedAt = book.getUpdatedAt();
            return response;
        }).toList();
        
        // Obtener total de elementos
        long totalElements = bookRepository.countAll();
        
        return new PaginatedResponse<>(
            booksResponse, 
            paginationRequest.page, 
            paginationRequest.size, 
            totalElements, 
            paginationRequest.sortBy, 
            paginationRequest.sortDir
        );
    }
}
