package com.klu.university_erp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.StudentCourseSlot;

public interface StudentCourseSlotRepository
extends JpaRepository<StudentCourseSlot,Integer>{

    List<StudentCourseSlot>
    findByStudentId(Integer studentId);

    List<StudentCourseSlot>
    findBySlotId(Integer slotId);

}