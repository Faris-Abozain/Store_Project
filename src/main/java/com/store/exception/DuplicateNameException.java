package com.store.exception;

public class DuplicateNameException extends ConflictException {

    public DuplicateNameException(String resource, String name) {
        super("a " + resource + " with the name '" + name + "' already exists");
    }
}
