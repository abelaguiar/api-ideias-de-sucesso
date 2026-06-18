package com.ideiasdesucesso.exception;

/**
 * Lançada quando um usuário tenta modificar um recurso que não lhe pertence.
 */
public class OwnershipException extends RuntimeException {

    public OwnershipException(String message) {
        super(message);
    }
}
