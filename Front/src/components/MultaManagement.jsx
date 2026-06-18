import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './MultaManagement.css';
import CircularProgress from '@mui/material/CircularProgress';
import { FaSearch } from 'react-icons/fa';
import MultaCard from './MultaCard';

const MultaManagement = () => {
  const [multas, setMultas] = useState([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchDataMultas();
  }, []);

  const handleSearchChange = (event) => {
    setSearchTerm(event.target.value);
  };

  const fetchDataMultas = async (searchTerm = '') => {
    setLoading(true);
    try {
      const params = {};
      if (searchTerm) {
        if (/^\d+$/.test(searchTerm)) {
          params.dniInspector = searchTerm.trim();
        } else {
          params.matriculaEmbarcacion = searchTerm.trim();
        }
      }
      const respuesta = await axios.get('/api/multas', { params });
      setMultas(Array.isArray(respuesta.data) ? respuesta.data : []);
      setLoading(false);
    } catch (error) {
      console.error(error);
      setError('Error al cargar los datos');
      setLoading(false);
    }
  };

  const handleKeyPress = (event) => {
    if (event.key === 'Enter') {
      fetchDataMultas(searchTerm);
    }
  };

  return (
    <div className="multa-management">
      <h1>Gestión de Multas</h1>

      <div className="search-box">
        <input
          type="text"
          placeholder="Buscar multas por DNI de inspector encargado o matrícula de embarcación"
          className="search-input"
          value={searchTerm}
          onChange={handleSearchChange}
          onKeyPress={handleKeyPress}
        />
        <FaSearch className="search-icon" />
      </div>

      <div className="cards-container">
        {error ? (
          <div>{error}</div>
        ) : loading ? (
          <div className="loading-container">
            <CircularProgress size={50} />
            <p>Cargando...</p>
          </div>
        ) : multas.length > 0 ? (
          multas.map((multa) => <MultaCard key={multa.id_multa} multa={multa} />)
        ) : (
          <div>No se encontraron multas</div>
        )}
      </div>
    </div>
  );
};

export default MultaManagement;
