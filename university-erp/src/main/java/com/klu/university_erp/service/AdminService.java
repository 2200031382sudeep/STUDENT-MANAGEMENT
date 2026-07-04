package com.klu.university_erp.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klu.university_erp.dto.AssignCourseRequest;
import com.klu.university_erp.dto.CreateCourseRequest;
import com.klu.university_erp.dto.CreateDepartmentRequest;
import com.klu.university_erp.dto.CreateHodRequest;
import com.klu.university_erp.dto.CreateStudentRequest;
import com.klu.university_erp.dto.CreateTeacherRequest;
import com.klu.university_erp.entity.Course;
import com.klu.university_erp.entity.CourseAssignment;
import com.klu.university_erp.entity.Department;
import com.klu.university_erp.entity.Hod;
import com.klu.university_erp.entity.Role;
import com.klu.university_erp.entity.Student;
import com.klu.university_erp.entity.Teacher;
import com.klu.university_erp.entity.User;
import com.klu.university_erp.repository.CourseAssignmentRepository;
import com.klu.university_erp.repository.CourseRepository;
import com.klu.university_erp.repository.DepartmentRepository;
import com.klu.university_erp.repository.HodRepository;
import com.klu.university_erp.repository.RoleRepository;
import com.klu.university_erp.repository.StudentRepository;
import com.klu.university_erp.repository.TeacherRepository;
import com.klu.university_erp.repository.UserRepository;

@Service
public class AdminService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private HodRepository hodRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private CourseAssignmentRepository courseAssignmentRepository;

    // =========================
    // CREATE STUDENT
    // =========================
    public String createStudent(CreateStudentRequest request) {

        Role studentRole = roleRepository
                .findByRoleName("STUDENT")
                .orElseThrow(()
                        -> new RuntimeException("STUDENT role not found"));

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(request.getPassword());
        user.setRole(studentRole);

        userRepository.save(user);

        Student student = new Student();

        student.setUser(user);
        student.setDepartmentId(request.getDepartmentId());
        student.setEnrollmentNumber(request.getEnrollmentNumber());
        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());

        studentRepository.save(student);

        return "Student Created Successfully";
    }

    // =========================
    // CREATE TEACHER
    // =========================
    public String createTeacher(CreateTeacherRequest request) {

        Role teacherRole = roleRepository
                .findByRoleName("TEACHER")
                .orElseThrow(()
                        -> new RuntimeException("TEACHER role not found"));

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(request.getPassword());
        user.setRole(teacherRole);

        userRepository.save(user);

        Teacher teacher = new Teacher();

        teacher.setUser(user);
        teacher.setDepartmentId(request.getDepartmentId());
        teacher.setEmployeeId(request.getEmployeeId());
        teacher.setFirstName(request.getFirstName());
        teacher.setLastName(request.getLastName());

        teacherRepository.save(teacher);

        return "Teacher Created Successfully";
    }

    // =========================
    // CREATE HOD
    // =========================
    public String createHod(CreateHodRequest request) {

        Role hodRole = roleRepository
                .findByRoleName("HOD")
                .orElseThrow(()
                        -> new RuntimeException("HOD role not found"));

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(request.getPassword());
        user.setRole(hodRole);

        userRepository.save(user);

        Hod hod = new Hod();

        hod.setUser(user);
        hod.setDepartmentId(request.getDepartmentId());

        hodRepository.save(hod);

        return "HOD Created Successfully";
    }

    // =========================
    // VIEW STUDENTS
    // =========================
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // =========================
    // VIEW TEACHERS
    // =========================
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    // =========================
    // VIEW HODS
    // =========================
    public List<Hod> getAllHods() {
        return hodRepository.findAll();
    }

    // =========================
    // DELETE STUDENT
    // =========================
    public String deleteStudent(Integer id) {
        studentRepository.deleteById(id);
        return "Student Deleted Successfully";
    }

    // =========================
    // DELETE TEACHER
    // =========================
    public String deleteTeacher(Integer id) {
        teacherRepository.deleteById(id);
        return "Teacher Deleted Successfully";
    }

    // =========================
    // DELETE HOD
    // =========================
    public String deleteHod(Integer id) {
        hodRepository.deleteById(id);
        return "HOD Deleted Successfully";
    }

    // =========================
    // GET COUNTS
    // =========================
    public long getStudentCount() {
        return studentRepository.count();
    }

    public long getTeacherCount() {
        return teacherRepository.count();
    }

    public long getHodCount() {
        return hodRepository.count();
    }

    // =========================
    // CREATE DEPARTMENT
    // =========================
    public String createDepartment(CreateDepartmentRequest request) {

        Department department = new Department();

        department.setDepartmentName(
                request.getDepartmentName());

        department.setDepartmentCode(
                request.getDepartmentCode());

        departmentRepository.save(department);

        return "Department Created Successfully";
    }

    // =========================
    // VIEW DEPARTMENTS
    // =========================
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    // =========================
    // DELETE DEPARTMENT
    // =========================
    public String deleteDepartment(Integer id) {
        departmentRepository.deleteById(id);
        return "Department Deleted Successfully";
    }

    // =========================
    // CREATE COURSE
    // =========================
    public String createCourse(CreateCourseRequest request) {

        Course course = new Course();

        course.setCourseCode(request.getCourseCode());
        course.setCourseName(request.getCourseName());
        course.setCredits(request.getCredits());
        course.setDepartmentId(request.getDepartmentId());

        courseRepository.save(course);

        return "Course Created Successfully";
    }

    // =========================
    // VIEW COURSES
    // =========================
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    // =========================
    // DELETE COURSE
    // =========================
    public String deleteCourse(Integer id) {
        courseRepository.deleteById(id);
        return "Course Deleted Successfully";
    }

    // =========================
    // ASSIGN COURSE
    // =========================
    public String assignCourse(AssignCourseRequest request) {

        CourseAssignment assignment = new CourseAssignment();

        assignment.setTeacherId(request.getTeacherId());
        assignment.setCourseId(request.getCourseId());

        courseAssignmentRepository.save(assignment);

        return "Course Assigned Successfully";
    }

    // =========================
    // VIEW ASSIGNMENTS
    // =========================
    public List<CourseAssignment> getAllAssignments() {
        return courseAssignmentRepository.findAll();
    }

    // =========================
    // DELETE ASSIGNMENT
    // =========================
    public String deleteAssignment(Integer id) {
        courseAssignmentRepository.deleteById(id);
        return "Assignment Deleted Successfully";
    }
    @Autowired
    private CourseRepository courseRepository;

    public long getCourseCount() {
        return courseRepository.count();
    }
}
