package com.klu.university_erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.Student;

public interface StudentRepository
        extends JpaRepository<Student, Integer> {

}