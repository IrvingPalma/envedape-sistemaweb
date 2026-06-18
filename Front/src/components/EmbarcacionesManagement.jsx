import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './EmbarcacionesManagement.css';
import CircularProgress from '@mui/material/CircularProgress';
import { FaPencilAlt } from 'react-icons/fa';
import { FaSearch } from 'react-icons/fa';
import { useNavigate } from 'react-router-dom';

const EmbarcacionesManagement = () => {
  const navigate = useNavigate();
  const [embarcaciones, setEmbarcaciones] = useState([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [loading, setLoading] = useState(true);
  const [loadingAction, setLoadingAction] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchDataEmbarcaciones();
  }, []);

  const handleSearchChange = (event) => {
    setSearchTerm(event.target.value);
  };

  const fetchDataEmbarcaciones = async () => {
    const representanteId = localStorage.getItem('representanteId');
    try {
      const respuesta = await axios.get(`/api/embarcaciones/representante/${representanteId}`);
      console.log(respuesta.data);
      setEmbarcaciones(Array.isArray(respuesta.data) ? respuesta.data : []);
      setLoading(false);
    } catch (error) {
      console.error(error);
      setError('Error al cargar los datos');
      setLoading(false);
    }
  };


  const handleKeyPress = async (event) => {
    if (event.key === 'Enter') {
      setLoading(true);
      const data = { cadena: searchTerm };
      try {
        const respuesta = await axios.post('/api/embarcaciones/buscar', data);
        setEmbarcaciones(Array.isArray(respuesta.data.data) ? respuesta.data.data : []);
        setError('');
      } catch (error) {
        console.error(error);
        setError('Error al realizar la búsqueda');
      }
      setLoading(false);
    }
  };

  const handleSelectAll = (e) => {
    const newEmbarcaciones = embarcaciones.map((embarcacion) => ({
      ...embarcacion,
      isSelected: e.target.checked,
    }));
    setEmbarcaciones(newEmbarcaciones);
  };

  const handleSelectOne = (index) => {
    const newEmbarcaciones = [...embarcaciones];
    newEmbarcaciones[index].isSelected = !newEmbarcaciones[index].isSelected;
    setEmbarcaciones(newEmbarcaciones);
  };

  const handleEnable = async () => {
    setLoadingAction(true);
    const selectedEmbarcaciones = embarcaciones.filter((embarcacion) => embarcacion.isSelected);
    try {
      for (const embarcacion of selectedEmbarcaciones) {
        await axios.put(`/api/embarcaciones/habilitar/${embarcacion.id_embarcacion}`);
      }
      fetchDataEmbarcaciones();
    } catch (error) {
      console.error(error);
      setError('Error al habilitar embarcaciones');
    } finally {
      setLoadingAction(false);
    }
  };

  const handleDisable = async () => {
    setLoadingAction(true);
    const selectedEmbarcaciones = embarcaciones.filter((embarcacion) => embarcacion.isSelected);
    try {
      for (const embarcacion of selectedEmbarcaciones) {
        await axios.delete('/api/embarcaciones/eliminar', {
          data: { id_embarcacion: embarcacion.id_embarcacion },
        });
      }
      fetchDataEmbarcaciones();
    } catch (error) {
      console.error(error);
      setError('Error al deshabilitar embarcaciones');
    } finally {
      setLoadingAction(false);
    }
  };

  const handleEdit = (id) => {
    navigate(`/boats/editar/${id}`);
  };

  return (
    <div className="embarcacion-management">
      <h1>Gestión de Embarcaciones</h1>

      <div className="search-box">
        <input
          type="text"
          placeholder="Buscar embarcaciones por No matrícula o nombre"
          className="search-input"
          value={searchTerm}
          onChange={handleSearchChange}
          onKeyPress={handleKeyPress}
        />
        <FaSearch className="search-icon" />
      </div>

      <div className="buttons">
        <button onClick={() => navigate('/boats/crear')}>Crear</button>
        <button onClick={handleEnable}>Habilitar</button>
        <button onClick={handleDisable}>Deshabilitar</button>
      </div>
      <div className="table-container">
        <table>
          <thead>
            <tr>
              <th>
                <input type="checkbox" onChange={handleSelectAll} />
              </th>
              <th>Nombre</th>
              <th>No Matricula</th>
              <th>Carga (Tn)</th>
              <th>Tripulación</th>
              <th>Contacto</th>
              <th>Estado</th>
              <th>Modificar</th>
            </tr>
          </thead>
          <tbody>
            {error ? (
              <tr>
                <td colSpan="8">{error}</td>
              </tr>
            ) : loading ? (
              <tr>
                <td colSpan="8" style={{ textAlign: 'center', padding: '20px' }}>
                  <div className="loading-container">
                    <CircularProgress size={50} />
                    <p>Cargando...</p>
                  </div>
                </td>
              </tr>
            ) : embarcaciones.length > 0 ? (
              embarcaciones.map((embarcacion, index) => (
                <tr key={embarcacion.id_embarcacion}>
                  <td>
                    <input
                      type="checkbox"
                      checked={embarcacion.isSelected || false}
                      onChange={() => handleSelectOne(index)}
                    />
                  </td>
                  <td>{embarcacion.nombres}</td>
                  <td>{embarcacion.matricula}</td>
                  <td>{embarcacion.carga}</td>
                  <td>{embarcacion.tripulacion}</td>
                  <td>{embarcacion.celular}</td>
                  <td>
                    {embarcacion.activo ? (
                      <div className="status active">Activo</div>
                    ) : (
                      <div className="status inactive">Inactivo</div>
                    )}
                  </td>
                  <td>
                    <FaPencilAlt color="#007BFF" cursor="pointer" onClick={() => handleEdit(embarcacion.id_embarcacion)} />
                  </td>
                </tr>
              ))
            ) : (
              <tr>
                <td colSpan="8" style={{ textAlign: 'center' }}>No se encontraron embarcaciones</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {loadingAction && (
        <div className="modal">
          <div className="modal-content">
            <h2>Actualizando estado...</h2>
          </div>
        </div>
      )}
    </div>
  );
};

export default EmbarcacionesManagement;
