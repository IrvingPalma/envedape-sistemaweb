import React, { useState, useRef, useEffect } from 'react';
import axios from 'axios';
import { FaArrowLeft, FaPen, FaCheckCircle } from 'react-icons/fa';
import { useNavigate } from 'react-router-dom';
import './CrearInspector.css';
import alertIcon from '../assets/alerta.png';
import defaultPhotoUrl from '../assets/inspector.png';

const CrearInspector = () => {
  const [inspector, setInspector] = useState({
    dni: '',
    nombres: '',
    apellidoPaterno: '',
    apellidoMaterno: '',
    celular: '',
    correo: ''
  });
  const [embarcaciones, setEmbarcaciones] = useState([]);
  const [selectedEmbarcaciones, setSelectedEmbarcaciones] = useState([]);
  const [file, setFile] = useState(null);
  const [preview, setPreview] = useState(defaultPhotoUrl);
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(false);
  const [error, setError] = useState('');
  const [isFormValid, setIsFormValid] = useState(false);
  const fileInputRef = useRef(null);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchEmbarcaciones = async () => {
      const representanteId = localStorage.getItem('representanteId');
      try {
        const response = await axios.get(`/api/embarcaciones/representante/${representanteId}`);
        setEmbarcaciones(response.data);
      } catch (error) {
        console.error('Error al cargar las embarcaciones', error);
      }
    };

    fetchEmbarcaciones();
  }, []);

  useEffect(() => {
    const isValid = Object.values(inspector).every(value => value.trim() !== '');
    setIsFormValid(isValid);
  }, [inspector]);

  const handleChange = (e) => {
    setInspector({
      ...inspector,
      [e.target.name]: e.target.value
    });
  };

  const handleFileChange = (e) => {
    const file = e.target.files[0];
    setFile(file);

    const reader = new FileReader();
    reader.onloadend = () => {
      setPreview(reader.result);
    };
    reader.readAsDataURL(file);
  };

  const handleSelectEmbarcacion = (id) => {
    setSelectedEmbarcaciones((prevSelected) =>
      prevSelected.includes(id)
        ? prevSelected.filter((embarcacionId) => embarcacionId !== id)
        : [...prevSelected, id]
    );
  };

  const getDefaultPhotoBlob = async () => {
    try {
      const response = await fetch(defaultPhotoUrl);
      if (!response.ok) {
        throw new Error('Network response was not ok');
      }
      const blob = await response.blob();
      return new File([blob], 'default-photo.png', { type: 'image/png' });
    } catch (error) {
      console.error('Error fetching the default photo:', error);
      throw error;
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
  
    let photoFile = file;
    if (!photoFile) {
      try {
        photoFile = await getDefaultPhotoBlob();
      } catch (error) {
        setError('Error al cargar la imagen predeterminada');
        setLoading(false);
        return;
      }
    }
  
    const inspectorData = {
      ...inspector,
      representanteId: localStorage.getItem('representanteId')
    };
  
    const formData = new FormData();
    formData.append('inspector', new Blob([JSON.stringify(inspectorData)], { type: 'application/json' }));
    formData.append('file', photoFile);
    formData.append('embarcacionesIds', new Blob([JSON.stringify(selectedEmbarcaciones)], { type: 'application/json' }));
  
    try {
      const response = await axios.post('/api/inspectores', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      });
      if (response.data.success) {
        setLoading(false);
        setSuccess(true);
        setTimeout(() => {
          setSuccess(false);
          navigate('/inspectors');
        }, 2000);
      } else {
        setError(response.data.reason);
        setLoading(false);
      }
    } catch (error) {
      if (error.response && error.response.data && error.response.data.reason) {
        setError(error.response.data.reason);
      } else {
        setError('Error inesperado');
      }
      setLoading(false);
    }
  };
  
  const handleCloseErrorModal = () => {
    setError('');
  };

  return (
    <div className="inspector-management">
      <div className="header">
        <div className="back-button" onClick={() => navigate('/inspectors')}>
          <FaArrowLeft size={20} />
        </div>
        <h1>Creación de Inspectores</h1>
      </div>

      <div className="create-inspector-content">
        <form className="create-inspector-container" onSubmit={handleSubmit}>
          <div className="create-inspector-photo-upload">
            <label htmlFor="foto">
              {preview ? (
                <img src={preview} alt="Preview" className="photo-preview" />
              ) : (
                <div className="photo-placeholder"></div>
              )}
              <input
                type="file"
                id="foto"
                name="foto"
                accept="image/*"
                ref={fileInputRef}
                style={{ display: 'none' }}
                onChange={handleFileChange}
              />
            </label>
            <div className="edit-icon" onClick={() => fileInputRef.current.click()}>
              <FaPen size={20} />
            </div>
          </div>
          <div>
            <div className="create-inspector-input-group">
              <label htmlFor="dni">DNI</label>
              <input type="text" id="dni" name="dni" value={inspector.dni} onChange={handleChange} />
            </div>
            <div className="create-inspector-input-group">
              <label htmlFor="nombres">Nombres</label>
              <input type="text" id="nombres" name="nombres" value={inspector.nombres} onChange={handleChange} />
            </div>
            <div className="create-inspector-input-group">
              <label htmlFor="apellidoPaterno">Apellido Paterno</label>
              <input type="text" id="apellidoPaterno" name="apellidoPaterno" value={inspector.apellidoPaterno} onChange={handleChange} />
            </div>
            <div className="create-inspector-input-group">
              <label htmlFor="apellidoMaterno">Apellido Materno</label>
              <input type="text" id="apellidoMaterno" name="apellidoMaterno" value={inspector.apellidoMaterno} onChange={handleChange} />
            </div>
            <div className="create-inspector-input-group">
              <label htmlFor="celular">Celular</label>
              <input type="tel" id="celular" name="celular" value={inspector.celular} onChange={handleChange} />
            </div>
            <div className="create-inspector-input-group">
              <label htmlFor="correo">Correo</label>
              <input type="email" id="correo" name="correo" value={inspector.correo} onChange={handleChange} />
            </div>
            <div className="create-inspector-buttons">
              <button type="submit" className={isFormValid ? "button-enabled" : "button-disabled"} disabled={!isFormValid}>Guardar</button>
            </div>
          </div>
        </form>

        <div className="embarcaciones-list">
          <h2>Asigne Embarcaciones</h2>
          <div className="cards-container">
            {embarcaciones.map((embarcacion) => (
              <div 
                key={embarcacion.id_embarcacion} 
                className={`card ${selectedEmbarcaciones.includes(embarcacion.id_embarcacion) ? 'selected' : ''}`} 
                onClick={() => handleSelectEmbarcacion(embarcacion.id_embarcacion)}
              >
                <img src={embarcacion.imageUrl} alt={embarcacion.nombres} className="card-image" />
                <div className="card-content">
                  <h3>{embarcacion.nombres}</h3>
                  <p>Matrícula: {embarcacion.matricula}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {loading && (
        <div className="modalI">
          <div className="modal-contentI">
            <h2>Cargando...</h2>
          </div>
        </div>
      )}

      {success && (
        <div className="modalI">
          <div className="modal-contentI success">
            <FaCheckCircle size={50} color="green" />
            <h2>Inspector creado correctamente</h2>
          </div>
        </div>
      )}

      {error && (
        <div className="modalI">
          <div className="modal-contentI">
            <img src={alertIcon} alt="Alerta" className="alert-icon" />
            <h2>Alerta</h2>
            <p>{error}</p> 
            <div className="modal-buttons">
              <button onClick={handleCloseErrorModal}>Aceptar</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default CrearInspector;
