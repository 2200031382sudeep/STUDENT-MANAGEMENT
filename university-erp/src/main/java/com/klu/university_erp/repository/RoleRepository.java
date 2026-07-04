package com.klu.university_erp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.Role;

public interface RoleRepository
        extends JpaRepository<Role, Integer> {

    Optional<Role> findByRoleName(String roleName);

}