package com.example.project5.controller;

import com.example.project5.model.Student;
import com.example.project5.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/students") // Base URL: http://localhost:8081/students
public class StudentController
{
    private final StudentService studentService;

    public StudentController(StudentService studentService)
    {
        this.studentService = studentService;
    }

    // CREATE: persist
    // POST http://localhost:8081/students
    @PostMapping
    public ResponseEntity<Student> create(@RequestBody Student student)
    {
        Student saved = studentService.create(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // READ all
    // GET http://localhost:8081/students
    @GetMapping
    public List<Student> getAll()
    {
        return studentService.getAll();
    }

    // READ one
    // GET http://localhost:8081/students/{id}
    @GetMapping("/{id}")
    public Student getById(@PathVariable Long id)
    {
        return studentService.getById(id);
    }

    // UPDATE: load first, then change (recommended)
    // PUT http://localhost:8081/students/{id}
    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @RequestBody Student incoming)
    {
        return studentService.update(id, incoming);
    }

    // UPDATE: merge from request (use with care, overwrites missing fields)
    // PUT http://localhost:8081/students/merge
    @PutMapping("/merge")
    public Student updateFromRequest(@RequestBody Student incoming)
    {
        return studentService.updateFromRequest(incoming);
    }

    // DELETE
    // DELETE http://localhost:8081/students/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id)
    {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}