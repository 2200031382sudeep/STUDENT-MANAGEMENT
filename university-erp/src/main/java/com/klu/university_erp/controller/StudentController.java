package com.klu.university_erp.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klu.university_erp.dto.CourseSlotDTO;
import com.klu.university_erp.entity.CertificateRequest;
import com.klu.university_erp.entity.Course;
import com.klu.university_erp.entity.CourseSlot;
import com.klu.university_erp.entity.StudentCourseSlot;
import com.klu.university_erp.entity.Teacher;
import com.klu.university_erp.repository.CertificateRequestRepository;
import com.klu.university_erp.repository.CourseRepository;
import com.klu.university_erp.repository.CourseSlotRepository;
import com.klu.university_erp.repository.StudentCourseSlotRepository;
import com.klu.university_erp.repository.TeacherRepository;

@RestController
@RequestMapping("/api/student")
@CrossOrigin("*")
public class StudentController {

    @Autowired
    private StudentCourseSlotRepository repository;

    @Autowired
    private CertificateRequestRepository certificateRequestRepository;

    @Autowired
    private CourseSlotRepository courseSlotRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    // =====================
    // COURSE REGISTRATION
    // =====================
    @PostMapping("/register")
    public String register(
            @RequestBody StudentCourseSlot registration) {

        if(registration.getStudentId() == null){
            return "Student ID Missing";
        }

        if(registration.getSlotId() == null){
            return "Slot ID Missing";
        }

        List<StudentCourseSlot> existing =
                repository.findByStudentId(
                        registration.getStudentId());

        for(StudentCourseSlot s : existing){

            if(s.getSlotId().equals(
                    registration.getSlotId())){

                return "Already Registered";
            }
        }

        CourseSlot slot =
                courseSlotRepository
                        .findById(
                                registration.getSlotId())
                        .orElse(null);

        if(slot == null){

            return "Slot Not Found";
        }

        Integer filledSeats =
                slot.getFilledSeats() == null
                ? 0
                : slot.getFilledSeats();

        Integer totalSeats =
                slot.getTotalSeats() == null
                ? 0
                : slot.getTotalSeats();

        if(filledSeats >= totalSeats){

            return "No Seats Available";
        }

        repository.save(registration);

        slot.setFilledSeats(
                filledSeats + 1);

        courseSlotRepository.save(slot);

        return "Course Registered Successfully";
    }

    // =====================
    // AVAILABLE SLOTS
    // =====================
    @GetMapping("/available-slots/{studentId}")
    public List<CourseSlotDTO> availableSlots(
            @PathVariable Integer studentId){

        List<CourseSlotDTO> result =
                new ArrayList<>();

        List<CourseSlot> slots =
                courseSlotRepository.findAll();

        for(CourseSlot slot : slots){

            CourseSlotDTO dto =
                    new CourseSlotDTO();

            dto.setId(
                    slot.getId());

            dto.setSlotName(
                    slot.getSlotName());

            dto.setStartTime(
                    slot.getStartTime());

            dto.setEndTime(
                    slot.getEndTime());

            dto.setFilledSeats(
                    slot.getFilledSeats());

            dto.setTotalSeats(
                    slot.getTotalSeats());

            Course course =
                    courseRepository
                            .findById(
                                    slot.getCourseId())
                            .orElse(null);

            if(course != null){

                dto.setCourseName(
                        course.getCourseName());
            }

            Teacher teacher =
                    teacherRepository
                            .findById(
                                    slot.getTeacherId())
                            .orElse(null);

            if(teacher != null){

                dto.setTeacherName(
                        teacher.getFirstName()
                        + " "
                        + teacher.getLastName());
            }

            result.add(dto);
        }

        return result;
    }

    // =====================
    // MY COURSES
    // =====================
    @GetMapping("/my-courses/{studentId}")
    public List<StudentCourseSlot> myCourses(
            @PathVariable Integer studentId){

        return repository.findByStudentId(
                studentId);
    }

    // =====================
    // CERTIFICATE REQUEST
    // =====================
    @PostMapping("/certificate-request")
    public String requestCertificate(
            @RequestBody CertificateRequest request){

        request.setStatus("PENDING");

        certificateRequestRepository
                .save(request);

        return "Certificate Request Submitted";
    }

    // =====================
    // MY CERTIFICATES
    // =====================
    @GetMapping("/certificates/{studentId}")
    public List<CertificateRequest> getCertificates(
            @PathVariable Integer studentId){

        return certificateRequestRepository
                .findByStudentId(
                        studentId);
    }
}
