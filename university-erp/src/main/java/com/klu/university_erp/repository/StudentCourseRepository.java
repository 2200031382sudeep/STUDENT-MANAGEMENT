package com.klu.university_erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.StudentCourse;

public interface StudentCourseRepository
        extends JpaRepository<StudentCourse,Integer> {

}