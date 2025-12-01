export interface ApiResponse<T> {
    success: boolean;
    message: string;
    data: T;
    status: number;
}

export interface User {
    user_id: number;
    first_name: string;
    last_name: string;
    dni: string;
    email: string;
    role: "USER" | "ADMIN";
    profile_image: string | null;
    enabled: boolean;
    suspended: boolean;
    accepted_terms: boolean;
    email_recommendations: boolean;
}

export interface LoginResponseData {
    access_token: string;
    refresh_token: string;
    user: User;
}

export type LoanStatus = "ACTIVE" | "RETURNED";

export interface Loan {
    loan_id: number;
    user_id: number;
    book_id: number;
    checkout_date: string;   
    due_date: string;        
    return_date: string | null;
    status: LoanStatus;
    book_title: string;
    book_publication_year: number;
}
