package com.store.exception;

public class CategoryNotFoundException extends ResourceNotFoundException {

    public CategoryNotFoundException(Long id) {
        super("no category with id " + id);
    }
}
