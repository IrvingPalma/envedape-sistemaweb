package org.inicio.sistemaweb;

import org.inicio.sistemaweb.services.InspectorUserDetailsService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class InspectorSecurityConfig {

    private final InspectorUserDetailsService inspectorUserDetailsService;
    private final JwtRequestFilter jwtRequestFilter;

    public InspectorSecurityConfig(
            @Qualifier("inspectorUserDetailsService") InspectorUserDetailsService inspectorUserDetailsService,
            JwtRequestFilter jwtRequestFilter) {
        this.inspectorUserDetailsService = inspectorUserDetailsService;
        this.jwtRequestFilter = jwtRequestFilter;
    }

    @Bean
    public SecurityFilterChain inspectorSecurityFilterChain(HttpSecurity http) throws Exception {
        http.cors().and().csrf().disable()
                .authorizeHttpRequests((requests) -> requests
                        .requestMatchers("/api/login/**", "/inspectores/recuperar", "/inspectores/validar-codigo").permitAll()
                        // Desactivado: no comprueba el codigo de recuperacion
                        .requestMatchers("/inspectores/cambiar-contrasena").denyAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling().authenticationEntryPoint(new JwtAuthenticationEntryPoint())
                .and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);

        http.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    @Qualifier("inspectorAuthenticationManager")
    public AuthenticationManager inspectorAuthenticationManager(HttpSecurity http) throws Exception {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(inspectorUserDetailsService);
        authProvider.setPasswordEncoder(new BCryptPasswordEncoder());

        return new ProviderManager(authProvider);
    }
}
