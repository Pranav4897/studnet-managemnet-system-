package com.example.calculator.repository;

import com.example.calculator.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepository extends MongoRepository<Student, String> {

    List<Student> findByStatus(Student.Status status);

    List<Student> findByDepartment(String department);

    List<Student> findByStatusAndDepartment(Student.Status status, String department);
}
