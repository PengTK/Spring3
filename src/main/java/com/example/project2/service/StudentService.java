package com.example.project2.service;

import com.example.project2.model.StudentModel;
import java.util.List;

public interface StudentService {
    List<StudentModel> findAllStudent();
    StudentModel findStudentById(Long id);
    StudentModel createStudent(StudentModel student);
    StudentModel updateStudent(StudentModel student);
    void deleteStudent(Long id);
    boolean existsByEmail(String email);
}