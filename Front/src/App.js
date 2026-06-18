// src/App.js
import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Route, Routes, Navigate, Outlet } from 'react-router-dom';
import LoginPage from './components/LoginPage';
import Sidebar from './components/Sidebar';
import InspectorManagement from './components/InspectorManagement';
import EmbarcacionesManagement from './components/EmbarcacionesManagement';
import MultaManagement from './components/MultaManagement';
import MultaDetail from './components/MultaDetail';
import CrearInspector from './components/CrearInspector';
import CrearEmbarcacion from './components/CrearEmbarcacion';
import EditarInspector from './components/EditarInspector';
import EditarEmbarcacion from './components/EditarEmbarcacion';
import Reports from './components/Reports';
import ProtectedRoute from './components/ProtectedRoute';
import './App.css'; // Importar los estilos globales

function App() {
  const [isAuthenticated, setIsAuthenticated] = useState(false);

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (token) {
      setIsAuthenticated(true);
    }
  }, []);

  const handleLogin = () => {
    setIsAuthenticated(true);
  };

  const handleLogout = () => {
    localStorage.removeItem('token');
    setIsAuthenticated(false);
  };

  return (
    <Router>
      <Routes>
        <Route path="/login" element={<LoginPage onLogin={handleLogin} />} />
        <Route element={<ProtectedRoute isAuthenticated={isAuthenticated} />}>
          <Route path="/" element={<ProtectedLayout handleLogout={handleLogout} />}>
            <Route path="/inspectors" element={<InspectorManagement />} />
            <Route path="/inspectors/crear" element={<CrearInspector />} />
            <Route path="/inspectors/editar/:id" element={<EditarInspector />} />
            <Route path="/boats/crear" element={<CrearEmbarcacion />} />
            <Route path="/boats/editar/:id" element={<EditarEmbarcacion />} />
            <Route path="/boats" element={<EmbarcacionesManagement />} />
            <Route path="/reports" element={<Reports />} />
            <Route path="/multas" element={<MultaManagement />} />
            <Route path="/multas/detalle/:id" element={<MultaDetail />} />
          </Route>
        </Route>
        <Route path="*" element={<Navigate to={isAuthenticated ? "/inspectors" : "/login"} />} />
      </Routes>
    </Router>
  );
}

const ProtectedLayout = ({ handleLogout }) => (
  <div className="layout">
    <Sidebar handleLogout={handleLogout} />
    <div className="content">
      <Outlet />
    </div>
  </div>
);

export default App;
