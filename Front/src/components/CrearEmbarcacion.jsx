import React, { useState, useRef, useEffect } from 'react';
import axios from 'axios';
import { FaArrowLeft, FaPen, FaCheckCircle } from 'react-icons/fa';
import { useNavigate } from 'react-router-dom';
import './CrearEmbarcacion.css';
import alertIcon from '../assets/alerta.png';
import defaultPhotoUrl from '../assets/embarcacion.png';

const CrearEmbarcacion = () => {
  const [embarcacion, setEmbarcacion] = useState({
    matricula: '',
    nombres: '',
    celular: '',
    tripulacion: '',
    carga: ''
  });
  const [file, setFile] = useState(null);
  const [preview, setPreview] = useState(defaultPhotoUrl);
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(false);
  const [error, setError] = useState('');
  const [isFormValid, setIsFormValid] = useState(false);
  const fileInputRef = useRef(null);
  const navigate = useNavigate();

  useEffect(() => {
    const isValid = Object.values(embarcacion).every(value => value.trim() !== '');
    setIsFormValid(isValid);
  }, [embarcacion]);

  const handleChange = (e) => {
    setEmbarcacion({
      ...embarcacion,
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
  
    const representanteId = localStorage.getItem('representanteId');
  
    const embarcacionData = {
      ...embarcacion,
      representanteId: representanteId // Asegúrate de que esto se envíe correctamente
    };
  
    console.log("Embarcacion Data:", embarcacionData);  // Agrega esta línea para verificar la estructura
  
    const formData = new FormData();
    formData.append('embarcacion', new Blob([JSON.stringify(embarcacionData)], { type: 'application/json' }));
    formData.append('file', photoFile);
  
    try {
      const response = await axios.post('/api/embarcaciones', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      });
      if (response.data.success) {
        setLoading(false);
        setSuccess(true);
        setTimeout(() => {
          setSuccess(false);
          navigate('/boats');
        }, 2000);
      } else {
        setError(response.data.reason);
        setLoading(false);
      }
    } catch (error) {
      console.error(error);
      if (error.response) {
        setError(error.response.data.reason || 'Error inesperado');
      } else if (error.request) {
        setError('No se recibió respuesta del servidor');
      } else {
        setError('Error al configurar la solicitud');
      }
      setLoading(false);
    }
  };
  


  const handleCloseErrorModal = () => {
    setError('');
  };

  return (
    <div className="embarcacion-management">
      <div className="header">
        <div className="back-button" onClick={() => navigate('/boats')}>
          <FaArrowLeft size={20} />
        </div>
        <h1>Creación de Embarcaciones</h1>
      </div>

      <form className="create-embarcacion-container" onSubmit={handleSubmit}>
        <div className="create-embarcacion-photo-upload">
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
          <div className="create-embarcacion-input-group2">
            <label htmlFor="matricula">Matrícula</label>
            <input type="text" id="matricula" name="matricula" value={embarcacion.matricula} onChange={handleChange} />
          </div>
          <div className="create-embarcacion-input-group2">
            <label htmlFor="nombres">Nombres</label>
            <input type="text" id="nombres" name="nombres" value={embarcacion.nombres} onChange={handleChange} />
          </div>
          <div className="create-embarcacion-input-group2">
            <label htmlFor="celular">Celular</label>
            <input type="tel" id="celular" name="celular" value={embarcacion.celular} onChange={handleChange} />
          </div>
          <div className="create-embarcacion-input-group2">
            <label htmlFor="tripulacion">Tripulación</label>
            <input type="number" id="tripulacion" name="tripulacion" value={embarcacion.tripulacion} onChange={handleChange} />
          </div>
          <div className="create-embarcacion-input-group2">
            <label htmlFor="carga">Carga</label>
            <input type="number" id="carga" name="carga" value={embarcacion.carga} onChange={handleChange} />
          </div>
          <div className="create-embarcacion-buttons">
            <button type="submit" className={isFormValid ? "button-enabled" : "button-disabled"} disabled={!isFormValid}>Guardar</button>
          </div>
        </div>
      </form>

      {loading && (
        <div className="modal">
          <div className="modal-content">
            <h2>Cargando...</h2>
          </div>
        </div>
      )}

      {success && (
        <div className="modal">
          <div className="modal-content success">
            <FaCheckCircle size={50} color="green" />
            <h2>Creado correctamente</h2>
          </div>
        </div>
      )}

      {error && (
        <div className="modal">
          <div className="modal-content">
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

export default CrearEmbarcacion;
