package com.library.books.service;

import java.util.List;

import com.library.books.dto.author.AuthorResponse;
import com.library.books.dto.author.CreateUpdateAuthorRequest;
import com.library.books.model.Author;
import com.library.books.repository.author.AuthorRepository;

public class AuthorService {
    private final AuthorRepository authorRepository = new AuthorRepository();
    
    /**
     * Crea un nuevo autor
     * @param request Datos del autor a crear
     */
    public void createAuthor(CreateUpdateAuthorRequest request) {
        Author author = new Author();
        mapRequestToEntity(request, author);
        authorRepository.save(author);
    }
    
    /**
     * Obtiene todos los autores
     * @return Lista de todos los autores
     */
    public List<AuthorResponse> findAll() {
        List<Author> authors = authorRepository.findAll();
        return authors.stream().map(this::mapEntityToResponse).toList();
    }
    
    /**
     * Busca un autor por su ID
     * @param authorId ID del autor a buscar
     * @return El autor encontrado o null si no existe
     */
    public AuthorResponse findById(long authorId) {
        Author author = authorRepository.findById(authorId);
        if (author != null) {
            return mapEntityToResponse(author);
        }
        return null;
    }
    
    /**
     * Actualiza un autor existente
     * @param authorId ID del autor a actualizar
     * @param request Nuevos datos del autor
     */
    public void updateAuthor(long authorId, CreateUpdateAuthorRequest request) {
        Author author = authorRepository.findById(authorId);
        if (author != null) {
            mapRequestToEntity(request, author);
            authorRepository.update(author);
        }
    }
    
    /**
     * Elimina un autor
     * @param authorId ID del autor a eliminar
     */
    public void deleteAuthor(long authorId) {
        authorRepository.delete(authorId);
    }
    
    // ================ MÉTODOS PRIVADOS ================
    
    /**
     * Mapea los datos del request a la entidad Author
     */
    private void mapRequestToEntity(CreateUpdateAuthorRequest request, Author author) {
        author.setFirstName(request.firstName);
        author.setLastName(request.lastName);
        author.setBiography(request.biography);
        author.setIsPrimary(request.isPrimary);
    }
    
    /**
     * Mapea la entidad Author a AuthorResponse
     */
    private AuthorResponse mapEntityToResponse(Author author) {
        AuthorResponse response = new AuthorResponse();
        response.authorId = author.getAuthorId();
        response.firstName = author.getFirstName();
        response.lastName = author.getLastName();
        response.biography = author.getBiography();
        response.isPrimary = author.isPrimary();
        return response;
    }
}