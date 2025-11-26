package com.library.common.dto;

public class PaginationRequest {
    public int page = 1;        // Página actual (default: 1)
    public int size = 10;       // Tamaño de página (default: 10)
    public String sortBy = "bookId";    // Campo de ordenamiento (default: bookId)
    public String sortDir = "asc";      // Dirección ASC/DESC (default: asc)
    
    // Método para calcular offset
    public int getOffset() {
        return (page - 1) * size;
    }
    
    // Validaciones
    public void validate() {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        if (size > 100) size = 100; // Límite máximo
        if (!"asc".equalsIgnoreCase(sortDir) && !"desc".equalsIgnoreCase(sortDir)) {
            sortDir = "asc";
        }
    }
    
    // Validar que los parámetros sean correctos
    public boolean isValid() {
        return page >= 1 && size >= 1 && size <= 100 && 
               (sortDir.equalsIgnoreCase("asc") || sortDir.equalsIgnoreCase("desc"));
    }
}