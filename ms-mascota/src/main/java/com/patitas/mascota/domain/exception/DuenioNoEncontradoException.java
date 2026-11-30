
package com.patitas.mascota.domain.exception;

public class DuenioNoEncontradoException extends RuntimeException {

    public DuenioNoEncontradoException(Long id) {
        super("No existe un dueño con el ID: " + id);
    }
}
