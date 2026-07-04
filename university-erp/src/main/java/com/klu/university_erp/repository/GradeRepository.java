package com.klu.university_erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.Grade;

public interface GradeRepository
extends JpaRepository<Grade,Integer> {
}