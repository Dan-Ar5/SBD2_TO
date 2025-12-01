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