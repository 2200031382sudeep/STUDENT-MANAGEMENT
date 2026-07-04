package com.klu.university_erp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klu.university_erp.dto.AttendanceRequest;
import com.klu.university_erp.dto.InternalMarkRequest;
import com.klu.university_erp.entity.Attendance;
import com.klu.university_erp.entity.CourseSlot;
import com.klu.university_erp.entity.InternalMark;
import com.klu.university_erp.entity.StudentCourseSlot;
import com.klu.university_erp.repository.CourseSlotRepository;
import com.klu.university_erp.repository.StudentCourseSlotRepository;
import com.klu.university_erp.service.TeacherService;

@RestController
@RequestMapping("/api/teacher")
@CrossOrigin("*")
public class TeacherController {

    @Autowired
    private TeacherService teacherService;

    @Autowired
    private CourseSlotRepository courseSlotRepository;

    @Autowired
    private StudentCourseSlotRepository studentCourseSlotRepository;

    @GetMapping("/slots/{teacherId}")
    public List<CourseSlot> getTeacherSlots(
            @PathVariable Integer teacherId){

        return courseSlotRepository
                .findByTeacherId(
                        teacherId);
    }

    @GetMapping("/slot-students/{slotId}")
    public List<StudentCourseSlot>
    getStudentsBySlot(
            @PathVariable Integer slotId){

        return studentCourseSlotRepository
                .findBySlotId(slotId);
    }

    @PostMapping("/attendance")
    public String markAttendance(
            @RequestBody AttendanceRequest request){

        return teacherService
                .markAttendance(request);
    }

    @GetMapping("/attendance")
    public List<Attendance>
    getAttendance(){

        return teacherService
                .getAllAttendance();
    }

    @PostMapping("/internal-marks")
    public String saveInternalMarks(
            @RequestBody InternalMarkRequest request){

        return teacherService
                .saveInternalMarks(request);
    }

    @GetMapping("/internal-marks")
    public List<InternalMark>
    getInternalMarks(){

        return teacherService
                .getAllInternalMarks();
    }

}