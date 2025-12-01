import React, { useEffect, useState } from "react";
import { getUserLoans } from "../api/loans";
import { Loan } from "../types/api";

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

const MyLoans: React.FC = () => {
  const [activeLoans, setActiveLoans] = useState<Loan[]>([]);
  const [loanHistory, setLoanHistory] = useState<Loan[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const storedUser = localStorage.getItem("user");
  const userId = storedUser ? JSON.parse(storedUser).user_id : null;

  useEffect(() => {
    if (!userId) return;

    const fetchLoans = async () => {
      try {
        setLoading(true);
        setError(null);

        // Una sola llamada al endpoint
        const allLoans = await getUserLoans(userId);

        setActiveLoans(allLoans.filter((l) => l.status === "ACTIVE"));
        setLoanHistory(allLoans.filter((l) => l.status === "RETURNED"));
      } catch (err) {
        console.error(err);
        setError("No se pudieron cargar tus préstamos.");
      } finally {
        setLoading(false);
      }
    };

    fetchLoans();
  }, [userId]);

  if (!userId) {
    return <div className="p-8">No se encontró el usuario autenticado.</div>;
  }

  return (
    <div className="p-8">
      <h1 className="text-2xl font-semibold mb-6">Mis Préstamos</h1>

      {loading && <p>Cargando préstamos...</p>}
      {error && <p className="text-red-500 mb-4">{error}</p>}

      {/* Préstamos activos */}
      <section className="mb-10">
        <h2 className="text-xl font-semibold mb-3">Préstamos activos</h2>

        {activeLoans.length === 0 ? (
          <p>No tienes préstamos activos.</p>
        ) : (
          <table className="w-full border-collapse">
            <thead>
              <tr>
                <th className="border px-4 py-2 text-left">ID Préstamo</th>
                <th className="border px-4 py-2 text-left">Libro</th>
                <th className="border px-4 py-2 text-left">Año publicación</th>
                <th className="border px-4 py-2 text-left">Fecha préstamo</th>
                <th className="border px-4 py-2 text-left">
                  Fecha devolución
                </th>
                <th className="border px-4 py-2 text-left">Estado</th>
              </tr>
            </thead>
            <tbody>
              {activeLoans.map((loan) => (
                <tr key={loan.loan_id}>
                  <td className="border px-4 py-2">{loan.loan_id}</td>
                  <td className="border px-4 py-2">{loan.book_title}</td>
                  <td className="border px-4 py-2">{loan.book_publication_year}</td>
                  <td className="border px-4 py-2">
                    {formatDate(loan.checkout_date)}
                  </td>
                  <td className="border px-4 py-2">
                    {formatDate(loan.due_date)}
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
      </section>

      {/* Historial */}
      <section>
        <h2 className="text-xl font-semibold mb-3">Historial de préstamos</h2>

        {loanHistory.length === 0 ? (
          <p>No tienes préstamos anteriores.</p>
        ) : (
          <table className="w-full border-collapse">
            <thead>
              <tr>
                <th className="border px-4 py-2 text-left">ID Préstamo</th>
                <th className="border px-4 py-2 text-left">Libro</th>
                <th className="border px-4 py-2 text-left">Año publicación</th>
                <th className="border px-4 py-2 text-left">Fecha préstamo</th>
                <th className="border px-4 py-2 text-left">
                  Fecha devolución
                </th>
                <th className="border px-4 py-2 text-left">Fecha retorno</th>
                <th className="border px-4 py-2 text-left">Estado</th>
              </tr>
            </thead>
            <tbody>
              {loanHistory.map((loan) => (
                <tr key={loan.loan_id}>
                  <td className="border px-4 py-2">{loan.loan_id}</td>
                  <td className="border px-4 py-2">{loan.book_title}</td>
                  <td className="border px-4 py-2">{loan.book_publication_year}</td>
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
      </section>
    </div>
  );
};

export default MyLoans;
