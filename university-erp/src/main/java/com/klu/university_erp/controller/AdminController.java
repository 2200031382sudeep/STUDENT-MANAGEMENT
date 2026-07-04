package com.klu.university_erp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klu.university_erp.dto.CreateDepartmentRequest;
import com.klu.university_erp.dto.CreateHodRequest;
import com.klu.university_erp.dto.CreateStudentRequest;
import com.klu.university_erp.dto.CreateTeacherRequest;
import com.klu.university_erp.entity.Department;
import com.klu.university_erp.entity.Hod;
import com.klu.university_erp.entity.Student;
import com.klu.university_erp.entity.Teacher;
import com.klu.university_erp.repository.DepartmentRepository;
import com.klu.university_erp.service.AdminService;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin("*")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private DepartmentRepository departmentRepository;

    // =========================
    // CREATE DEPARTMENT
    // =========================
    @PostMapping("/create-department")
    public String createDepartment(
            @RequestBody CreateDepartmentRequest request) {

        return adminService.createDepartment(request);
    }

    // =========================
    // VIEW DEPARTMENTS
    // =========================
    @GetMapping("/departments")
    public List<Department> getDepartments() {

        return departmentRepository.findAll();
    }

    // =========================
    // CREATE STUDENT
    // =========================
    @PostMapping("/create-student")
    public String createStudent(
            @RequestBody CreateStudentRequest request) {

        return adminService.createStudent(request);
    }

    // =========================
    // CREATE TEACHER
    // =========================
    @PostMapping("/create-teacher")
    public String createTeacher(
            @RequestBody CreateTeacherRequest request) {

        return adminService.createTeacher(request);
    }

    // =========================
    // CREATE HOD
    // =========================
    @PostMapping("/create-hod")
    public String createHod(
            @RequestBody CreateHodRequest request) {

        return adminService.createHod(request);
    }

    // =========================
    // VIEW STUDENTS
    // =========================
    @GetMapping("/students")
    public List<Student> getAllStudents() {

        return adminService.getAllStudents();
    }

    // =========================
    // VIEW TEACHERS
    // =========================
    @GetMapping("/teachers")
    public List<Teacher> getAllTeachers() {

        return adminService.getAllTeachers();
    }

    // =========================
    // VIEW HODS
    // =========================
    @GetMapping("/hods")
    public List<Hod> getAllHods() {

        return adminService.getAllHods();
    }

    // =========================
    // DELETE STUDENT
    // =========================
    @DeleteMapping("/student/{id}")
    public String deleteStudent(
            @PathVariable Integer id) {

        return adminService.deleteStudent(id);
    }

    // =========================
    // DELETE TEACHER
    // =========================
    @DeleteMapping("/teacher/{id}")
    public String deleteTeacher(
            @PathVariable Integer id) {

        return adminService.deleteTeacher(id);
    }

    // =========================
    // DELETE HOD
    // =========================
    @DeleteMapping("/hod/{id}")
    public String deleteHod(
            @PathVariable Integer id) {

        return adminService.deleteHod(id);
    }

    // =========================
    // DASHBOARD COUNTS
    // =========================
    @GetMapping("/student-count")
    public long studentCount() {

        return adminService.getStudentCount();
    }

    @GetMapping("/teacher-count")
    public long teacherCount() {

        return adminService.getTeacherCount();
    }

    @GetMapping("/hod-count")
    public long hodCount() {

        return adminService.getHodCount();
    }

    @GetMapping("/dashboard")
    public String dashboard() {

        return "Students: " + adminService.getStudentCount() + "\n"
                + "Teachers: " + adminService.getTeacherCount() + "\n"
                + "HODs: " + adminService.getHodCount() + "\n"
                + "Courses: " + adminService.getCourseCount();
    }

    @GetMapping("/course-count")
    public long courseCount() {
        return adminService.getCourseCount();
    }
}
