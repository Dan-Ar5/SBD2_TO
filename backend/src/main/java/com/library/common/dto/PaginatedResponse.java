package com.library.common.dto;

import java.util.List;

public class PaginatedResponse<T> {
    public List<T> content;        // Datos de la página actual
    public int page;               // Página actual
    public int size;               // Tamaño de página
    public long totalElements;     // Total de elementos
    public int totalPages;         // Total de páginas
    public boolean hasNext;        // Hay página siguiente
    public boolean hasPrevious;    // Hay página anterior
    public String sortBy;          // Campo de ordenamiento
    public String sortDir;         // Dirección de ordenamiento
    
    public PaginatedResponse(List<T> content, int page, int size, long totalElements, String sortBy, String sortDir) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = (int) Math.ceil((double) totalElements / size);
        this.hasNext = page < totalPages;
        this.hasPrevious = page > 1;
        this.sortBy = sortBy;
        this.sortDir = sortDir;
    }
}