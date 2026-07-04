package com.klu.university_erp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.CourseAssignment;

public interface CourseAssignmentRepository
extends JpaRepository<CourseAssignment,Integer>{

    List<CourseAssignment>
    findByTeacherId(Integer teacherId);
}