import React, { useState, useEffect, useRef } from 'react';
import axios from 'axios';
import { FaArrowLeft, FaPen, FaCheckCircle } from 'react-icons/fa';
import { useNavigate, useParams } from 'react-router-dom';
import { DragDropContext, Droppable, Draggable } from 'react-beautiful-dnd';
import './EditarInspector.css';

const EditarInspector = () => {
  const { id } = useParams(); 
  const [inspector, setInspector] = useState({
    dni: '',
    nombres: '',
    apellidoPaterno: '',
    apellidoMaterno: '',
    celular: '',
    correo: ''
  });
  const [file, setFile] = useState(null);
  const [preview, setPreview] = useState(null);
  const [loading, setLoading] = useState(false);
  const [loadingData, setLoadingData] = useState(true); 
  const [loadingEmbarcaciones, setLoadingEmbarcaciones] = useState(true); 
  const [success, setSuccess] = useState(false);
  const [allEmbarcaciones, setAllEmbarcaciones] = useState([]);
  const [assignedEmbarcaciones, setAssignedEmbarcaciones] = useState([]);
  const fileInputRef = useRef(null);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchInspector = async () => {
      try {
        const response = await axios.get(`/api/inspectores/${id}`);
        const data = response.data;
        setInspector(data);
        setPreview(`${data.imageUrl}?timestamp=${new Date().getTime()}`); 
        setLoadingData(false); 
      } catch (error) {
        console.error('Error al cargar los datos del inspector', error);
        setLoadingData(false); 
      }
    };

    const fetchEmbarcaciones = async () => {
      try {
        const [allResponse, assignedResponse] = await Promise.all([
          axios.get(`/api/embarcaciones`),
          axios.get(`/api/embarcaciones/inspector/${id}`)
        ]);

        const assignedIds = new Set(assignedResponse.data.map(e => e.id_embarcacion));
        const availableEmbarcaciones = allResponse.data.filter(e => !assignedIds.has(e.id_embarcacion));

        setAllEmbarcaciones(availableEmbarcaciones);
        setAssignedEmbarcaciones(assignedResponse.data);
        setLoadingEmbarcaciones(false);
      } catch (error) {
        console.error('Error al cargar las embarcaciones', error);
        setLoadingEmbarcaciones(false);
      }
    };

    fetchInspector();
    fetchEmbarcaciones();
  }, [id]);

  const handleDragEnd = (result) => {
    if (!result.destination) return;

    const sourceList = result.source.droppableId === 'assignedEmbarcaciones' ? [...assignedEmbarcaciones] : [...allEmbarcaciones];
    const destinationList = result.destination.droppableId === 'assignedEmbarcaciones' ? [...assignedEmbarcaciones] : [...allEmbarcaciones];

    const [movedItem] = sourceList.splice(result.source.index, 1);
    destinationList.splice(result.destination.index, 0, movedItem);

    if (result.source.droppableId === 'assignedEmbarcaciones' && result.destination.droppableId === 'allEmbarcaciones') {
      setAssignedEmbarcaciones(sourceList);
      setAllEmbarcaciones(destinationList);
    } else if (result.source.droppableId === 'allEmbarcaciones' && result.destination.droppableId === 'assignedEmbarcaciones') {
      setAssignedEmbarcaciones(destinationList);
      setAllEmbarcaciones(sourceList);
    }
  };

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

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
  
    const inspectorClone = { ...inspector };
    if (typeof inspectorClone.representante === 'number') {
        inspectorClone.representante = { id_representante: inspectorClone.representante };
    }
  
    const formData = new FormData();
    formData.append('inspector', new Blob([JSON.stringify(inspectorClone)], { type: 'application/json' }));
    if (file) {
        formData.append('file', file);
    }
    formData.append('assignedEmbarcaciones', new Blob([JSON.stringify(assignedEmbarcaciones.map(e => e.id_embarcacion))], { type: 'application/json' }));
  
    console.log("FormData:", formData);
    for (let pair of formData.entries()) {
        console.log(pair[0] + ': ' + pair[1]);
    }
  
    try {
        const response = await axios.put(`/api/inspectores/${id}`, formData, {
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
            console.error(response.data.reason);
            setLoading(false);
        }
    } catch (error) {
        console.error('Error al actualizar el inspector', error.response);
        setLoading(false);
    }
  };
  

  
  
  
  
  

  return (
    <div className="editar-inspector-management">
      <div className="editar-inspector-header">
        <div className="editar-inspector-back-button" onClick={() => navigate('/inspectors')}>
          <FaArrowLeft size={20} />
        </div>
        <h1>Editar Inspector</h1>
      </div>

      <div className="editar-inspector-content">
        {loadingData || loading ? (
          <div className="editar-inspector-modal">
            <div className="editar-inspector-modal-content">
              <h2>Cargando...</h2>
            </div>
          </div>
        ) : (
          <form className="editar-inspector-container" onSubmit={handleSubmit}>
            <div className="editar-inspector-photo-upload">
              <label htmlFor="foto">
                {preview ? (
                  <img src={preview} alt="Preview" className="editar-inspector-photo-preview" />
                ) : (
                  <div className="editar-inspector-photo-placeholder"></div>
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
              <div className="editar-inspector-edit-icon" onClick={() => fileInputRef.current.click()}>
                <FaPen size={20} />
              </div>
            </div>
            <div className="editar-inspector-inputs">
              <div className="editar-inspector-input-group">
                <label htmlFor="dni">DNI</label>
                <input type="text" id="dni" name="dni" value={inspector.dni} onChange={handleChange} />
              </div>
              <div className="editar-inspector-input-group">
                <label htmlFor="nombres">Nombres</label>
                <input type="text" id="nombres" name="nombres" value={inspector.nombres} onChange={handleChange} />
              </div>
              <div className="editar-inspector-input-group">
                <label htmlFor="apellidoPaterno">Apellido Paterno</label>
                <input type="text" id="apellidoPaterno" name="apellidoPaterno" value={inspector.apellidoPaterno} onChange={handleChange} />
              </div>
              <div className="editar-inspector-input-group">
                <label htmlFor="apellidoMaterno">Apellido Materno</label>
                <input type="text" id="apellidoMaterno" name="apellidoMaterno" value={inspector.apellidoMaterno} onChange={handleChange} />
              </div>
              <div className="editar-inspector-input-group">
                <label htmlFor="celular">Celular</label>
                <input type="tel" id="celular" name="celular" value={inspector.celular} onChange={handleChange} />
              </div>
              <div className="editar-inspector-input-group">
                <label htmlFor="correo">Correo</label>
                <input type="email" id="correo" name="correo" value={inspector.correo} onChange={handleChange} />
              </div>
              <div className="editar-inspector-buttons">
                <button type="submit">Guardar</button>
              </div>
            </div>
          </form>
        )}

        <div className="editar-inspector-embarcaciones-list">
          <h2>Embarcaciones</h2>
          {loadingEmbarcaciones ? (
            <div className="editar-inspector-modal">
              <div className="editar-inspector-modal-content">
                <h2>Cargando...</h2>
              </div>
            </div>
          ) : (
            <DragDropContext onDragEnd={handleDragEnd}>
              <div className="editar-inspector-drag-drop-container">
                <Droppable droppableId="assignedEmbarcaciones">
                  {(provided) => (
                    <div
                      className="editar-inspector-cards-container assigned"
                      {...provided.droppableProps}
                      ref={provided.innerRef}
                    >
                      <h3>Asignadas</h3>
                      {assignedEmbarcaciones.map((embarcacion, index) => (
                        <Draggable key={`assigned-${embarcacion.id_embarcacion}`} draggableId={`assigned-${embarcacion.id_embarcacion}`} index={index}>
                          {(provided) => (
                            <div
                              className="editar-inspector-card"
                              ref={provided.innerRef}
                              {...provided.draggableProps}
                              {...provided.dragHandleProps}
                            >
                              <img src={embarcacion.imageUrl} alt={embarcacion.nombres} className="editar-inspector-card-image" />
                              <div className="editar-inspector-card-content">
                                <h3>{embarcacion.nombres}</h3>
                                <p>Matrícula: {embarcacion.matricula}</p>
                              </div>
                            </div>
                          )}
                        </Draggable>
                      ))}
                      {provided.placeholder}
                    </div>
                  )}
                </Droppable>
                <Droppable droppableId="allEmbarcaciones">
                  {(provided) => (
                    <div
                      className="editar-inspector-cards-container available"
                      {...provided.droppableProps}
                      ref={provided.innerRef}
                    >
                      <h3>Disponibles</h3>
                      {allEmbarcaciones.map((embarcacion, index) => (
                        <Draggable key={`available-${embarcacion.id_embarcacion}`} draggableId={`available-${embarcacion.id_embarcacion}`} index={index}>
                          {(provided) => (
                            <div
                              className="editar-inspector-card"
                              ref={provided.innerRef}
                              {...provided.draggableProps}
                              {...provided.dragHandleProps}
                            >
                              <img src={embarcacion.imageUrl} alt={embarcacion.nombres} className="editar-inspector-card-image" />
                              <div className="editar-inspector-card-content">
                                <h3>{embarcacion.nombres}</h3>
                                <p>Matrícula: {embarcacion.matricula}</p>
                              </div>
                            </div>
                          )}
                        </Draggable>
                      ))}
                      {provided.placeholder}
                    </div>
                  )}
                </Droppable>
              </div>
            </DragDropContext>
          )}
        </div>
      </div>

      {success && (
        <div className="editar-inspector-modal">
          <div className="editar-inspector-modal-content success">
            <FaCheckCircle size={50} color="green" />
            <h2>Actualizado correctamente</h2>
          </div>
        </div>
      )}
    </div>
  );
};

export default EditarInspector;
