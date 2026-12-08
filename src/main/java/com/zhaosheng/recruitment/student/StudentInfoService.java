package com.zhaosheng.recruitment.student;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhaosheng.recruitment.common.BusinessException;
import com.zhaosheng.recruitment.common.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StudentInfoService {

    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Shanghai");

    private final StudentInfoMapper studentInfoMapper;
    private final Validator validator;

    public StudentInfoService(StudentInfoMapper studentInfoMapper, Validator validator) {
        this.studentInfoMapper = studentInfoMapper;
        this.validator = validator;
    }

    @Transactional
    public StudentInfo create(StudentInfo studentInfo) {
        normalize(studentInfo);
        studentInfo.setId(null);
        studentInfo.setSubmittedAt(LocalDateTime.now(APP_ZONE));
        ensureNotDuplicated(studentInfo);
        studentInfoMapper.insert(studentInfo);
        return studentInfo;
    }

    public PageResult<StudentInfo> page(StudentInfoQuery query) {
        long current = Math.max(query.getCurrent(), 1);
        long size = Math.min(Math.max(query.getSize(), 1), 100);
        Page<StudentInfo> page = new Page<>(current, size);
        return PageResult.from(studentInfoMapper.selectPage(page, buildQuery(query)));
    }

    public List<StudentInfo> listForExport(StudentInfoQuery query) {
        LambdaQueryWrapper<StudentInfo> wrapper = buildQuery(query);
        wrapper.last("LIMIT 50000");
        return studentInfoMapper.selectList(wrapper);
    }

    @Transactional
    public int saveImported(List<StudentInfo> students) {
        if (students == null || students.isEmpty()) {
            return 0;
        }
        if (students.size() > 5000) {
            throw new BusinessException("单次最多导入5000条数据");
        }

        LocalDateTime now = LocalDateTime.now(APP_ZONE);
        Set<String> fileIdCards = new HashSet<>();
        for (int i = 0; i < students.size(); i++) {
            StudentInfo student = students.get(i);
            normalize(student);
            if (student.getSubmittedAt() == null) {
                student.setSubmittedAt(now);
            }
            Set<ConstraintViolation<StudentInfo>> violations = validator.validate(student);
            if (!violations.isEmpty()) {
                String messages = violations.stream()
                        .map(ConstraintViolation::getMessage)
                        .collect(Collectors.joining("；"));
                throw new BusinessException("Excel 第" + (i + 2) + "行：" + messages);
            }
            if (!fileIdCards.add(student.getIdCard())) {
                throw new BusinessException("Excel 第" + (i + 2) + "行：身份证号在文件中重复");
            }
        }

        List<StudentInfo> existing = studentInfoMapper.selectList(Wrappers.<StudentInfo>lambdaQuery()
                .in(StudentInfo::getIdCard, fileIdCards));
        if (!existing.isEmpty()) {
            throw new BusinessException("导入失败：名单中有学生已经报名过");
        }

        for (StudentInfo student : students) {
            studentInfoMapper.insert(student);
        }
        return students.size();
    }

    private LambdaQueryWrapper<StudentInfo> buildQuery(StudentInfoQuery query) {
        LambdaQueryWrapper<StudentInfo> wrapper = Wrappers.lambdaQuery();
        addLike(wrapper, StudentInfo::getName, query.getName());
        addLike(wrapper, StudentInfo::getSourceLocation, query.getSourceLocation());
        addLike(wrapper, StudentInfo::getSchool, query.getSchool());
        addLike(wrapper, StudentInfo::getCandidateType, query.getCandidateType());
        addLike(wrapper, StudentInfo::getMajor, query.getMajor());
        addLike(wrapper, StudentInfo::getRemark, query.getRemark());
        if (query.getSubmittedAtStart() != null && query.getSubmittedAtEnd() != null
                && query.getSubmittedAtStart().isAfter(query.getSubmittedAtEnd())) {
            throw new BusinessException("开始时间不能晚于结束时间");
        }
        if (query.getSubmittedAtStart() != null) {
            wrapper.ge(StudentInfo::getSubmittedAt, query.getSubmittedAtStart());
        }
        if (query.getSubmittedAtEnd() != null) {
            wrapper.le(StudentInfo::getSubmittedAt, query.getSubmittedAtEnd());
        }
        wrapper.orderByDesc(StudentInfo::getSubmittedAt).orderByDesc(StudentInfo::getId);
        return wrapper;
    }

    private void addLike(LambdaQueryWrapper<StudentInfo> wrapper,
                         com.baomidou.mybatisplus.core.toolkit.support.SFunction<StudentInfo, ?> column,
                         String value) {
        if (StringUtils.hasText(value)) {
            wrapper.like(column, value.trim());
        }
    }

    private void ensureNotDuplicated(StudentInfo studentInfo) {
        Long idCardCount = studentInfoMapper.selectCount(Wrappers.<StudentInfo>lambdaQuery()
                .eq(StudentInfo::getIdCard, studentInfo.getIdCard()));
        if (idCardCount != null && idCardCount > 0) {
            throw new BusinessException(409, "您已经报名过");
        }
    }

    private void normalize(StudentInfo studentInfo) {
        studentInfo.setName(trim(studentInfo.getName()));
        studentInfo.setSourceLocation(trim(studentInfo.getSourceLocation()));
        studentInfo.setCandidateType(trim(studentInfo.getCandidateType()));
        studentInfo.setCandidateNumber(trimToNull(studentInfo.getCandidateNumber()));
        studentInfo.setIdCard(upperTrim(studentInfo.getIdCard()));
        studentInfo.setTel(trim(studentInfo.getTel()));
        studentInfo.setSchool(trim(studentInfo.getSchool()));
        studentInfo.setMajor(trim(studentInfo.getMajor()));
        studentInfo.setRemark(trim(studentInfo.getRemark()));
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String upperTrim(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? "" : trimmed.toUpperCase();
    }
}

