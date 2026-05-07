package com.proyecto.progress.domain.model;



import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Representa un nodo que ya fue recorrido por un usuario.
 *
 * Este objeto permite guardar quien lo desbloqueo y en que momento.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NodoDesbloqueado {
    private Long id;
    private String emailUsuario;
    private String codigoNodo;
    private LocalDateTime fechaDesbloqueo;
}
