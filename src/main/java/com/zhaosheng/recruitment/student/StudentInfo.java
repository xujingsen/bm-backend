package com.zhaosheng.recruitment.student;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

@TableName("student_info")
public class StudentInfo {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @NotBlank(message = "请输入姓名")
    @Size(max = 50, message = "姓名不能超过50个字符")
    private String name;

    @NotNull(message = "请选择性别")
    @Min(value = 1, message = "性别参数不正确")
    @Max(value = 2, message = "性别参数不正确")
    private Integer gender;

    @NotBlank(message = "请输入生源所在地及学校名称")
    @Size(max = 255, message = "生源所在地及学校名称不能超过255个字符")
    private String sourceLocation;

    @NotBlank(message = "请选择考生类型")
    @Pattern(regexp = "^(高考|单招|对口)$", message = "考生类型只能选择高考、单招或对口")
    private String candidateType;

    @NotBlank(message = "请选择身份证号或考生号")
    @Pattern(regexp = "^(ID_CARD|CANDIDATE_NUMBER)$", message = "身份验证方式不正确")
    private String verificationType;

    @NotBlank(message = "请输入身份证号或考生号")
    @Size(max = 20, message = "验证号码不能超过20个字符")
    private String verificationNumber;

    @Size(max = 20, message = "考生号不能超过20个字符")
    private String candidateNumber;

    @Size(max = 18, message = "身份证号不能超过18位")
    private String idCard;

    @NotBlank(message = "请输入联系方式")
    @Pattern(regexp = "^[0-9+\\-\\s]{6,20}$", message = "请输入正确的联系方式")
    private String tel;

    @NotBlank(message = "请输入报考学校")
    @Size(max = 50, message = "报考学校不能超过50个字符")
    private String school;

    @NotBlank(message = "请输入报考专业")
    @Size(max = 50, message = "报考专业不能超过50个字符")
    private String major;

    @Size(max = 50, message = "推荐老师不能超过50个字符")
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime submittedAt;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getSourceLocation() {
        return sourceLocation;
    }

    public void setSourceLocation(String sourceLocation) {
        this.sourceLocation = sourceLocation;
    }

    public String getCandidateType() {
        return candidateType;
    }

    public void setCandidateType(String candidateType) {
        this.candidateType = candidateType;
    }

    public String getVerificationType() {
        return verificationType;
    }

    public void setVerificationType(String verificationType) {
        this.verificationType = verificationType;
    }

    public String getVerificationNumber() {
        return verificationNumber;
    }

    public void setVerificationNumber(String verificationNumber) {
        this.verificationNumber = verificationNumber;
    }

    public String getCandidateNumber() {
        return candidateNumber;
    }

    public void setCandidateNumber(String candidateNumber) {
        this.candidateNumber = candidateNumber;
    }

    public String getIdCard() {
        return idCard;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    public String getTel() {
        return tel;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public String getSchool() {
        return school;
    }

    public void setSchool(String school) {
        this.school = school;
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

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
}

