package com.example.calculator.controller;

import com.example.calculator.model.CourseSubject;
import com.example.calculator.model.Faculty;
import com.example.calculator.repository.CourseSubjectRepository;
import com.example.calculator.repository.FacultyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/subjects")
public class CourseSubjectController {

    @Autowired
    private CourseSubjectRepository subjectRepository;
    
    @Autowired
    private FacultyRepository facultyRepository;

    @GetMapping
    public String listSubjects(Model model) {
        model.addAttribute("subjects", subjectRepository.findAll());
        return "subjects";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("subject", new CourseSubject());
        model.addAttribute("faculties", facultyRepository.findAll());
        return "add-subject";
    }

    @PostMapping("/add")
    public String addSubject(@ModelAttribute CourseSubject subject, @RequestParam(required=false) String selectedFacultyId) {
        if (selectedFacultyId != null && !selectedFacultyId.isEmpty()) {
            Faculty faculty = facultyRepository.findById(selectedFacultyId).orElse(null);
            if (faculty != null) {
                subject.setFacultyId(faculty.getId());
                subject.setFacultyName(faculty.getName());
            }
        }
        subjectRepository.save(subject);
        return "redirect:/subjects";
    }

    @GetMapping("/delete/{id}")
    public String deleteSubject(@PathVariable String id) {
        subjectRepository.deleteById(id);
        return "redirect:/subjects";
    }
}
