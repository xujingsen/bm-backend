package com.zhaosheng.recruitment.student;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public class StudentInfoQuery {

    private long current = 1;
    private long size = 10;
    private String name;
    private String sourceLocation;
    private String school;
    private String candidateType;
    private String major;
    private String remark;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submittedAtStart;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submittedAtEnd;

    public long getCurrent() {
        return current;
    }

    public void setCurrent(long current) {
        this.current = current;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSourceLocation() {
        return sourceLocation;
    }

    public void setSourceLocation(String sourceLocation) {
        this.sourceLocation = sourceLocation;
    }

    public String getSchool() {
        return school;
    }

    public void setSchool(String school) {
        this.school = school;
    }

    public String getCandidateType() {
        return candidateType;
    }

    public void setCandidateType(String candidateType) {
        this.candidateType = candidateType;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getSubmittedAtStart() {
        return submittedAtStart;
    }

    public void setSubmittedAtStart(LocalDateTime submittedAtStart) {
        this.submittedAtStart = submittedAtStart;
    }

    public LocalDateTime getSubmittedAtEnd() {
        return submittedAtEnd;
    }

    public void setSubmittedAtEnd(LocalDateTime submittedAtEnd) {
        this.submittedAtEnd = submittedAtEnd;
    }
}

