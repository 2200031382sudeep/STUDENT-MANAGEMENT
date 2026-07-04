package com.klu.university_erp.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klu.university_erp.dto.LoginRequest;
import com.klu.university_erp.dto.LoginResponse;
import com.klu.university_erp.entity.User;
import com.klu.university_erp.repository.UserRepository;
import com.klu.university_erp.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    private static String generatedOtp;

    // =====================================
    // LOGIN
    // =====================================

    @PostMapping("/login")
    public LoginResponse login(
            @RequestBody LoginRequest request){

        return authService.login(
                request);
    }

    // =====================================
    // SEND OTP
    // =====================================

    @PostMapping("/send-otp")
    public String sendOtp(
            @RequestBody Map<String,Object> body){

        try{

            String username =
                    body.get("username")
                    .toString();

            User user =
                    userRepository
                    .findByUsername(
                            username);

            if(user == null){

                return "User Not Found";
            }

            generatedOtp =
                    String.valueOf(
                            (int)(
                                    100000 +
                                    Math.random()*900000
                            )
                    );

            System.out.println(
                    "\n=================================="
            );

            System.out.println(
                    "OTP FOR USER "
                    +
                    username
                    +
                    " : "
                    +
                    generatedOtp
            );

            System.out.println(
                    "==================================\n"
            );

            return "OTP Sent Successfully";

        }
        catch(Exception e){

            e.printStackTrace();

            return "ERROR : "
                    + e.getMessage();
        }
    }

    // =====================================
    // RESET PASSWORD
    // =====================================

    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestBody Map<String,String> body){

        try{

            String otp =
                    body.get("otp");

            if(generatedOtp == null){

                return "Generate OTP First";
            }

            if(!generatedOtp.equals(otp)){

                return "Invalid OTP";
            }

            String username =
                    body.get("username");

            String newPassword =
                    body.get("newPassword");

            User user =
                    userRepository
                    .findByUsername(
                            username);

            if(user == null){

                return "User Not Found";
            }

            user.setPasswordHash(
                    newPassword);

            userRepository.save(
                    user);

            generatedOtp = null;

            return "Password Updated Successfully";

        }
        catch(Exception e){

            e.printStackTrace();

            return "ERROR : "
                    + e.getMessage();
        }
    }
}

