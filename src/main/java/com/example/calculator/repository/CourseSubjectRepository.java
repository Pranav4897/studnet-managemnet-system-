package com.example.calculator.repository;

import com.example.calculator.model.CourseSubject;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseSubjectRepository extends MongoRepository<CourseSubject, String> {
    List<CourseSubject> findByCourse(String course);
    List<CourseSubject> findByFacultyId(String facultyId);
}
