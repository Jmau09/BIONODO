package com.proyecto.progress.infraestructure.entry_points.dto;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
/**
 * Estructura simple para responder de forma ordenada al frontend.
 */
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;
}
