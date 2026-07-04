package com.klu.university_erp.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klu.university_erp.dto.AttendanceRequest;
import com.klu.university_erp.dto.InternalMarkRequest;
import com.klu.university_erp.entity.Attendance;
import com.klu.university_erp.entity.InternalMark;
import com.klu.university_erp.repository.AttendanceRepository;
import com.klu.university_erp.repository.InternalMarkRepository;

@Service
public class TeacherService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private InternalMarkRepository internalMarkRepository;

    // =========================
    // ATTENDANCE
    // =========================
    public String markAttendance(
            AttendanceRequest request) {

        try {

            Attendance attendance
                    = new Attendance();

            attendance.setStudentId(
                    request.getStudentId());

            attendance.setCourseId(
                    request.getCourseId());

            attendance.setAttendanceDate(
                    LocalDate.now());

            attendance.setStatus(
                    request.getStatus());

            attendanceRepository.save(
                    attendance);

            return "Attendance Marked Successfully";

        } catch (Exception e) {

            e.printStackTrace();

            return "ERROR : "
                    + e.getMessage();
        }
    }

    // =========================
    // VIEW ATTENDANCE
    // =========================
    public List<Attendance>
            getAllAttendance() {

        return attendanceRepository
                .findAll();
    }

    // =========================
    // SAVE INTERNAL MARKS
    // =========================
    public String saveInternalMarks(
            InternalMarkRequest request) {

        try {

            InternalMark mark
                    = new InternalMark();

            mark.setStudentId(
                    request.getStudentId());

            mark.setCourseId(
                    request.getCourseId());

            mark.setMarks(
                    request.getMarks());

            internalMarkRepository
                    .save(mark);

            return "Internal Marks Saved Successfully";

        } catch (Exception e) {

            e.printStackTrace();

            return "ERROR : "
                    + e.getMessage();
        }
    }

    // =========================
    // VIEW INTERNAL MARKS
    // =========================
    public List<InternalMark>
            getAllInternalMarks() {

        return internalMarkRepository
                .findAll();
    }

    // =========================
    // GRADE CALCULATION
    // =========================
    public String calculateGrade(
            Double marks) {

        if (marks >= 90) {
            return "O";
        }

        if (marks >= 80) {
            return "A+";
        }

        if (marks >= 70) {
            return "A";
        }

        if (marks >= 60) {
            return "B";
        }

        if (marks >= 50) {
            return "C";
        }

        return "F";
    }
}
