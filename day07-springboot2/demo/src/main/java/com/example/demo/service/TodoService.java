package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entity.Todo;
import com.example.demo.exception.TodoNotFoundException;
import com.example.demo.repository.TodoRepository;

@Service
@Transactional(readOnly = true)
public class TodoService {

    private final TodoRepository repository;

    public TodoService(TodoRepository repository) {
        this.repository = repository;
    }

    public List<Todo> findAll() {
        return repository.findAll();
    }

    public Todo findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }

    @Transactional
    public Todo create(String title) {
        Todo todo = new Todo(title, false);
        return repository.save(todo);
    }

    @Transactional
    public Todo update(Long id, String title, boolean done) {
        Todo todo = findById(id);
        todo.setTitle(title);
        todo.setDone(done);
        return todo;
    }

    @Transactional
    public void delete(Long id) {
        Todo todo = findById(id);
        repository.delete(todo);
    }
}