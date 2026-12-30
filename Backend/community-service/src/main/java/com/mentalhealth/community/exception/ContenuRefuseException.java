package com.mentalhealth.community.exception;

/** 422 : le format est correct, mais la modération refuse le contenu. */
public class ContenuRefuseException extends RuntimeException {
    public ContenuRefuseException(String message) { super(message); }
}
