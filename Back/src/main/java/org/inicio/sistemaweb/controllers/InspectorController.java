package org.inicio.sistemaweb.controllers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.MessagingException;
import org.inicio.sistemaweb.models.entities.Embarcacion;
import org.inicio.sistemaweb.models.entities.Inspector;
import org.inicio.sistemaweb.models.entities.RepresentanteEntidadPublica;
import org.inicio.sistemaweb.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/inspectores")
public class InspectorController {

    private static final Logger logger = LoggerFactory.getLogger(InspectorController.class);

    @Autowired
    private InspectorServiceImpl service;

    @Autowired
    private StorageService storageService;

    @Autowired
    private PasswordService passwordService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private CodigoRecuperacionService codigoRecuperacionService;

    @Autowired
    private EmbarcacionService embarcacionService;

    @Autowired
    private RepresentanteEntidadPublicaService representanteService;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping
    public ResponseEntity<List<Inspector>> list() {
        List<Inspector> inspectores = service.findAll();
        return ResponseEntity.ok(inspectores);
    }

    @PutMapping("/habilitar/{id}")
    public ResponseEntity<?> enableInspector(@PathVariable Long id) {
        Optional<Inspector> inspectorOptional = service.findById(id);
        if (inspectorOptional.isPresent()) {
            Inspector inspector = inspectorOptional.get();
            if (inspector.getActivo() == 0) {
                inspector.setActivo(1);
                service.update(inspector);
                return ResponseEntity.ok(Map.of("success", true, "message", "Inspector habilitado correctamente"));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Inspector ya está activo"));
            }
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "reason", "Inspector no encontrado"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> show(@PathVariable Long id) {
        Optional<Inspector> inspectorOptional = service.findById(id);
        if (inspectorOptional.isPresent()) {
            return ResponseEntity.ok(inspectorOptional.orElseThrow());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "reason", "Inspector no encontrado"));
        }
    }
    @PostMapping("/recuperar")
    public ResponseEntity<?> recuperarContrasena(@RequestBody Map<String, String> request) {
        String correo = request.get("correo");
        Optional<Inspector> inspectorOptional = service.findByCorreo(correo).stream().findFirst();

        if (inspectorOptional.isPresent()) {
            Inspector inspector = inspectorOptional.get();
            String codigoRecuperacion = passwordService.generateRandomPassword2();

            // Guardar el código de recuperación en la base de datos (por ejemplo, en una columna temporal)
            inspector.setCodigoRecuperacion(codigoRecuperacion);
            service.update2(inspector);
            codigoRecuperacionService.registrar(inspector.getId_inspector());

            // Enviar el correo con el código de recuperación
            String emailBody = "<h1>Recuperación de Contraseña</h1>" +
                    "<p>Su código de recuperación es:</p>" +
                    "<p><strong>Código:</strong> " + codigoRecuperacion + "</p>" +
                    "<p>Utilice este código para cambiar su contraseña en la aplicación.</p>";
            try {
                emailService.sendEmail(correo, "Recuperación de Contraseña - EnVeda.pe", emailBody);
            } catch (MessagingException e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "reason", "Error al enviar el correo electrónico"));
            }

