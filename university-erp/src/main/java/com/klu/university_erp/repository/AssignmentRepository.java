package com.klu.university_erp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.Assignment;

public interface AssignmentRepository
extends JpaRepository<Assignment,Integer>{

    List<Assignment>
    findBySlotId(Integer slotId);

}