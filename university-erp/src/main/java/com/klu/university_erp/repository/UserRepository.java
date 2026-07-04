package com.klu.university_erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.User;

public interface UserRepository
extends JpaRepository<User,Integer>{

    User findByUsername(
            String username);

}

