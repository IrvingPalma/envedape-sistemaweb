package org.inicio.sistemaweb.services;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Controla cuánto dura un código de recuperación y cuántas veces se puede probar.
 * Vive en memoria (hay una sola réplica): si el servidor se reinicia, se pide otro código.
 */
@Service
public class CodigoRecuperacionService {

    private static final Duration DURACION = Duration.ofMinutes(15);
    private static final int MAX_INTENTOS = 5;

    private static final class Estado {
        final Instant emitido = Instant.now();
        int intentos = 0;
    }

    private final Map<Long, Estado> estados = new ConcurrentHashMap<>();

    public void registrar(Long inspectorId) {
        estados.put(inspectorId, new Estado());
    }

    public void borrar(Long inspectorId) {
        estados.remove(inspectorId);
    }

    public boolean esValido(Long inspectorId, String recibido, String guardado) {
        Estado estado = estados.get(inspectorId);
        if (estado == null || recibido == null || guardado == null) {
            return false;
        }
        synchronized (estado) {
            if (estado.intentos >= MAX_INTENTOS
                    || Instant.now().isAfter(estado.emitido.plus(DURACION))) {
                return false;
            }
            if (guardado.equals(recibido)) {
                return true;
            }
            estado.intentos++;
            return false;
        }
    }
}
