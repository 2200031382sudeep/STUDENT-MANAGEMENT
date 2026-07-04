package com.klu.university_erp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klu.university_erp.dto.CreateCourseRequest;
import com.klu.university_erp.dto.CreateSlotRequest;
import com.klu.university_erp.entity.CertificateRequest;
import com.klu.university_erp.entity.Course;
import com.klu.university_erp.entity.CourseSlot;
import com.klu.university_erp.repository.CertificateRequestRepository;
import com.klu.university_erp.service.HodService;

@RestController
@RequestMapping("/api/hod")
@CrossOrigin("*")
public class HodController {

    @Autowired
    private HodService hodService;

    @Autowired
    private CertificateRequestRepository certificateRequestRepository;

    // =====================================
    // CREATE COURSE
    // =====================================
    @PostMapping("/create-course")
    public String createCourse(
            @RequestBody CreateCourseRequest request) {

        return hodService.createCourse(request);
    }

    // =====================================
    // VIEW COURSES
    // =====================================
    @GetMapping("/courses")
    public List<Course> getCourses() {

        return hodService.getAllCourses();
    }

    // =====================================
    // CREATE SLOT
    // =====================================
    @PostMapping("/create-slot")
    public String createSlot(
            @RequestBody CreateSlotRequest request) {

        return hodService.createSlot(request);
    }

    // =====================================
    // VIEW SLOTS
    // =====================================
    @GetMapping("/slots")
    public List<CourseSlot> getSlots() {

        return hodService.getAllSlots();
    }

    // =====================================
    // CERTIFICATE REQUESTS
    // =====================================
    @GetMapping("/certificate-requests")
    public List<CertificateRequest> getCertificateRequests() {

        return certificateRequestRepository.findAll();
    }

    // =====================================
    // APPROVE CERTIFICATE
    // =====================================
    @PutMapping("/approve-certificate/{id}")
    public String approveCertificate(
            @PathVariable Integer id) {

        CertificateRequest request
                = certificateRequestRepository
                        .findById(id)
                        .orElse(null);

        if (request == null) {
            return "Certificate Request Not Found";
        }

        request.setStatus("APPROVED");

        certificateRequestRepository.save(request);

        return "Certificate Approved Successfully";
    }

    // =====================================
    // REJECT CERTIFICATE
    // =====================================
    @PutMapping("/reject-certificate/{id}")
    public String rejectCertificate(
            @PathVariable Integer id) {

        CertificateRequest request
                = certificateRequestRepository
                        .findById(id)
                        .orElse(null);

        if (request == null) {
            return "Certificate Request Not Found";
        }

        request.setStatus("REJECTED");

        certificateRequestRepository.save(request);

        return "Certificate Rejected Successfully";
    }

    // =====================================
    // DASHBOARD COUNTS
    // =====================================
    @GetMapping("/course-count")
    public long getCourseCount() {

        return hodService.getAllCourses().size();
    }

    @GetMapping("/certificate-count")
    public long getCertificateCount() {

        return certificateRequestRepository.count();
    }
}
