import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { FaUserCheck, FaShip, FaMoneyBillWave, FaChartBar } from 'react-icons/fa';
import './Sidebar.css';

const Sidebar = ({ handleLogout }) => {
  const navigate = useNavigate();
  const [representante, setRepresentante] = useState({
    nombre: '',
    apellidoPaterno: '',
    apellidoMaterno: '',
    entidad: '',
    url: ''
  });

  useEffect(() => {
    setRepresentante({
      nombre: localStorage.getItem('nombre'),
      apellidoPaterno: localStorage.getItem('apellidoPaterno'),
      apellidoMaterno: localStorage.getItem('apellidoMaterno'),
      entidad: localStorage.getItem('entidad'),
      url: localStorage.getItem('url')
    });
  }, []);

  const handleLogoutClick = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('representanteId');
    localStorage.removeItem('nombre');
    localStorage.removeItem('apellidoPaterno');
    localStorage.removeItem('apellidoMaterno');
    localStorage.removeItem('entidad');
    localStorage.removeItem('url');
    handleLogout();
    navigate('/login');
  };

  return (
    <div className="sidebar">
      <div className="profile-info">
        <img src={representante.url || 'default-image-url'} alt="Profile" className="profile-pic" />
        <div>
          <span className="profile-name">{representante.nombre} {representante.apellidoPaterno} {representante.apellidoMaterno}</span>
          <span className="profile-entity">"{representante.entidad}"</span>
        </div>
      </div>
      <div className="divider"></div>
      <div className="navigation-buttons">
        <button onClick={() => navigate('/inspectors')}>
          <FaUserCheck className="button-icon" />
          <span className="button-text">Gestión de Inspectores</span>
        </button>
        <button onClick={() => navigate('/boats')}>
          <FaShip className="button-icon" />
          <span className="button-text">Gestión de Embarcaciones</span>
        </button>
        <button onClick={() => navigate('/multas')}>
          <FaMoneyBillWave className="button-icon" />
          <span className="button-text">Gestión de Multas</span>
        </button>
        <button onClick={() => navigate('/reports')}>
          <FaChartBar className="button-icon" />
          <span className="button-text">Reportes</span>
        </button>
      </div>
      <div className="divider"></div>
      <div className="logout-section">
        <button className="logout-button" onClick={handleLogoutClick}>Cerrar sesión</button>
      </div>
    </div>
  );
};

export default Sidebar;
