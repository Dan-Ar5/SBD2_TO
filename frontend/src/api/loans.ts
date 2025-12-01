// src/api/loans.ts
import api from "./axios";
import { ApiResponse, Loan, LoanStatus } from "../types/api"; // ajusta ruta

export async function getUserLoans(
  userId: number,
  status?: LoanStatus
): Promise<Loan[]> {
  const params = status ? { status } : undefined;

  // OJO: baseURL ya es http://localhost:8080/api
  // así que aquí solo pones `/loans/user/...`
  const response = await api.get<ApiResponse<Loan[]>>(
    `/loans/user/${userId}`,
    { params }
  );

  // tu backend envuelve todo en { success, message, data, status }
  return response.data.data;
}

export async function getAllLoans(status?: LoanStatus): Promise<Loan[]> {
  return getUserLoans(0, status);
}