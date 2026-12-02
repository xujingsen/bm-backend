package com.zhaosheng.recruitment.student;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

class StudentInfoExcelServiceTest {

    private final StudentInfoExcelService excelService = new StudentInfoExcelService(null);

    @Test
    void createsTemplateWithExpectedHeaders() throws Exception {
        try (Workbook workbook = excelService.createTemplateWorkbook()) {
            Sheet sheet = workbook.getSheetAt(0);
            Row header = sheet.getRow(0);

            assertThat(header.getCell(0).getStringCellValue()).isEqualTo("姓名");
            assertThat(header.getCell(3).getStringCellValue()).isEqualTo("考生类型");
            assertThat(header.getCell(9).getStringCellValue()).isEqualTo("推荐老师");
            assertThat(header.getCell(10).getStringCellValue()).isEqualTo("报名时间");
        }
    }

    @Test
    void exportsStoredFields() throws Exception {
        StudentInfo student = new StudentInfo();
        student.setName("测试考生");
        student.setGender(1);
        student.setSourceLocation("测试中学");
        student.setCandidateType("高考");
        student.setCandidateNumber("20260001");
        student.setIdCard("140000200001010011");
        student.setTel("13800138000");
        student.setSchool("测试大学");
        student.setMajor("计算机科学与技术");
        student.setRemark("测试老师");
        student.setSubmittedAt(LocalDateTime.of(2026, 12, 1, 17, 20, 36));

        try (Workbook workbook = excelService.createExportWorkbook(Collections.singletonList(student))) {
            Row row = workbook.getSheetAt(0).getRow(1);

            assertThat(row.getCell(0).getStringCellValue()).isEqualTo("测试考生");
            assertThat(row.getCell(1).getStringCellValue()).isEqualTo("男");
            assertThat(row.getCell(8).getStringCellValue()).isEqualTo("计算机科学与技术");
            assertThat(row.getCell(9).getStringCellValue()).isEqualTo("测试老师");
            assertThat(row.getCell(10).getStringCellValue()).isEqualTo("2026-12-01 17:20:36");
        }
    }
}

