import React, { useEffect, useState } from "react";
import { Loan } from "../types/api";
import { getAllLoans } from "../api/loans";

const formatDate = (value: string | null) => {
  if (!value) return "-";
  return new Date(value).toLocaleDateString();
};

const getStatusLabel = (status: string) => {
  if (status === "ACTIVE") return "Activo";
  if (status === "RETURNED") return "Devuelto";
  return status;
};

const getStatusClass = (status: string) => {
  if (status === "ACTIVE") return "bg-green-100 text-green-700";
  if (status === "RETURNED") return "bg-gray-100 text-gray-700";
  return "bg-gray-100 text-gray-700";
};

const AdminUsersPage: React.FC = () => {
  const [loans, setLoans] = useState<Loan[]>([]);
  const [loadingLoans, setLoadingLoans] = useState(false);
  const [errorLoans, setErrorLoans] = useState<string | null>(null);

  useEffect(() => {
    const fetchLoans = async () => {
      try {
        setLoadingLoans(true);
        setErrorLoans(null);

        const allLoans = await getAllLoans(); // trae todos
        setLoans(allLoans);
      } catch (err) {
        console.error(err);
        setErrorLoans("No se pudo cargar el historial de préstamos.");
      } finally {
        setLoadingLoans(false);
      }
    };

    fetchLoans();
  }, []);

  return (
    <div className="p-6">
      {/* Sección usuarios */}
      <h1 className="text-2xl font-semibold mb-4">Usuarios</h1>

      <table className="w-full border-collapse mb-10">
        <thead>
          <tr>
            <th className="border px-4 py-2 text-left">ID</th>
            <th className="border px-4 py-2 text-left">Nombre</th>
            <th className="border px-4 py-2 text-left">Email</th>
            <th className="border px-4 py-2 text-left">Rol</th>
            <th className="border px-4 py-2 text-left">Estado</th>
            <th className="border px-4 py-2 text-left">Acciones</th>
          </tr>
        </thead>
        <tbody>
          {/* Por ahora mock. Luego aquí mapeas la lista real de /api/users */}
          <tr>
            <td className="border px-4 py-2">1</td>
            <td className="border px-4 py-2">Juan Pérez</td>
            <td className="border px-4 py-2">juan@example.com</td>
            <td className="border px-4 py-2">USER</td>
            <td className="border px-4 py-2">Activo</td>
            <td className="border px-4 py-2">
              <button className="text-blue-600 mr-2">Editar</button>
              <button className="text-red-600">Suspender</button>
            </td>
          </tr>
        </tbody>
      </table>

      {/* Sección historial préstamos/devoluciones */}
      <h2 className="text-xl font-semibold mb-3">
        Historial de préstamos y devoluciones
      </h2>

      {loadingLoans && <p>Cargando historial...</p>}
      {errorLoans && <p className="text-red-500 mb-4">{errorLoans}</p>}

      {!loadingLoans && !errorLoans && (
        <>
          {loans.length === 0 ? (
            <p>No hay préstamos registrados.</p>
          ) : (
            <table className="w-full border-collapse">
              <thead>
                <tr>
                  <th className="border px-4 py-2 text-left">ID Préstamo</th>
                  <th className="border px-4 py-2 text-left">Usuario (ID)</th>
                  <th className="border px-4 py-2 text-left">Libro</th>
                  <th className="border px-4 py-2 text-left">
                    Año publicación
                  </th>
                  <th className="border px-4 py-2 text-left">Fecha préstamo</th>
                  <th className="border px-4 py-2 text-left">
                    Fecha devolución
                  </th>
                  <th className="border px-4 py-2 text-left">Fecha retorno</th>
                  <th className="border px-4 py-2 text-left">Estado</th>
                </tr>
              </thead>
              <tbody>
                {loans.map((loan) => (
                  <tr key={loan.loan_id}>
                    <td className="border px-4 py-2">{loan.loan_id}</td>
                    <td className="border px-4 py-2">{loan.user_id}</td>
                    <td className="border px-4 py-2">{loan.book_title}</td>
                    <td className="border px-4 py-2">
                      {loan.book_publication_year}
                    </td>
                    <td className="border px-4 py-2">
                      {formatDate(loan.checkout_date)}
                    </td>
                    <td className="border px-4 py-2">
                      {formatDate(loan.due_date)}
                    </td>
                    <td className="border px-4 py-2">
                      {formatDate(loan.return_date)}
                    </td>
                    <td className="border px-4 py-2">
                      <span
                        className={`px-3 py-1 rounded-full text-sm ${getStatusClass(
                          loan.status
                        )}`}
                      >
                        {getStatusLabel(loan.status)}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </>
      )}
    </div>
  );
};

export default AdminUsersPage;
