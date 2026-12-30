package com.mentalhealth.community.exception;

/** 403 : l'utilisateur est connecté, mais une règle métier lui interdit cette action (pas membre, pas auteur...). */
public class AccesRefuseException extends RuntimeException {
    public AccesRefuseException(String message) { super(message); }
}
