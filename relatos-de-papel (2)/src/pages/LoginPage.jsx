import { Navigate, useNavigate } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";
import LoginForm from "../components/LoginForm";

function LoginPage() {
  const { login, isAuthenticated, authLoading } = useAuth();
  const navigate = useNavigate();

  if (!authLoading && isAuthenticated) {
    return <Navigate to="/perfil" replace />;
  }

  const handleLogin = async (email, password) => {
    await login(email, password);
    navigate("/perfil");
  };

  return (
    <section className="auth-page">
      <div className="auth-card">
        <div>
          <p className="eyebrow">Acceso de usuario</p>
          <h1>Iniciar sesión</h1>
          <p className="auth-intro">
            Accede a tu perfil para consultar tus datos, revisar tus últimos
            pedidos y continuar con el proceso de compra.
          </p>
        </div>

        <LoginForm onLogin={handleLogin} />

        <div className="demo-access">
          <strong>Credenciales de prueba</strong>
          <span>Email: lucia@relatosdepapel.com</span>
          <span>Contraseña: 123456</span>
        </div>
      </div>
    </section>
  );
}

export default LoginPage;
