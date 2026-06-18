import React, { useState, useRef, useEffect } from 'react';
import axios from 'axios';
import { FaArrowLeft, FaPen, FaCheckCircle } from 'react-icons/fa';
import { useNavigate, useParams } from 'react-router-dom';
import './EditarEmbarcacion.css';

const EditarEmbarcacion = () => {
  const { id } = useParams();
  const [embarcacion, setEmbarcacion] = useState({
    matricula: '',
    nombres: '',
    celular: '',
    tripulacion: '',
    carga: '',
    representanteId: '', // Asegúrate de incluir este campo
    inspectores: [] // Array de IDs de inspectores
  });
  const [file, setFile] = useState(null);
  const [preview, setPreview] = useState(null);
  const [loading, setLoading] = useState(true);
  const [success, setSuccess] = useState(false);
  const fileInputRef = useRef(null);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchEmbarcacion = async () => {
      try {
        const response = await axios.get(`/api/embarcaciones/${id}`);
        setEmbarcacion(response.data);
        setPreview(`${response.data.imageUrl}?${new Date().getTime()}`); // Forzar actualización de la imagen
        setLoading(false); // Set loading to false after data is fetched
      } catch (error) {
        console.error(error);
        setLoading(false); // Set loading to false even if there's an error
      }
    };
    fetchEmbarcacion();
  }, [id]);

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

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    const formData = new FormData();
    formData.append('embarcacion', new Blob([JSON.stringify(embarcacion)], { type: 'application/json' }));
    if (file) {
      formData.append('file', file);
    }

    // Log the FormData contents
    for (let pair of formData.entries()) {
        console.log(pair[0] + ': ' + pair[1]);
    }

    try {
      const response = await axios.put(`/api/embarcaciones/${id}`, formData, {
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
        console.error(response.data.reason);
        setLoading(false);
      }
    } catch (error) {
      console.error(error);
      setLoading(false);
    }
  };

  return (
    <div className="embarcacion-management">
      <div className="header">
        <div className="back-button" onClick={() => navigate('/boats')}>
          <FaArrowLeft size={20} />
        </div>
        <h1>Edición de Embarcaciones</h1>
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
        <div className="create-embarcacion-inputs">
          <div className="create-embarcacion-input-group">
            <label htmlFor="matricula">No Matricula</label>
            <input type="text" id="matricula" name="matricula" value={embarcacion.matricula} onChange={handleChange} />
          </div>
          <div className="create-embarcacion-input-group">
            <label htmlFor="nombres">Nombres</label>
            <input type="text" id="nombres" name="nombres" value={embarcacion.nombres} onChange={handleChange} />
          </div>
          <div className="create-embarcacion-input-group">
            <label htmlFor="celular">Celular</label>
            <input type="tel" id="celular" name="celular" value={embarcacion.celular} onChange={handleChange} />
          </div>
          <div className="create-embarcacion-input-group">
            <label htmlFor="tripulacion">Tripulación</label>
            <input type="number" id="tripulacion" name="tripulacion" value={embarcacion.tripulacion} onChange={handleChange} />
          </div>
          <div className="create-embarcacion-input-group">
            <label htmlFor="carga">Carga (Tn)</label>
            <input type="number" id="carga" name="carga" value={embarcacion.carga} onChange={handleChange} />
          </div>
          <div className="create-embarcacion">
              <button type="submit">Guardar</button>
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
            <h2>Actualizado correctamente</h2>
          </div>
        </div>
      )}
    </div>
  );
};

export default EditarEmbarcacion;
