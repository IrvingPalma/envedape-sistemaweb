package org.inicio.sistemaweb.controllers;

import org.inicio.sistemaweb.JwtTokenUtil;
import org.inicio.sistemaweb.models.entities.AuthRequest;
import org.inicio.sistemaweb.models.entities.RepresentanteEntidadPublica;
import org.inicio.sistemaweb.services.RepresentanteUserDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/login")
public class RepresentanteAuthController {

    private static final Logger logger = LoggerFactory.getLogger(RepresentanteAuthController.class);

    @Autowired
    @Qualifier("representanteAuthenticationManager")
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private RepresentanteUserDetailsService representanteUserDetailsService;

    @PostMapping("/representante")
    public ResponseEntity<?> createAuthenticationTokenForRepresentante(@RequestBody AuthRequest authRequest) {
        logger.info("Authenticating representante with email: {}", authRequest.getUsername());
        Map<String, Object> response = new HashMap<>();

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
            );

            final UserDetails userDetails = representanteUserDetailsService.loadUserByUsername(authRequest.getUsername());
            final String jwt = jwtTokenUtil.generateToken(userDetails, "representante");

            RepresentanteEntidadPublica representante = representanteUserDetailsService.findByEmail(authRequest.getUsername());

            response.put("success", true);
            response.put("token", jwt);
            response.put("representanteId", representante.getId_representante());
            response.put("nombre", representante.getNombre());
            response.put("apellidoPaterno", representante.getApellidoPaterno());
            response.put("apellidoMaterno", representante.getApellidoMaterno());
            response.put("entidad", representante.getEntidad());
            response.put("url", representante.getImageUrl());
            logger.info("Authentication successful for email: {}", authRequest.getUsername());
            return ResponseEntity.ok(response);

        } catch (BadCredentialsException | UsernameNotFoundException e) {
            logger.warn("Authentication failed for email: {}", authRequest.getUsername());
            response.put("success", false);
            response.put("message", "Incorrect username or password");
            return ResponseEntity.status(401).body(response);
        }
    }
}
