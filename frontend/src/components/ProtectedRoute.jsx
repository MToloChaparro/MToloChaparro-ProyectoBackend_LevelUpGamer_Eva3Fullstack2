import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

/** Uso: <ProtectedRoute roles={['ADMINISTRADOR','VENDEDOR']}><AdminPage /></ProtectedRoute> */
const ProtectedRoute = ({ roles, children }) => {
  const { user, loading } = useAuth();
  const location = useLocation();

  if (loading) return <main className="container py-5" role="status">Cargando sesión…</main>;
  if (!user) return <Navigate to="/iniciar-sesion" replace state={{ from: location.pathname }} />;
  if (roles && !roles.includes(user.rol)) return <Navigate to="/" replace />;
  return children;
};

export default ProtectedRoute;
