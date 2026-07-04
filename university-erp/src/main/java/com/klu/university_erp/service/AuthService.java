package com.klu.university_erp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klu.university_erp.dto.LoginRequest;
import com.klu.university_erp.dto.LoginResponse;
import com.klu.university_erp.entity.Teacher;
import com.klu.university_erp.entity.User;
import com.klu.university_erp.repository.TeacherRepository;
import com.klu.university_erp.repository.UserRepository;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    public LoginResponse login(
            LoginRequest request) {

        User user =
                userRepository
                .findByUsername(
                        request.getUsername());

        if(user == null){

            throw new RuntimeException(
                    "Invalid Username");
        }

        if(!user.getPasswordHash()
                .equals(
                        request.getPassword())){

            throw new RuntimeException(
                    "Invalid Password");
        }

        LoginResponse response =
                new LoginResponse();

        response.setUserId(
                user.getId());

        response.setRole(
                user.getRole()
                .getRoleName()
                .toUpperCase());

        if(response.getRole()
                .equals("TEACHER")){

            Teacher teacher =
                    teacherRepository
                    .findByUserId(
                            user.getId());

            if(teacher != null){

                response.setTeacherId(
                        teacher.getId());
            }
        }

        return response;
    }
}
