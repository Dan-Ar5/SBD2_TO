package com.library.books.service;

import java.util.List;
import java.util.stream.Collectors;

import com.library.books.dto.author.AuthorFilterRequest;
import com.library.books.dto.author.AuthorRequest;
import com.library.books.dto.author.AuthorResponse;
import com.library.books.model.Author;
import com.library.books.repository.author.IAuthorRepository;
import com.library.books.validation.author.AuthorDeletionValidator;
import com.library.books.validation.author.CompositeCreateAuthorValidator;
import com.library.books.validation.author.CompositeUpdateAuthorValidator;
import com.library.common.dto.PaginatedResponse;
import com.library.common.exception.ResourceNotFoundException;

public class AuthorService {

    private final IAuthorRepository authorRepo;

    public AuthorService(IAuthorRepository authorRepo) {
        this.authorRepo = authorRepo;
    }

    public PaginatedResponse<AuthorResponse> getAllAuthors(AuthorFilterRequest req) {
        List<Author> authors = authorRepo.findAll(
                req.getOffset(), req.size, req.sortBy, req.sortDir, req.search);
        long total = authorRepo.countAll(req.search);

        List<AuthorResponse> responses = authors.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return new PaginatedResponse<>(responses, req.page, req.size, total, req.sortBy, req.sortDir);
    }

    public AuthorResponse getAuthorById(long id) {
        Author author = authorRepo.findById(id);
        if (author == null)
            throw new ResourceNotFoundException("Autor no encontrado.");
        return mapToResponse(author);
    }

    public void createAuthor(AuthorRequest req) {
        new CompositeCreateAuthorValidator(authorRepo).validate(req);

        Author author = new Author();
        author.setFirstName(req.firstName.trim());
        author.setLastName(req.lastName.trim());
        author.setBiography(req.biography);

        authorRepo.save(author);
    }

    public void updateAuthor(long id, AuthorRequest req) {
        Author author = authorRepo.findById(id);
        if (author == null)
            throw new ResourceNotFoundException("Autor no encontrado.");

        new CompositeUpdateAuthorValidator(authorRepo, id).validate(req);

        author.setFirstName(req.firstName.trim());
        author.setLastName(req.lastName.trim());
        author.setBiography(req.biography);

        authorRepo.update(author);
    }

    public void deleteAuthor(long id) {
        if (authorRepo.findById(id) == null)
            throw new ResourceNotFoundException("Autor no encontrado.");

        new AuthorDeletionValidator(authorRepo).validate(id);

        authorRepo.delete(id);
    }

    private AuthorResponse mapToResponse(Author a) {
        AuthorResponse res = new AuthorResponse();
        res.authorId = a.getAuthorId();
        res.firstName = a.getFirstName();
        res.lastName = a.getLastName();
        res.biography = a.getBiography();
        return res;
    }
}