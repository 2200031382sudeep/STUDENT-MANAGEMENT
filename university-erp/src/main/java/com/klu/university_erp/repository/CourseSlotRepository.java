package com.klu.university_erp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klu.university_erp.entity.CourseSlot;

@Repository
public interface CourseSlotRepository
        extends JpaRepository<CourseSlot, Integer> {

    List<CourseSlot> findByTeacherId(
            Integer teacherId);

    List<CourseSlot> findByCourseId(
            Integer courseId);
}