package com.zhaosheng.recruitment.student;

import com.zhaosheng.recruitment.common.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.validation.Validator;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentInfoServiceTest {

    @Mock
    private StudentInfoMapper studentInfoMapper;

    @Mock
    private Validator validator;

    @InjectMocks
    private StudentInfoService studentInfoService;

    @Test
    void createUsesServerTimeAndChecksIdCardUniqueness() {
        StudentInfo student = validStudent();
        student.setSubmittedAt(LocalDateTime.of(2000, 1, 1, 0, 0));
        when(studentInfoMapper.selectCount(any())).thenReturn(0L);
        when(studentInfoMapper.insert(any(StudentInfo.class))).thenReturn(1);

        LocalDateTime before = LocalDateTime.now(ZoneId.of("Asia/Shanghai"));
        StudentInfo created = studentInfoService.create(student);
        LocalDateTime after = LocalDateTime.now(ZoneId.of("Asia/Shanghai"));

        assertThat(created.getSubmittedAt()).isBetween(before, after);
        verify(studentInfoMapper).selectCount(any());
        verify(studentInfoMapper).insert(student);
    }

    @Test
    void rejectsDuplicateIdCard() {
        StudentInfo student = validStudent();
        when(studentInfoMapper.selectCount(any())).thenReturn(1L);

        assertThatThrownBy(() -> studentInfoService.create(student))
                .isInstanceOf(BusinessException.class)
                .hasMessage("您已经报名过")
                .extracting("code")
                .isEqualTo(409);
        verify(studentInfoMapper, never()).insert(any(StudentInfo.class));
    }

    @Test
    void supportsCandidateNumberAsUnifiedVerificationNumber() {
        StudentInfo student = validStudent();
        student.setVerificationType("CANDIDATE_NUMBER");
        student.setVerificationNumber("20260001");
        student.setIdCard("");
        when(studentInfoMapper.selectCount(any())).thenReturn(0L);
        when(studentInfoMapper.insert(any(StudentInfo.class))).thenReturn(1);

        StudentInfo created = studentInfoService.create(student);

        assertThat(created.getVerificationNumber()).isEqualTo("20260001");
        assertThat(created.getCandidateNumber()).isEqualTo("20260001");
        assertThat(created.getIdCard()).isNull();
        verify(studentInfoMapper).insert(student);
    }

    private StudentInfo validStudent() {
        StudentInfo student = new StudentInfo();
        student.setName("测试考生");
        student.setGender(1);
        student.setSourceLocation("测试中学");
        student.setCandidateType("高考");
        student.setVerificationType("ID_CARD");
        student.setVerificationNumber("140000200001010011");
        student.setCandidateNumber("20260001");
        student.setIdCard("140000200001010011");
        student.setTel("13800138000");
        student.setSchool("测试大学");
        student.setMajor("计算机科学与技术");
        return student;
    }
}
