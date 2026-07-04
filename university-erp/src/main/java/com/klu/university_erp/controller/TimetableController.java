package com.klu.university_erp.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klu.university_erp.dto.TimetableDTO;
import com.klu.university_erp.entity.Course;
import com.klu.university_erp.entity.CourseSlot;
import com.klu.university_erp.entity.StudentCourseSlot;
import com.klu.university_erp.entity.Teacher;
import com.klu.university_erp.repository.CourseRepository;
import com.klu.university_erp.repository.CourseSlotRepository;
import com.klu.university_erp.repository.StudentCourseSlotRepository;
import com.klu.university_erp.repository.TeacherRepository;

@RestController
@RequestMapping("/api/timetable")
@CrossOrigin("*")
public class TimetableController {

    @Autowired
    private StudentCourseSlotRepository registrationRepository;

    @Autowired
    private CourseSlotRepository courseSlotRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @GetMapping("/{studentId}")
    public List<TimetableDTO> getTimetable(
            @PathVariable Integer studentId){

        List<TimetableDTO> result =
                new ArrayList<>();

        List<StudentCourseSlot> registrations =
                registrationRepository
                        .findByStudentId(
                                studentId);

        for(StudentCourseSlot reg : registrations){

            CourseSlot slot =
                    courseSlotRepository
                            .findById(
                                    reg.getSlotId())
                            .orElse(null);

            if(slot == null){
                continue;
            }

            Course course =
                    courseRepository
                            .findById(
                                    slot.getCourseId())
                            .orElse(null);

            Teacher teacher =
                    teacherRepository
                            .findById(
                                    slot.getTeacherId())
                            .orElse(null);

            TimetableDTO dto =
                    new TimetableDTO();

            if(course != null){

                dto.setCourseName(
                        course.getCourseName());
            }

            if(teacher != null){

                dto.setTeacherName(
                        teacher.getFirstName()
                        + " "
                        + teacher.getLastName());
            }

            dto.setSlotName(
                    slot.getSlotName());

            dto.setStartTime(
                    slot.getStartTime());

            dto.setEndTime(
                    slot.getEndTime());

            result.add(dto);
        }

        return result;
    }
}