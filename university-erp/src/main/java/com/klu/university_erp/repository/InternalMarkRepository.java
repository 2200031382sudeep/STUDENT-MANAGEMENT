package com.klu.university_erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.InternalMark;

public interface InternalMarkRepository
        extends JpaRepository<InternalMark,Integer> {
}