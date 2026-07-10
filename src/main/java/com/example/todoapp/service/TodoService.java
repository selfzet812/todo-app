package com.example.todoapp.service;

import com.example.todoapp.model.Todo;
import com.example.todoapp.model.User;
import com.example.todoapp.repository.TodoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    public List<Todo> getTodosForUser(User user) {
        return todoRepository.findByUserOrderByIdDesc(user);
    }

    public Todo createTodo(User user, String title) {
        Todo todo = new Todo();
        todo.setTitle(title);
        todo.setUser(user);
        return todoRepository.save(todo);
    }

    public void deleteTodo(User user, Long todoId) {
        Todo todo = todoRepository.findByIdAndUser(todoId, user)
                .orElseThrow(() -> new IllegalArgumentException("Todo not found"));
        todoRepository.delete(todo);
    }

    public void setCompleted(User user, Long todoId, boolean completed) {
        Todo todo = todoRepository.findByIdAndUser(todoId, user)
                .orElseThrow(() -> new IllegalArgumentException("Todo not found"));
        todo.setCompleted(completed);
        todoRepository.save(todo);
    }
}
