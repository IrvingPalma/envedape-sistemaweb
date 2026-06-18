import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  TextField,
  CircularProgress
} from '@mui/material';
import axios from 'axios';
import './Reports.css';
import inspectionsImage from '../assets/inspections.jpg';
import finesImage from '../assets/fines.jpg';

const Reports = () => {
  const navigate = useNavigate();
  const [openInspections, setOpenInspections] = useState(false);
  const [openFines, setOpenFines] = useState(false);
  const [loading, setLoading] = useState(false);
  const [fechaInicio, setFechaInicio] = useState('');
  const [fechaFin, setFechaFin] = useState('');
  const [dniInspector, setDniInspector] = useState('');
  const [matricula, setMatricula] = useState('');
  const [error, setError] = useState('');

  const handleOpenInspections = () => {
    setOpenInspections(true);
  };

  const handleCloseInspections = () => {
    setOpenInspections(false);
    setError('');
  };

  const handleOpenFines = () => {
    setOpenFines(true);
  };

  const handleCloseFines = () => {
    setOpenFines(false);
    setError('');
  };

  const handleGenerateReportInspections = async () => {
    if (!fechaInicio || !fechaFin) {
      setError('Por favor, complete todos los campos obligatorios.');
      return;
    }

    setLoading(true);
    setError('');

    try {
      const representanteId = localStorage.getItem('representanteId');
      const params = {
        fechaInicio,
        fechaFin,
        representanteId,
      };

      if (dniInspector) {
        params.dniInspector = dniInspector;
      }

      const response = await axios.get('/api/reportes/inspecciones', {
        params,
        responseType: 'blob' // importante para manejar el PDF
      });

      // Crear un enlace para descargar el PDF
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', 'reporte_inspecciones.pdf');
      document.body.appendChild(link);
      link.click();
    } catch (error) {
      console.error('Error al generar el reporte', error);
      setError('Error al generar el reporte. Por favor, intente nuevamente.');
    } finally {
      setLoading(false);
      handleCloseInspections();
    }
  };

  const handleGenerateReportFines = async () => {
    if (!fechaInicio || !fechaFin) {
      setError('Por favor, complete todos los campos obligatorios.');
      return;
    }

    setLoading(true);
    setError('');

    try {
      const representanteId = localStorage.getItem('representanteId');
      const params = {
        fechaInicio,
        fechaFin,
        representanteId,
      };

      if (matricula) {
        params.matricula = matricula;
      }

      const response = await axios.get('/api/reportes/multas', {
        params,
        responseType: 'blob' // importante para manejar el PDF
      });

      // Crear un enlace para descargar el PDF
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', 'reporte_multas.pdf');
      document.body.appendChild(link);
      link.click();
    } catch (error) {
      console.error('Error al generar el reporte', error);
      setError('Error al generar el reporte. Por favor, intente nuevamente.');
    } finally {
      setLoading(false);
      handleCloseFines();
    }
  };

  return (
    <div className="reports">
      <h1>Reportes</h1>
      <div className="report-buttons">
        <div className="report-button" onClick={handleOpenInspections}>
          <img src={inspectionsImage} alt="Inspecciones" />
          <div className="report-info">
            <span>Inspecciones</span>
            <p>Reporte detallado de todas las inspecciones realizadas por los inspectores.</p>
          </div>
        </div>
        <div className="report-button" onClick={handleOpenFines}>
          <img src={finesImage} alt="Multas" />
          <div className="report-info">
            <span>Multas</span>
            <p>Reporte detallado de todas las multas aplicadas a las embarcaciones.</p>
          </div>
        </div>
      </div>

      {/* Modal para generar reporte de inspecciones */}
      <Dialog open={openInspections} onClose={handleCloseInspections}>
        <DialogTitle>Generar Reporte de Inspecciones</DialogTitle>
        <DialogContent>
          <TextField
            margin="dense"
            label="Fecha Inicio"
            type="date"
            fullWidth
            value={fechaInicio}
            onChange={(e) => setFechaInicio(e.target.value)}
            InputLabelProps={{
              shrink: true
            }}
          />
          <TextField
            margin="dense"
            label="Fecha Fin"
            type="date"
            fullWidth
            value={fechaFin}
            onChange={(e) => setFechaFin(e.target.value)}
            InputLabelProps={{
              shrink: true
            }}
          />
          <TextField
            margin="dense"
            label="DNI Inspector (Opcional)"
            type="text"
            fullWidth
            value={dniInspector}
            onChange={(e) => setDniInspector(e.target.value)}
          />
          {error && <p className="error-message">{error}</p>}
        </DialogContent>
        <DialogActions>
          <Button onClick={handleCloseInspections} className="button-secondary">Cancelar</Button>
          <Button onClick={handleGenerateReportInspections} className="button-primary" disabled={loading}>
            {loading ? <CircularProgress size={24} /> : 'Generar'}
          </Button>
        </DialogActions>
      </Dialog>

      {/* Modal para generar reporte de multas */}
      <Dialog open={openFines} onClose={handleCloseFines}>
        <DialogTitle>Generar Reporte de Multas</DialogTitle>
        <DialogContent>
          <TextField
            margin="dense"
            label="Fecha Inicio"
            type="date"
            fullWidth
            value={fechaInicio}
            onChange={(e) => setFechaInicio(e.target.value)}
            InputLabelProps={{
              shrink: true
            }}
          />
          <TextField
            margin="dense"
            label="Fecha Fin"
            type="date"
            fullWidth
            value={fechaFin}
            onChange={(e) => setFechaFin(e.target.value)}
            InputLabelProps={{
              shrink: true
            }}
          />
          <TextField
            margin="dense"
            label="Matrícula (Opcional)"
            type="text"
            fullWidth
            value={matricula}
            onChange={(e) => setMatricula(e.target.value)}
          />
          {error && <p className="error-message">{error}</p>}
        </DialogContent>
        <DialogActions>
          <Button onClick={handleCloseFines} className="button-secondary">Cancelar</Button>
          <Button onClick={handleGenerateReportFines} className="button-primary" disabled={loading}>
            {loading ? <CircularProgress size={24} /> : 'Generar'}
          </Button>
        </DialogActions>
      </Dialog>
    </div>
  );
};

export default Reports;
