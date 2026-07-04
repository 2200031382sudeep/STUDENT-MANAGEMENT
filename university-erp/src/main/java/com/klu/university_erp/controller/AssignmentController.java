package com.klu.university_erp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klu.university_erp.entity.Assignment;
import com.klu.university_erp.repository.AssignmentRepository;

@RestController
@RequestMapping("/api/assignment")
@CrossOrigin("*")
public class AssignmentController {

    @Autowired
    private AssignmentRepository assignmentRepository;

    @PostMapping("/save")
    public String save(
            @RequestBody Assignment assignment) {

        assignmentRepository.save(assignment);

        return "Assignment Saved";
    }

    @GetMapping("/all")
    public List<Assignment> all() {

        return assignmentRepository.findAll();
    }
}