package com.klu.university_erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.Department;

public interface DepartmentRepository
        extends JpaRepository<Department, Integer> {

}