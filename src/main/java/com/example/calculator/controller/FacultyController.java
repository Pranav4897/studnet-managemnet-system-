package com.example.calculator.controller;

import com.example.calculator.model.CourseSubject;
import com.example.calculator.model.Faculty;
import com.example.calculator.repository.CourseSubjectRepository;
import com.example.calculator.repository.FacultyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/faculties")
public class FacultyController {

    @Autowired
    private FacultyRepository facultyRepository;
    
    @Autowired
    private CourseSubjectRepository subjectRepository;

    @GetMapping
    public String listFaculties(Model model) {
        List<Faculty> faculties = facultyRepository.findAll();
        Map<String, Integer> classesMap = new HashMap<>();
        Map<String, Integer> creditsMap = new HashMap<>();
        
        for (Faculty f : faculties) {
            List<CourseSubject> subjects = subjectRepository.findByFacultyId(f.getId());
            classesMap.put(f.getId(), subjects.size());
            creditsMap.put(f.getId(), subjects.stream().mapToInt(CourseSubject::getCredits).sum());
        }
        
        model.addAttribute("faculties", faculties);
        model.addAttribute("classesMap", classesMap);
        model.addAttribute("creditsMap", creditsMap);
        return "faculties";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("faculty", new Faculty());
        return "add-faculty";
    }

    @PostMapping("/add")
    public String addFaculty(@ModelAttribute Faculty faculty) {
        facultyRepository.save(faculty);
        return "redirect:/faculties";
    }

    @GetMapping("/{id}")
    public String facultyWorkloadDashboard(@PathVariable String id, Model model) {
        Faculty faculty = facultyRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid faculty Id"));
        List<CourseSubject> assignedSubjects = subjectRepository.findByFacultyId(id);
        
        int totalCredits = assignedSubjects.stream().mapToInt(CourseSubject::getCredits).sum();
        
        // Find all subjects that don't have a faculty
        List<CourseSubject> allSubjects = subjectRepository.findAll();
        List<CourseSubject> unassignedSubjects = allSubjects.stream()
            .filter(s -> s.getFacultyId() == null || s.getFacultyId().isEmpty())
            .collect(Collectors.toList());
            
        model.addAttribute("faculty", faculty);
        model.addAttribute("assignedSubjects", assignedSubjects);
        model.addAttribute("totalCredits", totalCredits);
        model.addAttribute("totalClasses", assignedSubjects.size());
        model.addAttribute("unassignedSubjects", unassignedSubjects);
        
        return "faculty-details";
    }

    @PostMapping("/{facultyId}/assign")
    public String assignClass(@PathVariable String facultyId, @RequestParam String subjectId) {
        Faculty faculty = facultyRepository.findById(facultyId).orElseThrow(() -> new IllegalArgumentException("Invalid faculty"));
        CourseSubject subject = subjectRepository.findById(subjectId).orElseThrow(() -> new IllegalArgumentException("Invalid subject"));
        
        subject.setFacultyId(faculty.getId());
        subject.setFacultyName(faculty.getName());
        subjectRepository.save(subject);
        
        return "redirect:/faculties/" + facultyId;
    }

    @GetMapping("/{facultyId}/remove-class/{subjectId}")
    public String removeClass(@PathVariable String facultyId, @PathVariable String subjectId) {
        CourseSubject subject = subjectRepository.findById(subjectId).orElseThrow(() -> new IllegalArgumentException("Invalid subject"));
        if (facultyId.equals(subject.getFacultyId())) {
            subject.setFacultyId(null);
            subject.setFacultyName(null);
            subjectRepository.save(subject);
        }
        return "redirect:/faculties/" + facultyId;
    }

    @GetMapping("/delete/{id}")
    public String deleteFaculty(@PathVariable String id) {
        // Unassign subjects first
        List<CourseSubject> subjects = subjectRepository.findByFacultyId(id);
        for (CourseSubject s : subjects) {
            s.setFacultyId(null);
            s.setFacultyName(null);
            subjectRepository.save(s);
        }
        facultyRepository.deleteById(id);
        return "redirect:/faculties";
    }
}
