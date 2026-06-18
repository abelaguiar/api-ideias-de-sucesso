package com.ideiasdesucesso.exception;

public class SelfVoteException extends RuntimeException {

    public SelfVoteException(String message) {
        super(message);
    }
}
