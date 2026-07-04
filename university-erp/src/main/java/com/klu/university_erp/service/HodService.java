package com.klu.university_erp.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klu.university_erp.dto.CreateCourseRequest;
import com.klu.university_erp.dto.CreateSlotRequest;
import com.klu.university_erp.entity.Course;
import com.klu.university_erp.entity.CourseSlot;
import com.klu.university_erp.repository.CourseRepository;
import com.klu.university_erp.repository.CourseSlotRepository;

@Service
public class HodService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseSlotRepository courseSlotRepository;

    // =========================
    // CREATE COURSE
    // =========================
    public String createCourse(
        CreateCourseRequest request){

        Course course =
                new Course();

        course.setDepartmentId(
                request.getDepartmentId());

        course.setCourseCode(
                request.getCourseCode());

        course.setCourseName(
                request.getCourseName());

        course.setCredits(
                request.getCredits());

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
    // CREATE SLOT
    // =========================
    public String createSlot(
            CreateSlotRequest request) {

        CourseSlot slot
                = new CourseSlot();

        slot.setCourseId(
                request.getCourseId());

        slot.setTeacherId(
                request.getTeacherId());

        slot.setSlotName(
                request.getSlotName());

        slot.setStartTime(
                request.getStartTime());

        slot.setEndTime(
                request.getEndTime());

        slot.setTotalSeats(
                request.getTotalSeats());

        slot.setFilledSeats(0);

        courseSlotRepository.save(slot);

        return "Slot Created Successfully";
    }

    // =========================
    // VIEW ALL SLOTS
    // =========================
    public List<CourseSlot> getAllSlots() {

        return courseSlotRepository.findAll();
    }
}
