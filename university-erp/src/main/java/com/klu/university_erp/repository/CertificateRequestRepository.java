package com.klu.university_erp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.university_erp.entity.CertificateRequest;

public interface CertificateRequestRepository
extends JpaRepository<CertificateRequest,Integer>{

    List<CertificateRequest>
    findByStudentId(Integer studentId);

}