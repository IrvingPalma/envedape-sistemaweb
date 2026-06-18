import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useParams, useNavigate } from 'react-router-dom';
import { FaArrowLeft, FaDownload } from 'react-icons/fa';
import './MultaDetail.css';

const MultaDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [multa, setMulta] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchMultaDetail();
  }, []);

  const fetchMultaDetail = async () => {
    try {
      const response = await axios.get(`/api/multas/detalle/${id}`);
      setMulta(response.data);
      setLoading(false);
    } catch (error) {
      console.error(error);
      setError('Error al cargar los detalles de la multa');
      setLoading(false);
    }
  };

  const downloadImage = async () => {
    const image = await fetch(multa.fotoUrl);
    const imageBlob = await image.blob();
    const imageURL = URL.createObjectURL(imageBlob);

    const link = document.createElement('a');
    link.href = imageURL;
    link.setAttribute('download', `Evidencia_${multa.codigo}.jpg`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  return (
    <div className="content">
      <div className="multa-detail">
        <div className="header">
          <div className="back-button" onClick={() => navigate(-1)}>
            <FaArrowLeft size={20} />
          </div>
          <h1>Detalle de Multa</h1>
        </div>

        {loading ? (
          <div className="modal">
            <div className="modal-content">
              <h2>Cargando...</h2>
            </div>
          </div>
        ) : error ? (
          <div>{error}</div>
        ) : (
          <div className="detalle-container">
            <div className="left-column">
              <section className="detalle-section multa-section">
                <h2>Información de Multa</h2>
                <div className="detalle-section-content">
                  <div className="detalle-info">
                    <p><strong>Código: </strong>{multa.codigo}</p>
                    <p><strong>Fecha: </strong>{multa.fechaEmision}</p>
                    <p><strong>Hora: </strong>{multa.horaEmision}</p>
                    <p><strong>Monto: </strong>{multa.monto}</p>
                    <p><strong>Motivo: </strong>{multa.motivo}</p>
                    <p><strong>Peso de la Pesca: </strong>{multa.pescaPeso}</p>
                  </div>
                  <div className="detalle-img-rect">
                    <img src={multa.fotoUrl} alt="Evidencia" />
                    <button className="download-button" onClick={downloadImage}>
                      <FaDownload style={{ marginRight: '8px' }} />
                      Descargar Imagen
                    </button>
                  </div>
                </div>
              </section>
            </div>
            <div className="right-column">
              <section className="detalle-section">
                <h2>Inspector Responsable</h2>
                <div className="detalle-section-content">
                  <div className="detalle-img">
                    <img src={multa.inspectorFotoUrl} alt="Inspector" />
                  </div>
                  <div className="detalle-info">
                    <p><strong>DNI: </strong>{multa.dniInspector}</p>
                    <p><strong>Nombres: </strong>{multa.inspectorNombres}</p>
                    <p><strong>Apellido Paterno: </strong>{multa.inspectorApellidoPaterno}</p>
                    <p><strong>Apellido Materno: </strong>{multa.inspectorApellidoMaterno}</p>
                    <p><strong>Celular: </strong>{multa.inspectorCelular}</p>
                    <p><strong>Correo: </strong>{multa.inspectorCorreo}</p>
                  </div>
                </div>
              </section>

              <section className="detalle-section">
                <h2>Embarcación Infractora</h2>
                <div className="detalle-section-content">
                  <div className="detalle-img">
                    <img src={multa.embarcacionFotoUrl} alt="Embarcación" />
                  </div>
                  <div className="detalle-info">
                    <p><strong>Nombre: </strong>{multa.embarcacionNombres}</p>
                    <p><strong>Matrícula: </strong>{multa.matriculaEmbarcacion}</p>
                    <p><strong>Celular: </strong>{multa.embarcacionCelular}</p>
                  </div>
                </div>
              </section>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default MultaDetail;
