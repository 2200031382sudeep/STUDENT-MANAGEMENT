
package com.klu.university_erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.Teacher;

public interface TeacherRepository
        extends JpaRepository<Teacher, Integer> {

    Teacher findByUserId(
            Integer userId);

}

