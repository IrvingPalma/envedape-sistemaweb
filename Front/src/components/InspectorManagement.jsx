import React, { useState, useEffect } from 'react';
import axios from 'axios';
import CircularProgress from '@mui/material/CircularProgress';
import './InspectorManagement.css';
import { FaPencilAlt } from 'react-icons/fa';
import { FaSearch } from 'react-icons/fa';
import { useNavigate } from 'react-router-dom';

const InspectorManagement = () => {
  const [inspectors, setInspectors] = useState([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [loading, setLoading] = useState(true);
  const [loadingAction, setLoadingAction] = useState(false); // Estado para el modal de carga durante habilitar/deshabilitar
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    fetchDataInspectores();
  }, []);

  const handleSearchChange = (event) => {
    setSearchTerm(event.target.value);
  };

  const handleSelectAll = (e) => {
    const newInspectores = inspectors.map(inspector => ({
      ...inspector,
      isSelected: e.target.checked
    }));
    setInspectors(newInspectores);
  };

  const handleKeyPress = async (event) => {
    if (event.key === 'Enter') {
      setLoading(true);
      const data = { cadena: searchTerm };
      try {
        const respuesta = await axios.post("/api/inspectores/buscar", data);
        setInspectors(Array.isArray(respuesta.data.data) ? respuesta.data.data : []);
        setError('');
      } catch (error) {
        console.error(error);
        setError('Error al realizar la búsqueda');
      }
      setLoading(false);
    }
  };

  const fetchDataInspectores = async () => {
    try {
      const respuesta = await axios.get("/api/inspectores");
      setInspectors(Array.isArray(respuesta.data) ? respuesta.data : []);
      setLoading(false);
    } catch (error) {
      console.error(error);
      setError('Error al cargar los datos');
      setLoading(false);
    }
  };

  const handleSelectOne = (index) => {
    const newInspectores = [...inspectors];
    newInspectores[index].isSelected = !newInspectores[index].isSelected;
    setInspectors(newInspectores);
  };

  const handleEnable = async () => {
    setLoadingAction(true);
    const selectedInspectors = inspectors.filter(inspector => inspector.isSelected);
    try {
      for (const inspector of selectedInspectors) {
        await axios.put(`/api/inspectores/habilitar/${inspector.id_inspector}`);
      }
      fetchDataInspectores();
    } catch (error) {
      console.error(error);
      setError('Error al habilitar inspectores');
    } finally {
      setLoadingAction(false);
    }
  };

  const handleDisable = async () => {
    setLoadingAction(true);
    const selectedInspectors = inspectors.filter(inspector => inspector.isSelected);
    try {
      for (const inspector of selectedInspectors) {
        await axios.delete("/api/inspectores/eliminar", {
          data: { id_inspector: inspector.id_inspector }
        });
      }
      fetchDataInspectores();
    } catch (error) {
      console.error(error);
      setError('Error al deshabilitar inspectores');
    } finally {
      setLoadingAction(false);
    }
  };

  const handleEdit = (id) => {
    navigate(`/inspectors/editar/${id}`);
  };

  return (
    <div className="inspector-management">
      <h1>Gestión de Inspectores</h1>
      <div className="search-box">
        <input
          type="text"
          placeholder="Buscar inspectores por Nombre o DNI"
          className="search-input"
          value={searchTerm}
          onChange={handleSearchChange}
          onKeyPress={handleKeyPress}
        />
        <FaSearch className="search-icon" />
      </div>
      <div className="buttons">
        <button onClick={() => navigate('/inspectors/crear')}>Crear</button>
        <button onClick={handleEnable}>Habilitar</button>
        <button onClick={handleDisable}>Deshabilitar</button>
      </div>
      <div className="table-container">
        <table>
          <thead>
            <tr>
              <th>
                <input
                  type="checkbox"
                  onChange={handleSelectAll}
                />
              </th>
              <th>Nombre</th>
              <th>Apellidos</th>
              <th>DNI</th>
              <th>Correo</th>
              <th>Celular</th>
              <th>Estado</th>
              <th>Modificar</th>
            </tr>
          </thead>
          <tbody>
            {error ? (
              <tr><td colSpan="8">{error}</td></tr>
            ) : loading ? (
              <tr>
                <td colSpan="8" style={{ textAlign: 'center', padding: '20px' }}>
                  <div className="loading-container">
                    <CircularProgress size={50} />
                    <p>Cargando...</p>
                  </div>
                </td>
              </tr>
            ) : (
              inspectors.length > 0 ? (
                inspectors.map((inspector, index) => (
                  <tr key={inspector.id_inspector}>
                    <td>
                      <input
                        type="checkbox"
                        checked={inspector.isSelected || false}
                        onChange={() => handleSelectOne(index)}
                      />
                    </td>
                    <td>{inspector.nombres}</td>
                    <td>{inspector.apellidoPaterno} {inspector.apellidoMaterno}</td>
                    <td>{inspector.dni}</td>
                    <td>{inspector.correo}</td>
                    <td>{inspector.celular}</td>
                    <td>
                      {inspector.activo ? (
                        <div className="status active">Activo</div>
                      ) : (
                        <div className="status inactive">Inactivo</div>
                      )}
                    </td>
                    <td>
                      <FaPencilAlt color="#007BFF" cursor="pointer" onClick={() => handleEdit(inspector.id_inspector)} />
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan="8" style={{ textAlign: 'center' }}>No se encontraron inspectores</td>
                </tr>
              )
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

export default InspectorManagement;
