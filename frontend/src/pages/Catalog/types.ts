export interface BookResponse {
    bookId: number;
    title: string;
    authors: string[]; // Array de autores con formato "Name (Role)"
    publisher: string;
    publicationYear: number;
    isbn: string;
    categoryId: number;
    category_id: number;
    category_name: string;
    coverImage: string;
    description: string;
    createdAt: string;
    updatedAt: string;
}

export interface Category {
    categoryId: number;
    name: string;
    description?: string;
}

export interface Author {
    authorId: number;
    firstName: string;
    lastName: string;
    biography?: string;
}

export interface BookFilters {
    categories: number[];
    publishers: string[];
    authors: string[];
    yearRange: [number, number];
}

export interface PaginatedResponse<T> {
    content: T[];
    page: number;
    size: number;
    totalElements: number;
    totalPages: number;
    hasNext: boolean;
    hasPrevious: boolean;
    sortBy: string;
    sortDir: string;
}

export interface ApiResponse<T> {
    success: boolean;
    message: string;
    data: T;
    statusCode: number;
}