            return ResponseEntity.ok(Map.of("success", true, "message", "Código de recuperación enviado"));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "reason", "Correo no encontrado"));
        }
    }

    @PostMapping("/validar-codigo")
    public ResponseEntity<?> validarCodigo(@RequestBody Map<String, String> request) {
        String correo = request.get("correo");
        String codigoRecuperacion = request.get("codigo");


        Optional<Inspector> inspectorOptional = service.findByCorreo(correo).stream().findFirst();

        if (inspectorOptional.isPresent()) {
            Inspector inspector = inspectorOptional.get();

            if (codigoRecuperacionService.esValido(inspector.getId_inspector(), codigoRecuperacion, inspector.getCodigoRecuperacion())) {
                return ResponseEntity.ok(Map.of("success", true, "message", "Código de recuperación válido"));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Código de recuperación inválido"));
            }
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "reason", "Correo no encontrado"));
        }
    }

    @PostMapping("/cambiar-contrasena")
    public ResponseEntity<?> cambiarContrasena(@RequestBody Map<String, String> request) {
        String correo = request.get("correo");
        String nuevaContrasena = request.get("nuevaContrasena");

        Optional<Inspector> inspectorOptional = service.findByCorreo(correo).stream().findFirst();

        if (inspectorOptional.isPresent()) {
            Inspector inspector = inspectorOptional.get();
                if (!codigoRecuperacionService.esValido(inspector.getId_inspector(), request.get("codigo"), inspector.getCodigoRecuperacion())) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Código de recuperación inválido"));
                }
                if (nuevaContrasena == null || nuevaContrasena.isBlank()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Contraseña vacía"));
                }
                // Cifrar la nueva contraseña y guardarla
                String encodedPassword = passwordService.encodePassword(nuevaContrasena);
                inspector.setContrasena(encodedPassword);
                inspector.setCodigoRecuperacion(null); // Limpiar el código de recuperación
                service.update2(inspector);
                codigoRecuperacionService.borrar(inspector.getId_inspector());

                return ResponseEntity.ok(Map.of("success", true, "message", "Contraseña cambiada con éxito"));

        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "reason", "Correo no encontrado"));
        }
    }


    @PostMapping("/buscar")
    public ResponseEntity<?> buscarInspector(@RequestBody Map<String, String> criterioBusqueda) {
        String cadena = criterioBusqueda.get("cadena");
        List<Inspector> inspectores = service.findByDni(cadena);

        if (inspectores == null || inspectores.isEmpty()) {
            inspectores = service.findByCadena(cadena);
        }

        if (inspectores != null && !inspectores.isEmpty()) {
            return ResponseEntity.ok(Map.of("success", true, "data", inspectores));
        } else {
            return ResponseEntity.ok(Map.of("success", false, "reason", "inspector no encontrado"));
        }
    }

    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<?> create(@RequestPart("inspector") String inspectorJson,
                                    @RequestPart("file") MultipartFile file,
                                    @RequestPart("embarcacionesIds") String embarcacionesIdsJson) {
        Map<String, Object> response = new HashMap<>();

        logger.info("Received inspector JSON: {}", inspectorJson);
        logger.info("Received embarcacionesIds JSON: {}", embarcacionesIdsJson);

        Inspector inspector;
        try {
            inspector = objectMapper.readValue(inspectorJson, Inspector.class);
        } catch (IOException e) {
            logger.error("Error parsing inspector JSON", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Invalid JSON format for inspector"));
        }

        // Verificar si el representante existe
        Long representanteId = inspector.getRepresentanteId();
        if (representanteId != null) {
            Optional<RepresentanteEntidadPublica> representanteOptional = representanteService.findById(representanteId);
            if (!representanteOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Representante no encontrado"));
            }
        }

        // Convertir embarcacionesIdsJson a una lista de Long
        List<Long> embarcacionesIds;
        try {
            embarcacionesIds = objectMapper.readValue(embarcacionesIdsJson, new TypeReference<List<Long>>() {});
        } catch (IOException e) {
            logger.error("Error parsing embarcacionesIds JSON", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Invalid JSON format for embarcaciones IDs"));
        }

        // Verificar si el DNI del inspector ya existe
        List<Inspector> inspectores = service.findByDni(inspector.getDni());
        if (inspectores != null && !inspectores.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "DNI ya existente"));
        }

        // Verificar si el correo del inspector ya existe
        List<Inspector> inspectoresPorCorreo = service.findByCorreo(inspector.getCorreo());
        if (inspectoresPorCorreo != null && !inspectoresPorCorreo.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Correo ya existente"));
        }

        // Generar contraseña y cifrarla
        String rawPassword = passwordService.generateRandomPassword();
        String encodedPassword = passwordService.encodePassword(rawPassword);
        inspector.setContrasena(encodedPassword);
        inspector.setActivo(1);

        // Guardar el inspector sin URL de imagen primero para obtener el ID
        service.save(inspector);

        // Verificar que el ID del inspector se generó correctamente
        if (inspector.getId_inspector() == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "reason", "Failed to generate inspector ID"));
        }

        // Generar el nombre del archivo y subir la imagen
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = "inspectores/" + inspector.getId_inspector() + fileExtension;
        String imageUrl = storageService.uploadFile(file, fileName);
        inspector.setImageUrl(imageUrl);

        // Actualizar el inspector con la URL de la imagen
        service.update(inspector);

        // Actualizar la tabla intermedia inspector_embarcacion
        for (Long embarcacionId : embarcacionesIds) {
            service.addEmbarcacionToInspector(inspector.getId_inspector(), embarcacionId);
        }

        // Enviar el correo electrónico de bienvenida
        String emailBody = "<h1>Bienvenido a la aplicación EnVeda.pe</h1>" +
                "<p>Su cuenta ha sido creada con éxito. Ingrese en la aplicación por medio de su correo y la siguiente contraseña:</p>" +
                "<p><strong>Contraseña:</strong> " + rawPassword + "</p>" +
                "<p>Puede cambiar su contraseña dentro de la aplicación si lo desea.</p>";
        try {
            emailService.sendEmail(inspector.getCorreo(), "Cuenta creada en app EnVeda.pe", emailBody);
        } catch (MessagingException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "reason", "Error al enviar el correo electrónico"));
        }

        response.put("success", true);
        response.put("inspector", inspector);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }




    @PutMapping(consumes = "multipart/form-data", value = "/{id}")
    public ResponseEntity<?> update(@RequestPart("inspector") String inspectorJson,
                                    @RequestPart(value = "file", required = false) MultipartFile file,
                                    @RequestPart("assignedEmbarcaciones") String assignedEmbarcacionesJson,
                                    @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        logger.info("Received inspector JSON: {}", inspectorJson);
        logger.info("Received assignedEmbarcaciones JSON: {}", assignedEmbarcacionesJson);
        if (file != null) {
            logger.info("Received file: {}", file.getOriginalFilename());
        } else {
            logger.info("No file received");
        }

        Optional<Inspector> o = service.findById(id);
        if (o.isPresent()) {
            Inspector inspectorDb = o.get();

            Inspector inspector;
            try {
                inspector = objectMapper.readValue(inspectorJson, Inspector.class);
                logger.info("Deserialized inspector: {}", inspector);
            } catch (IOException e) {
                logger.error("Error deserializing inspector JSON", e);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Invalid JSON format: " + e.getMessage()));
            }

            inspectorDb.setDni(inspector.getDni());
            inspectorDb.setApellidoMaterno(inspector.getApellidoMaterno());
            inspectorDb.setApellidoPaterno(inspector.getApellidoPaterno());
            inspectorDb.setNombres(inspector.getNombres());
            inspectorDb.setCorreo(inspector.getCorreo());
            inspectorDb.setCelular(inspector.getCelular());
            inspectorDb.setRepresentanteId(inspector.getRepresentanteId());

            List<Long> assignedEmbarcacionesIds;
            try {
                assignedEmbarcacionesIds = objectMapper.readValue(assignedEmbarcacionesJson, new TypeReference<List<Long>>() {});
                logger.info("Deserialized assignedEmbarcacionesIds: {}", assignedEmbarcacionesIds);
            } catch (IOException e) {
                logger.error("Error deserializing assignedEmbarcaciones JSON", e);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("success", false, "reason", "Invalid JSON format for assignedEmbarcaciones: " + e.getMessage()));
            }

            inspectorDb.setEmbarcacionesIds(new HashSet<>(assignedEmbarcacionesIds));

            if (file != null && !file.isEmpty()) {
                String originalFilename = file.getOriginalFilename();
                String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));

                String oldFileName = inspectorDb.getImageUrl().substring(inspectorDb.getImageUrl().lastIndexOf("/") + 1);
                storageService.deleteFile("inspectores/" + oldFileName);

                String fileName = "inspectores/" + inspectorDb.getId_inspector() + fileExtension;
                String imageUrl = storageService.uploadFile(file, fileName);
                inspectorDb.setImageUrl(imageUrl);
            }

            // Actualizar el inspector
            service.update(inspectorDb);

            // Actualizar las relaciones en la tabla intermedia
            service.updateInspectorEmbarcaciones(inspectorDb.getId_inspector(), new HashSet<>(assignedEmbarcacionesIds));

            response.put("success", true);
            response.put("inspector", inspectorDb);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "reason", "Inspector no encontrado"));
        }
    }


    @DeleteMapping("/eliminar")
    public ResponseEntity<?> remove(@RequestBody Inspector inspector) {
        Long id = inspector.getId_inspector();

        Optional<Inspector> inspectorOptional = service.findById(id);
        if (inspectorOptional.isPresent()) {
            Inspector inspector2 = inspectorOptional.get();
            inspector2.setActivo(0);
            service.update(inspector2);
            return ResponseEntity.ok(Map.of("success", true));
        } else {
            return ResponseEntity.ok(Map.of("success", false, "reason", "Inspector no encontrado"));
        }
    }
}
