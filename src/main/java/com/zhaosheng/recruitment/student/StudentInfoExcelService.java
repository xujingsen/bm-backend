package com.zhaosheng.recruitment.student;

import com.zhaosheng.recruitment.common.BusinessException;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Service
public class StudentInfoExcelService {

    private static final String[] HEADERS = {
            "姓名", "性别", "生源所在地及学校名称", "考生类型", "考生号", "身份证号",
            "联系方式", "报考学校", "报考专业", "推荐老师", "报名时间"
    };
    private static final DateTimeFormatter DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter[] DATE_FORMATTERS = {
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
            DateTimeFormatter.ofPattern("yyyy/M/d H:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy/M/d H:mm"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("yyyy/M/d")
    };

    private final StudentInfoService studentInfoService;

    public StudentInfoExcelService(StudentInfoService studentInfoService) {
        this.studentInfoService = studentInfoService;
    }

    public StudentImportResult importExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要导入的 Excel 文件");
        }
        String filename = file.getOriginalFilename();
        if (filename == null || !(filename.toLowerCase().endsWith(".xlsx") || filename.toLowerCase().endsWith(".xls"))) {
            throw new BusinessException("仅支持 .xlsx 或 .xls 文件");
        }

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {
            if (workbook.getNumberOfSheets() == 0) {
                throw new BusinessException("Excel 中没有工作表");
            }
            Sheet sheet = workbook.getSheetAt(0);
            assertHeaders(sheet);
            DataFormatter formatter = new DataFormatter();
            List<StudentInfo> students = new ArrayList<>();

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isBlankRow(row, formatter)) {
                    continue;
                }
                if (students.size() >= 5000) {
                    throw new BusinessException("单次最多导入5000条数据");
                }
                students.add(readStudent(row, rowIndex + 1, formatter));
            }
            if (students.isEmpty()) {
                throw new BusinessException("Excel 中没有可导入的数据");
            }
            int imported = studentInfoService.saveImported(students);
            return new StudentImportResult(imported);
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new BusinessException("Excel 解析失败，请检查文件格式和数据内容");
        }
    }

    public Workbook createExportWorkbook(List<StudentInfo> students) {
        XSSFWorkbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("招生报名数据");
        Styles styles = createStyles(workbook);
        writeHeader(sheet, styles.headerStyle);

        int rowIndex = 1;
        for (StudentInfo student : students) {
            Row row = sheet.createRow(rowIndex++);
            writeCell(row, 0, student.getName(), styles.bodyStyle);
            writeCell(row, 1, genderText(student.getGender()), styles.bodyStyle);
            writeCell(row, 2, student.getSourceLocation(), styles.bodyStyle);
            writeCell(row, 3, student.getCandidateType(), styles.bodyStyle);
            writeCell(row, 4, student.getCandidateNumber(), styles.bodyStyle);
            writeCell(row, 5, student.getIdCard(), styles.bodyStyle);
            writeCell(row, 6, student.getTel(), styles.bodyStyle);
            writeCell(row, 7, student.getSchool(), styles.bodyStyle);
            writeCell(row, 8, student.getMajor(), styles.bodyStyle);
            writeCell(row, 9, student.getRemark(), styles.bodyStyle);
            writeCell(row, 10, student.getSubmittedAt() == null
                    ? "" : student.getSubmittedAt().format(DISPLAY_FORMATTER), styles.dateStyle);
        }
        configureSheet(sheet, rowIndex);
        return workbook;
    }

    public Workbook createTemplateWorkbook() {
        XSSFWorkbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("导入模板");
        Styles styles = createStyles(workbook);
        writeHeader(sheet, styles.headerStyle);
        addDropdown(sheet, 1, "男,女");
        addDropdown(sheet, 3, "高考,单招,对口");
        configureSheet(sheet, 1);
        return workbook;
    }

    private StudentInfo readStudent(Row row, int excelRowNumber, DataFormatter formatter) {
        StudentInfo student = new StudentInfo();
        student.setName(readText(row, 0, formatter));
        try {
            student.setGender(parseGender(readText(row, 1, formatter)));
        } catch (BusinessException exception) {
            throw new BusinessException("Excel 第" + excelRowNumber + "行：性别只能填写男或女");
        }
        student.setSourceLocation(readText(row, 2, formatter));
        student.setCandidateType(readText(row, 3, formatter));
        student.setCandidateNumber(readText(row, 4, formatter));
        student.setIdCard(readText(row, 5, formatter));
        student.setTel(readText(row, 6, formatter));
        student.setSchool(readText(row, 7, formatter));
        student.setMajor(readText(row, 8, formatter));
        student.setRemark(readText(row, 9, formatter));
        student.setSubmittedAt(readDateTime(row.getCell(10), excelRowNumber, formatter));
        return student;
    }

    private Integer parseGender(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String normalized = value.trim();
        if ("男".equals(normalized) || "1".equals(normalized)) {
            return 1;
        }
        if ("女".equals(normalized) || "2".equals(normalized)) {
            return 2;
        }
        throw new BusinessException("Invalid gender");
    }

    private LocalDateTime readDateTime(Cell cell, int excelRowNumber, DataFormatter formatter) {
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return null;
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            Date date = cell.getDateCellValue();
            return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        }
        String value = formatter.formatCellValue(cell).trim();
        if (!StringUtils.hasText(value)) {
            return null;
        }
        for (DateTimeFormatter dateFormatter : DATE_FORMATTERS) {
            try {
                LocalDate date = LocalDate.parse(value, dateFormatter);
                return date.atStartOfDay();
            } catch (DateTimeParseException ignored) {
                // Try the next supported format.
            }
            try {
                return LocalDateTime.parse(value, dateFormatter);
            } catch (DateTimeParseException ignored) {
                // Try the next supported format.
            }
        }
        throw new BusinessException("Excel 第" + excelRowNumber
                + "行：报名时间格式不正确，请使用 yyyy-MM-dd HH:mm:ss 或 yyyy-MM-dd");
    }

    private String readText(Row row, int column, DataFormatter formatter) {
        Cell cell = row.getCell(column);
        return cell == null ? "" : formatter.formatCellValue(cell).trim();
    }

    private boolean isBlankRow(Row row, DataFormatter formatter) {
        for (int column = 0; column <= 10; column++) {
            Cell cell = row.getCell(column);
            if (cell != null && StringUtils.hasText(formatter.formatCellValue(cell))) {
                return false;
            }
        }
        return true;
    }

    private void assertHeaders(Sheet sheet) {
        Row header = sheet.getRow(0);
        if (header == null) {
            throw new BusinessException("Excel 缺少表头，请使用系统模板");
        }
        DataFormatter formatter = new DataFormatter();
        for (int i = 0; i < HEADERS.length; i++) {
            String actual = formatter.formatCellValue(header.getCell(i)).trim();
            if (!HEADERS[i].equals(actual)) {
                throw new BusinessException("Excel 表头不正确，请下载系统模板后填写");
            }
        }
    }

    private void writeHeader(Sheet sheet, CellStyle style) {
        Row header = sheet.createRow(0);
        header.setHeightInPoints(28);
        for (int i = 0; i < HEADERS.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(HEADERS[i]);
            cell.setCellStyle(style);
        }
    }

    private void writeCell(Row row, int column, Object value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value == null ? "" : String.valueOf(value));
        cell.setCellStyle(style);
    }

    private void configureSheet(Sheet sheet, int rowCount) {
        int[] widths = {14, 10, 32, 14, 22, 22, 18, 22, 22, 18, 24};
        for (int i = 0; i < widths.length; i++) {
            sheet.setColumnWidth(i, widths[i] * 256);
        }
        sheet.createFreezePane(0, 1);
        if (rowCount > 1) {
            sheet.setAutoFilter(new org.apache.poi.ss.util.CellRangeAddress(0, rowCount - 1, 0, 10));
        }
    }

    private void addDropdown(Sheet sheet, int column, String options) {
        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint =
                helper.createExplicitListConstraint(options.split(","));
        CellRangeAddressList range = new CellRangeAddressList(1, 1000, column, column);
        DataValidation validation = helper.createValidation(constraint, range);
        validation.setShowErrorBox(true);
        sheet.addValidationData(validation);
    }

    private Styles createStyles(Workbook workbook) {
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.DARK_TEAL.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        Font headerFont = workbook.createFont();
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        CellStyle bodyStyle = workbook.createCellStyle();
        bodyStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        bodyStyle.setBorderBottom(BorderStyle.HAIR);
        bodyStyle.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());

        CellStyle dateStyle = workbook.createCellStyle();
        dateStyle.cloneStyleFrom(bodyStyle);
        dateStyle.setDataFormat(workbook.createDataFormat().getFormat("yyyy-mm-dd hh:mm:ss"));
        return new Styles(headerStyle, bodyStyle, dateStyle);
    }

    private String genderText(Integer gender) {
        if (gender == null) {
            return "";
        }
        return gender == 1 ? "男" : "女";
    }

    private static class Styles {
        private final CellStyle headerStyle;
        private final CellStyle bodyStyle;
        private final CellStyle dateStyle;

        private Styles(CellStyle headerStyle, CellStyle bodyStyle, CellStyle dateStyle) {
            this.headerStyle = headerStyle;
            this.bodyStyle = bodyStyle;
            this.dateStyle = dateStyle;
        }
    }
}

