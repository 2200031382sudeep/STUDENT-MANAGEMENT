package com.klu.university_erp.dto;

public class CreateHodRequest {

    private String username;
    private String email;
    private Integer departmentId;
    private String password;

public String getPassword() {
    return password;
}

public void setPassword(String password) {
    this.password = password;
}
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }
}