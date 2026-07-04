package com.klu.university_erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.Timetable;

public interface TimetableRepository
extends JpaRepository<Timetable,Integer> {
}