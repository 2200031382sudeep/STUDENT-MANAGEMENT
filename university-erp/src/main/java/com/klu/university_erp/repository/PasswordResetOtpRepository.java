package com.klu.university_erp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.PasswordResetOtp;

public interface PasswordResetOtpRepository
        extends JpaRepository<PasswordResetOtp,Integer> {

    Optional<PasswordResetOtp> findByEmail(String email);
}