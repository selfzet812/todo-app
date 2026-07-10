package com.example.todoapp.controller;

import com.example.todoapp.model.User;
import com.example.todoapp.repository.UserRepository;
import com.example.todoapp.service.TodoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/todos")
public class TodoController {

    private final TodoService todoService;
    private final UserRepository userRepository;

    public TodoController(TodoService todoService, UserRepository userRepository) {
        this.todoService = todoService;
        this.userRepository = userRepository;
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
    }

    @GetMapping
    public String listTodos(Authentication authentication, Model model) {
        User user = currentUser(authentication);
        model.addAttribute("todos", todoService.getTodosForUser(user));
        model.addAttribute("username", user.getUsername());
        return "todos";
    }

    @PostMapping
    public String createTodo(@RequestParam String title, Authentication authentication) {
        User user = currentUser(authentication);
        if (title != null && !title.isBlank()) {
            todoService.createTodo(user, title.trim());
        }
        return "redirect:/todos";
    }

    @PostMapping("/{id}/delete")
    public String deleteTodo(@PathVariable Long id, Authentication authentication) {
        User user = currentUser(authentication);
        todoService.deleteTodo(user, id);
        return "redirect:/todos";
    }

    @PostMapping("/{id}/toggle")
    public String toggleTodo(@PathVariable Long id, @RequestParam boolean completed, Authentication authentication) {
        User user = currentUser(authentication);
        todoService.setCompleted(user, id, completed);
        return "redirect:/todos";
    }
}
