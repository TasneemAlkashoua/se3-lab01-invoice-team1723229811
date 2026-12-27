package com.example.demo.exception;

public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long id) {
        super("لا يوجد كتاب بالمعرّف: " + id);
    }
}
