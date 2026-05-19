package com.example.todoapp.controller;

import com.example.todoapp.dto.TodoForm;
import com.example.todoapp.entity.Todo;
import com.example.todoapp.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/todos")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "all") String filter, Model model) {
        model.addAttribute("todos", todoService.findByStatus(filter));
        model.addAttribute("filter", filter);
        return "todos/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("todoForm", new TodoForm());
        model.addAttribute("mode", "create");
        return "todos/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("todoForm") TodoForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("mode", "create");
            return "todos/form";
        }
        Todo saved = todoService.create(form);
        flash.addFlashAttribute("success", "Todo \"" + saved.getTitle() + "\" created.");
        return "redirect:/todos";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Todo todo = todoService.findById(id);
        TodoForm form = new TodoForm(
                todo.getId(),
                todo.getTitle(),
                todo.getDescription(),
                todo.isCompleted()
        );
        model.addAttribute("todoForm", form);
        model.addAttribute("mode", "edit");
        return "todos/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("todoForm") TodoForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("mode", "edit");
            return "todos/form";
        }
        todoService.update(id, form);
        flash.addFlashAttribute("success", "Todo updated.");
        return "redirect:/todos";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes flash) {
        todoService.toggleCompleted(id);
        return "redirect:/todos";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes flash) {
        todoService.delete(id);
        return "redirect:/todos";
    }
}