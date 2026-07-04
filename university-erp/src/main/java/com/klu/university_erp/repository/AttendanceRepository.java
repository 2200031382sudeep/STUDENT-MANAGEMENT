package com.klu.university_erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.Attendance;

public interface AttendanceRepository
        extends JpaRepository<Attendance,Integer> {

}