package com.example.project2.controller;

import com.example.project2.model.StudentModel;
import com.example.project2.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class StudentController {

    @Qualifier("studentServiceImpl")
    @Autowired
    private StudentService studentService;

    @GetMapping("/students")
    public String getAllStudents(Model model) {
        List<StudentModel> students = studentService.findAllStudent();
        model.addAttribute("students", students);
        model.addAttribute("student", new StudentModel());
        return "students";
    }

    @PostMapping("/students")
    public String addStudent(@Valid @ModelAttribute StudentModel student,
                             BindingResult bindingResult,
                             Model model) {
        // Проверка уникальности email (если такая функция есть в сервисе)
        if (studentService.existsByEmail(student.getEmail())) {
            bindingResult.rejectValue("email", "error.student", "Email уже используется");
        }

        if (bindingResult.hasErrors()) {
            System.out.println("Validation errors: " + bindingResult.getAllErrors());
            List<StudentModel> students = studentService.findAllStudent();
            model.addAttribute("students", students);
            return "students";
        }
        studentService.createStudent(student);
        return "redirect:/students";
    }

    @GetMapping("/students/edit/{id}")
    public String editStudent(@PathVariable Long id, Model model) {
        StudentModel student = studentService.findStudentById(id);
        model.addAttribute("student", student);
        return "editStudent";
    }

    @PostMapping("/students/update")
    public String updateStudent(@Valid @ModelAttribute StudentModel student,
                                BindingResult bindingResult,
                                Model model) {
        // Проверка уникальности email при редактировании (исключая текущего студента)
        StudentModel existingStudent = studentService.findStudentById(student.getId());
        if (existingStudent != null &&
                !existingStudent.getEmail().equals(student.getEmail()) &&
                studentService.existsByEmail(student.getEmail())) {
            bindingResult.rejectValue("email", "error.student", "Email уже используется");
        }

        if (bindingResult.hasErrors()) {
            System.out.println("Validation errors: " + bindingResult.getAllErrors());
            return "editStudent";
        }
        studentService.updateStudent(student);
        return "redirect:/students";
    }

    @GetMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return "redirect:/students";
    }

    // Новый метод для просмотра деталей студента
    @GetMapping("/students/view/{id}")
    public String viewStudent(@PathVariable Long id, Model model) {
        StudentModel student = studentService.findStudentById(id);
        model.addAttribute("student", student);
        return "viewStudent";
    }
}