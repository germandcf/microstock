package com.microstock.producto.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Clase que representa los detalles de un error en las respuestas de la API.
 * Proporciona un formato estándar para los mensajes de error.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorDetails {
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy hh:mm:ss")
    private LocalDateTime timestamp;
    private String message;
    private String details;
    private String path;
}