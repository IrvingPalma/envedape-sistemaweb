import React from 'react';
import './MultaCard.css'; // Asegúrate de crear este archivo CSS para estilizar las tarjetas.
import defaultPhotoUrl from '../assets/imagen_multa.png';
import { useNavigate } from 'react-router-dom';
import './MultaCard.css';

const MultaCard = ({ multa }) => {

    const navigate = useNavigate();

    const handleCardClick = () => {
      navigate(`/multas/detalle/${multa.id_multa}`);
    };


  return (
    <div className="multa-card" onClick={handleCardClick}>
      <img src={defaultPhotoUrl} alt="Multa" className="multa-image" />
      <div className="multa-info">
        <p><strong>{multa.codigo}</strong></p>
        <p><strong>Fecha de Emisión:</strong> {multa.fechaEmision}</p>
        <p><strong>DNI Inspector:</strong> {multa.dniInspector}</p>
        <p><strong>Matrícula Embarcación:</strong> {multa.matriculaEmbarcacion}</p>
        <p><strong>Monto:</strong> {multa.monto}</p>
      </div>
    </div>
  );
};

export default MultaCard;
