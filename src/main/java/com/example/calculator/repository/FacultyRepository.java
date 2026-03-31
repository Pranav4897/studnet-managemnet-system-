package com.example.calculator.repository;

import com.example.calculator.model.Faculty;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FacultyRepository extends MongoRepository<Faculty, String> {
    List<Faculty> findByDepartment(String department);
}
