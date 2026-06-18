package org.inicio.sistemaweb.controllers;

import org.inicio.sistemaweb.JwtTokenUtil;
import org.inicio.sistemaweb.models.entities.AuthRequest;
import org.inicio.sistemaweb.models.entities.Inspector;
import org.inicio.sistemaweb.services.InspectorUserDetailsService;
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
public class InspectorAuthController {

    private static final Logger logger = LoggerFactory.getLogger(InspectorAuthController.class);

    @Autowired
    @Qualifier("inspectorAuthenticationManager")
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private InspectorUserDetailsService inspectorUserDetailsService;

    @PostMapping("/inspector")
    public ResponseEntity<?> createAuthenticationTokenForInspector(@RequestBody AuthRequest authRequest) {
        logger.info("Authenticating inspector with email: {}", authRequest.getUsername());
        Map<String, Object> response = new HashMap<>();

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
            );

            final UserDetails userDetails = inspectorUserDetailsService.loadUserByUsername(authRequest.getUsername());
            final String jwt = jwtTokenUtil.generateToken(userDetails, "inspector");

            Inspector inspector = inspectorUserDetailsService.findByCorreo(authRequest.getUsername());

            if (inspector == null) {
                response.put("success", false);
                response.put("message", "Inspector not found");
                return ResponseEntity.status(404).body(response);
            }

            response.put("success", true);
            response.put("token", jwt);
            response.put("inspectorId", inspector.getId_inspector());
            response.put("nombre", inspector.getNombres());
            response.put("apellidoPaterno", inspector.getApellidoPaterno());
            response.put("apellidoMaterno", inspector.getApellidoMaterno());
            response.put("url", inspector.getImageUrl());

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
