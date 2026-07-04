package com.klu.university_erp.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="timetable")
public class Timetable {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer id;

    private String dayName;
    private String subjectName;
    private String facultyName;
    private String roomNo;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id=id; }

    public String getDayName() { return dayName; }
    public void setDayName(String dayName) { this.dayName=dayName; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName=subjectName; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName=facultyName; }

    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String roomNo) { this.roomNo=roomNo; }
}