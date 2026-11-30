package com.example.demo.exception;

public class TodoNotFoundException extends RuntimeException {

    private final Long id;

    public TodoNotFoundException(Long id) {
        super("TODO が見つかりません: id=" + id);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}