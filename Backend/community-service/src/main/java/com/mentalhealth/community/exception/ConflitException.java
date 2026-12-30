package com.mentalhealth.community.exception;

/** 409 : l'action est impossible dans l'état actuel (déjà membre, nom déjà pris, groupe archivé...). */
public class ConflitException extends RuntimeException {
    public ConflitException(String message) { super(message); }
}
