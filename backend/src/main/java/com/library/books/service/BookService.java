package com.library.books.service;

import java.util.List;
import java.util.stream.Collectors;

import com.library.books.dto.book.BookFilterRequest;
import com.library.books.dto.book.BookRequest;
import com.library.books.dto.book.BookResponse;
import com.library.books.model.Book;
import com.library.books.repository.author.IAuthorRepository;
import com.library.books.repository.book.IBookRepository;
import com.library.books.repository.category.ICategoryRepository;
import com.library.books.validation.book.CompositeCreateBookValidator;
import com.library.books.validation.book.CompositeUpdateBookValidator;
import com.library.common.dto.PaginatedResponse;
import com.library.common.exception.ResourceNotFoundException;
import com.library.common.storage.ImageService;

public class BookService {

    private final IBookRepository bookRepo;
    private final ICategoryRepository categoryRepo;
    private final IAuthorRepository authorRepo;
    private final ImageService imageService;

    public BookService(IBookRepository bookRepo, ICategoryRepository categoryRepo, IAuthorRepository authorRepo, ImageService imageService) {
        this.bookRepo = bookRepo;
        this.categoryRepo = categoryRepo;
        this.authorRepo = authorRepo;
        this.imageService = imageService;
    }

    public PaginatedResponse<BookResponse> getAllBooks(BookFilterRequest req) {
        List<Book> books = bookRepo.findAll(req.getOffset(), req.size, req.sortBy, req.sortDir, req.search);
        long total = bookRepo.countAll(req.search);

        List<BookResponse> responses = books.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return new PaginatedResponse<>(responses, req.page, req.size, total, req.sortBy, req.sortDir);
    }

    public BookResponse getBookById(long id) {
        Book book = bookRepo.findById(id);
        if (book == null)
            throw new ResourceNotFoundException("Libro no encontrado.");
        return mapToResponse(book);
    }

    public void createBook(BookRequest req) {
        new CompositeCreateBookValidator(bookRepo, categoryRepo, authorRepo).validate(req);

        String imagePath = imageService.save(req.coverImage, "books");

        Book book = new Book();
        mapRequestToEntity(req, book);
        book.setCoverImage(imagePath);
        book.setAvailableStock(req.stock);

        bookRepo.save(book, req.authors);

        // Notificar (si quieres)
    }

    public void updateBook(long id, BookRequest req) {
        Book book = bookRepo.findById(id);
        if (book == null)
            throw new ResourceNotFoundException("Libro no encontrado.");

        new CompositeUpdateBookValidator(bookRepo, categoryRepo, authorRepo, id).validate(req);

        if (req.coverImage != null && !req.coverImage.isEmpty()) {
            imageService.delete(book.getCoverImage());
            String newPath = imageService.save(req.coverImage, "books");
            book.setCoverImage(newPath);
        }

        mapRequestToEntity(req, book);

        // 3. Ajuste de Stock (Lógica simple: si sube stock, sube available)
        // Nota: Esto requeriría lógica más fina si hay préstamos activos,
        // por ahora reseteamos o ajustamos diferencialmente.
        // Simplificación: Admin es responsable de que cuadre.

        bookRepo.update(book, req.authors);
    }

    public void deleteBook(long id) {
        Book book = bookRepo.findById(id);
        if (book == null)
            throw new ResourceNotFoundException("Libro no encontrado.");

        imageService.delete(book.getCoverImage());
        bookRepo.delete(id);
    }

    private void mapRequestToEntity(BookRequest req, Book book) {
        book.setTitle(req.title);
        book.setPublisher(req.publisher);
        book.setPublicationYear(req.publicationYear);
        book.setIsbn(req.isbn);
        book.setCategoryId(req.categoryId);
        book.setDescription(req.description);
        book.setStock(req.stock);
        // Nota: availableStock se maneja con cuidado en updates
    }

    private BookResponse mapToResponse(Book b) {
        BookResponse res = new BookResponse();
        res.bookId = b.getBookId();
        res.title = b.getTitle();
        res.authors = b.getAuthors();
        res.publisher = b.getPublisher();
        res.publicationYear = b.getPublicationYear();
        res.isbn = b.getIsbn();
        res.categoryId = b.getCategoryId();
        res.coverImage = b.getCoverImage();
        res.description = b.getDescription();
        res.stock = b.getStock();
        res.availableStock = b.getAvailableStock();
        res.status = b.getAvailableStock() > 0 ? "DISPONIBLE" : "AGOTADO";

        if (b.getCategoryId() != null) {
            var cat = categoryRepo.findById(b.getCategoryId());
            if (cat != null)
                res.categoryName = cat.getName();
        }

        return res;
    }
}