import { createSlice, createAsyncThunk } from '@reduxjs/toolkit';
import api from '../../api/axios';
import type { ApiResponse, LoginResponseData, User } from '../../types/api';

interface RegisterPayload {
    first_name: string;
    last_name: string;
    dni: string;
    email: string;
    password: string;
    confirm_password: string;
    accepted_terms: boolean;
    email_recommendations: boolean;
}

interface LoginPayload {
    email: string;
    password: string;
}

interface ResetPasswordPayload {
    email: string;
}

interface ConfirmResetPayload {
    token: string;
    new_password: string;
    confirm_new_password: string;
}

interface UpdateProfilePayload {
    first_name: string;
    last_name: string;
    // Agrega aquí phone, bio, etc. si tu backend los soporta en el futuro
}

interface AuthState {
    user: User | null;
    token: string | null;
    isAuthenticated: boolean;
    isLoading: boolean;
    error: string | null;
    success: boolean;
    message: string | null;
}

const initialState: AuthState = {
    user: JSON.parse(localStorage.getItem('user') || 'null'), // Persistencia básica
    token: localStorage.getItem('token'),
    isAuthenticated: !!localStorage.getItem('token'),
    isLoading: false,
    error: null,
    success: false,
    message: null,
};

export const registerUser = createAsyncThunk<
    ApiResponse<User>,
    RegisterPayload,
    { rejectValue: ApiResponse<null> }
>(
    'auth/register',
    async (userData, { rejectWithValue }) => {
        try {
            const response = await api.post<ApiResponse<User>>('/auth/register', userData);
            return response.data;
        } catch (error: any) {
            if (error.response && error.response.data) {
                return rejectWithValue(error.response.data as ApiResponse<null>);
            }
            return rejectWithValue({
                success: false,
                status: 500,
                message: "Error de conexión con el servidor",
                data: null
            });
        }
    }
);

export const activateAccount = createAsyncThunk<
    ApiResponse<null>,
    string,
    { rejectValue: ApiResponse<null> }
>(
    'auth/activate',
    async (token, { rejectWithValue }) => {
        try {
            const response = await api.post<ApiResponse<null>>('/auth/activate', { token });
            return response.data;
        } catch (error: any) {
            if (error.response && error.response.data) {
                return rejectWithValue(error.response.data as ApiResponse<null>);
            }
            return rejectWithValue({
                success: false,
                status: 500,
                message: "Error de conexión al activar la cuenta",
                data: null
            });
        }
    }
);

export const resendActivationEmail = createAsyncThunk<
    ApiResponse<null>,
    string, // Recibimos el email
    { rejectValue: ApiResponse<null> }
>(
    'auth/resendActivation',
    async (email, { rejectWithValue }) => {
        try {
            const response = await api.post<ApiResponse<null>>('/auth/resend-activation', { email });
            return response.data;
        } catch (error: any) {
            if (error.response && error.response.data) {
                return rejectWithValue(error.response.data as ApiResponse<null>);
            }
            return rejectWithValue({
                success: false,
                status: 500,
                message: "Error al reenviar el correo",
                data: null
            });
        }
    }
);

export const loginUser = createAsyncThunk<
    ApiResponse<LoginResponseData>,
    LoginPayload,
    { rejectValue: ApiResponse<null> }
>(
    'auth/login',
    async (credentials, { rejectWithValue }) => {
        try {
            const response = await api.post<ApiResponse<LoginResponseData>>('/auth/login', credentials);
            // Guardar en LocalStorage
            localStorage.setItem('token', response.data.data.access_token);
            localStorage.setItem('user', JSON.stringify(response.data.data.user));
            return response.data;
        } catch (error: any) {
            if (error.response && error.response.data) {
                return rejectWithValue(error.response.data);
            }
            return rejectWithValue({ success: false, status: 500, message: "Error de conexión", data: null });
        }
    }
);

export const requestPasswordReset = createAsyncThunk<
    ApiResponse<null>,
    ResetPasswordPayload,
    { rejectValue: ApiResponse<null> }
>(
    'auth/requestPasswordReset',
    async (payload, { rejectWithValue }) => {
        try {
            const response = await api.post<ApiResponse<null>>('/auth/reset-password', payload);
            return response.data;
        } catch (error: any) {
            if (error.response && error.response.data) {
                return rejectWithValue(error.response.data);
            }
            return rejectWithValue({ success: false, status: 500, message: "Error de conexión", data: null });
        }
    }
);

export const confirmPasswordReset = createAsyncThunk<
    ApiResponse<null>,
    ConfirmResetPayload,
    { rejectValue: ApiResponse<null> }
>(
    'auth/confirmPasswordReset',
    async (payload, { rejectWithValue }) => {
        try {
            const response = await api.post<ApiResponse<null>>('/auth/reset-password/confirm', payload);
            console.log(response.data);
            return response.data;
        } catch (error: any) {
            if (error.response && error.response.data) {
                return rejectWithValue(error.response.data);
            }
            return rejectWithValue({ success: false, status: 500, message: "Error al restablecer contraseña", data: null });
        }
    }
);

export const fetchUserProfile = createAsyncThunk<
    ApiResponse<User>,
    void,
    { rejectValue: ApiResponse<null> }
