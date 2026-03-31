package com.example.calculator.controller;

import com.example.calculator.model.AcademicEvent;
import com.example.calculator.model.Student;
import com.example.calculator.model.CourseSubject;
import com.example.calculator.repository.StudentRepository;
import com.example.calculator.repository.CourseSubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Controller
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private CourseSubjectRepository subjectRepository;


    // ── List / Filter ──────────────────────────────────────────────────────────

    @GetMapping("/")
    public String showStudentList(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String department,
            Model model) {

        List<Student> students;

        if (status != null && !status.isEmpty() && department != null && !department.isEmpty()) {
            students = studentRepository.findByStatusAndDepartment(
                    Student.Status.valueOf(status), department);
        } else if (status != null && !status.isEmpty()) {
            students = studentRepository.findByStatus(Student.Status.valueOf(status));
        } else if (department != null && !department.isEmpty()) {
            students = studentRepository.findByDepartment(department);
        } else {
            students = studentRepository.findAll();
        }

        // Pre-compute counts for stats bar
        List<Student> all = studentRepository.findAll();
        long countAdmission = all.stream().filter(s -> s.getStatus() == Student.Status.ADMISSION).count();
        long countActive    = all.stream().filter(s -> s.getStatus() == Student.Status.ACTIVE).count();
        long countGraduated = all.stream().filter(s -> s.getStatus() == Student.Status.GRADUATED).count();
        long countDropped   = all.stream().filter(s -> s.getStatus() == Student.Status.DROPPED).count();

        model.addAttribute("students", students);
        model.addAttribute("statuses", Student.Status.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedDepartment", department);
        model.addAttribute("countAdmission", countAdmission);
        model.addAttribute("countActive",    countActive);
        model.addAttribute("countGraduated", countGraduated);
        model.addAttribute("countDropped",   countDropped);
        model.addAttribute("countTotal",     all.size());
        return "index";
    }

    // ── Add Student ────────────────────────────────────────────────────────────

    @GetMapping("/signup")
    public String showSignUpForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("statuses", Student.Status.values());
        return "add-student";
    }

    @PostMapping("/addstudent")
    public String addStudent(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String course,
            @RequestParam String department,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate enrollmentDate) {

        Student student = new Student(name, email, course, department, enrollmentDate);
        studentRepository.save(student);
        return "redirect:/";
    }

    // ── Edit / Update ──────────────────────────────────────────────────────────

    @GetMapping("/edit/{id}")
    public String showUpdateForm(@PathVariable String id, Model model) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student Id: " + id));
        model.addAttribute("student", student);
        model.addAttribute("statuses", Student.Status.values());
        return "update-student";
    }

    @PostMapping("/update/{id}")
    public String updateStudent(
            @PathVariable String id,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String course,
            @RequestParam String department,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate enrollmentDate) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student Id: " + id));

        boolean deptChanged = !department.equals(student.getDepartment());
        boolean courseChanged = !course.equals(student.getCourse());

        student.setName(name);
        student.setEmail(email);
        student.setCourse(course);
        student.setDepartment(department);
        student.setEnrollmentDate(enrollmentDate);

        if (deptChanged || courseChanged) {
            student.addHistoryEvent(new AcademicEvent("UPDATE",
                    "Profile updated — Dept: " + department + ", Course: " + course, "Admin"));
        }

        studentRepository.save(student);
        return "redirect:/";
    }

    // ── Delete ─────────────────────────────────────────────────────────────────

    @GetMapping("/delete/{id}")
    public String deleteStudent(@PathVariable String id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student Id: " + id));
        studentRepository.delete(student);
        return "redirect:/";
    }

    // ── Lifecycle Status Change ────────────────────────────────────────────────

    @PostMapping("/lifecycle/{id}")
    public String changeLifecycle(
            @PathVariable String id,
            @RequestParam String newStatus,
            @RequestParam(required = false, defaultValue = "Admin") String performedBy) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student Id: " + id));

        Student.Status oldStatus = student.getStatus();
        Student.Status nextStatus = Student.Status.valueOf(newStatus);

        student.setStatus(nextStatus);
        student.addHistoryEvent(new AcademicEvent("STATUS_CHANGE",
                "Status changed from " + oldStatus + " → " + nextStatus, performedBy));

        studentRepository.save(student);
        return "redirect:/history/" + id;
    }

    // ── Department Transfer ────────────────────────────────────────────────────

    @GetMapping("/transfer/{id}")
    public String showTransferForm(@PathVariable String id, Model model) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student Id: " + id));
        model.addAttribute("student", student);
        return "transfer-student";
    }

    @PostMapping("/transfer/{id}")
    public String transferStudent(
            @PathVariable String id,
            @RequestParam String newDepartment,
            @RequestParam String newCourse,
            @RequestParam(required = false, defaultValue = "Admin") String performedBy) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student Id: " + id));

        String oldDept = student.getDepartment();
        String oldCourse = student.getCourse();

        student.setDepartment(newDepartment);
        student.setCourse(newCourse);
        student.addHistoryEvent(new AcademicEvent("TRANSFER",
                "Transferred from " + oldDept + "/" + oldCourse
                        + " → " + newDepartment + "/" + newCourse, performedBy));

        studentRepository.save(student);
        return "redirect:/history/" + id;
    }

    // ── Academic History ───────────────────────────────────────────────────────

    @GetMapping("/history/{id}")
    public String showHistory(@PathVariable String id, Model model) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student Id: " + id));
        model.addAttribute("student", student);
        model.addAttribute("statuses", Student.Status.values());

        // Valid next statuses based on current
        List<Student.Status> allowedNext = getAllowedTransitions(student.getStatus());
        model.addAttribute("allowedNext", allowedNext);
        return "student-history";
    }

    // ── Student Subjects ───────────────────────────────────────────────────────

    @GetMapping("/assign-subjects/{id}")
    public String showAssignSubjectsForm(@PathVariable String id, Model model) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student Id: " + id));
        
        model.addAttribute("student", student);
        model.addAttribute("allSubjects", subjectRepository.findAll());
        return "assign-subjects";
    }

    @PostMapping("/assign-subjects/{id}")
    public String assignSubjects(
            @PathVariable String id,
            @RequestParam(required = false) List<String> subjectIds) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student Id: " + id));

        if (subjectIds != null && !subjectIds.isEmpty()) {
            List<CourseSubject> newSubjects = (List<CourseSubject>) subjectRepository.findAllById(subjectIds);
            student.setAssignedSubjects(newSubjects);
            student.addHistoryEvent(new AcademicEvent("UPDATE",
                    "Assigned " + newSubjects.size() + " subjects", "Admin"));
        } else {
            student.getAssignedSubjects().clear();
            student.addHistoryEvent(new AcademicEvent("UPDATE",
                    "Cleared all subjects", "Admin"));
        }

        studentRepository.save(student);
        return "redirect:/history/" + id;
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private List<Student.Status> getAllowedTransitions(Student.Status current) {
        return switch (current) {
            case ADMISSION -> Arrays.asList(Student.Status.ACTIVE, Student.Status.DROPPED);
            case ACTIVE    -> Arrays.asList(Student.Status.GRADUATED, Student.Status.DROPPED);
            case GRADUATED -> List.of();
            case DROPPED   -> List.of();
        };
    }
}
