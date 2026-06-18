import { useEffect, useState } from "react";
import OrderCard from "../components/OrderCard";
import { useAuth } from "../hooks/useAuth";
import { getRecentOrdersByCurrentUser } from "../lib/api";

function ProfilePage() {
  const { user } = useAuth();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;

    async function loadOrders() {
      setLoading(true);
      setError("");

      try {
        const data = await getRecentOrdersByCurrentUser();
        if (!ignore) {
          setOrders(data);
        }
      } catch (fetchError) {
        if (!ignore) {
          setError(fetchError.message);
          setOrders([]);
        }
      } finally {
        if (!ignore) {
          setLoading(false);
        }
      }
    }

    loadOrders();
    return () => {
      ignore = true;
    };
  }, [user]);

  return (
    <section className="profile-page">
      <div className="page-heading">
        <p className="eyebrow">Área privada</p>
        <h1>Perfil de usuario</h1>
        <p>
          Consulta los datos principales de tu cuenta y revisa los últimos
          pedidos realizados en Relatos de Papel.
        </p>
      </div>

      <div className="profile-layout">
        <aside className="profile-card">
          <img
            src={user.avatarUrl}
            alt={user.name}
            className="profile-avatar"
          />

          <div>
            <h2>{user.name}</h2>
            <p>{user.email}</p>
          </div>

          <div className="profile-info">
            <div>
              <span>Identificador</span>
              <strong>#{user.id}</strong>
            </div>

            <div>
              <span>Tipo de cuenta</span>
              <strong>Cliente registrado</strong>
            </div>
          </div>
        </aside>

        <div className="orders-section">
          <h2>Últimos cinco pedidos</h2>

          {loading && <p>Cargando pedidos...</p>}
          {error && <p>{error}</p>}

          <div className="orders-grid">
            {!loading &&
              !error &&
              orders.map((order) => (
              <OrderCard key={order.id} order={order} />
            ))}
          </div>

          {!loading && !error && orders.length === 0 && (
            <p>Todavía no hay pedidos registrados para este usuario.</p>
          )}
        </div>
      </div>
    </section>
  );
}

export default ProfilePage;