>(
    'auth/fetchProfile',
    async (_, { rejectWithValue }) => {
        try {
            const response = await api.get<ApiResponse<User>>('/auth/profile');
            return response.data;
        } catch (error: any) {
            if (error.response && error.response.data) {
                return rejectWithValue(error.response.data);
            }
            return rejectWithValue({ success: false, status: 500, message: "Error al cargar perfil", data: null });
        }
    }
);

export const updateUserProfile = createAsyncThunk<
    ApiResponse<User>,
    UpdateProfilePayload,
    { rejectValue: ApiResponse<null> }
>(
    'auth/updateProfile',
    async (payload, { rejectWithValue }) => {
        try {
            // Asumiendo que existe un endpoint PUT /auth/profile
            const response = await api.put<ApiResponse<User>>('/auth/profile', payload);
            return response.data;
        } catch (error: any) {
            // Manejo de errores igual al anterior
            return rejectWithValue(error.response?.data || { success: false, message: "Error", status: 500, data: null });
        }
    }
);

const authSlice = createSlice({
    name: 'auth',
    initialState,
    reducers: {
        resetAuthState: (state) => {
            state.isLoading = false;
            state.error = null;
            state.success = false;
            state.message = null;
        },
        logout: (state) => {
            state.user = null;
            state.token = null;
            state.isAuthenticated = false;
            localStorage.removeItem('token');
            localStorage.removeItem('refresh_token');
            localStorage.removeItem('user');
        }
    },
    extraReducers: (builder) => {
        // REGISTER
        builder
            .addCase(registerUser.pending, (state) => {
                state.isLoading = true;
                state.error = null;
            })
            .addCase(registerUser.fulfilled, (state, action) => {
                state.isLoading = false;
                state.success = true;
                state.user = action.payload.data;
            })
            .addCase(registerUser.rejected, (state, action) => {
                state.isLoading = false;
                state.error = action.payload?.message || "Error desconocido";
            });

        // ACTIVATE ACCOUNT
        builder
            .addCase(activateAccount.pending, (state) => {
                state.isLoading = true;
                state.error = null;
                state.success = false;
            })
            .addCase(activateAccount.fulfilled, (state) => {
                state.isLoading = false;
                state.success = true;
            })
            .addCase(activateAccount.rejected, (state, action) => {
                state.isLoading = false;
                state.success = false;
                state.error = action.payload?.message || "Token inválido o expirado";
            });

        // RESEND ACTIVATION
        builder
            .addCase(resendActivationEmail.pending, (state) => {
                state.isLoading = true;
                state.error = null;
                state.success = false;
            })
            .addCase(resendActivationEmail.fulfilled, (state) => {
                state.isLoading = false;
                state.success = true;
            })
            .addCase(resendActivationEmail.rejected, (state, action) => {
                state.isLoading = false;
                state.success = false;
                state.error = action.payload?.message || "No se pudo enviar el correo.";
            });

        // LOGIN
        builder.addCase(loginUser.pending, (state) => {
            state.isLoading = true;
            state.error = null;
        });
        builder.addCase(loginUser.fulfilled, (state, action) => {
            state.isLoading = false;
            state.isAuthenticated = true;
            state.token = action.payload.data.access_token;
            state.user = action.payload.data.user;
            state.success = true;
            localStorage.setItem('refresh_token', action.payload.data.refresh_token);
        });
        builder.addCase(loginUser.rejected, (state, action) => {
            state.isLoading = false;
            state.error = action.payload?.message || "Credenciales inválidas";
        });

        // REQUEST RESET
        builder.addCase(requestPasswordReset.pending, (state) => {
            state.isLoading = true;
            state.error = null;
            state.message = null;
        });
        builder.addCase(requestPasswordReset.fulfilled, (state, action) => {
            state.isLoading = false;
            state.success = true;
            state.message = action.payload.message;
        });
        builder.addCase(requestPasswordReset.rejected, (state, action) => {
            state.isLoading = false;
            state.error = action.payload?.message || "Error al solicitar recuperación";
        });

        // CONFIRM RESET
        builder.addCase(confirmPasswordReset.pending, (state) => {
            state.isLoading = true;
            state.error = null;
            state.success = false;
        });
        builder.addCase(confirmPasswordReset.fulfilled, (state, action) => {
            state.isLoading = false;
            state.success = true;
            state.message = action.payload.message;
        });
        builder.addCase(confirmPasswordReset.rejected, (state, action) => {
            state.isLoading = false;
            state.error = action.payload?.message || "Error al cambiar contraseña";
        });

        // FETCH PROFILE
        builder.addCase(fetchUserProfile.fulfilled, (state, action) => {
            state.user = action.payload.data;
            localStorage.setItem('user', JSON.stringify(action.payload.data));
        });

        // UPDATE PROFILE
        builder.addCase(updateUserProfile.fulfilled, (state, action) => {
            state.user = action.payload.data;
            localStorage.setItem('user', JSON.stringify(action.payload.data));
            state.success = true;
        });
    },
});

export const { resetAuthState, logout } = authSlice.actions;
export default authSlice.reducer;