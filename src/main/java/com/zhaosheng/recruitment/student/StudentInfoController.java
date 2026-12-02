package com.zhaosheng.recruitment.student;

import com.zhaosheng.recruitment.common.ApiResponse;
import com.zhaosheng.recruitment.common.PageResult;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/student-info")
public class StudentInfoController {

    private final StudentInfoService studentInfoService;
    private final StudentInfoExcelService excelService;

    public StudentInfoController(StudentInfoService studentInfoService,
                                 StudentInfoExcelService excelService) {
        this.studentInfoService = studentInfoService;
        this.excelService = excelService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    public ApiResponse<PageResult<StudentInfo>> page(StudentInfoQuery query) {
        return ApiResponse.success(studentInfoService.page(query));
    }

    @PostMapping
    public ApiResponse<StudentInfo> create(@Valid @RequestBody StudentInfo studentInfo) {
        return ApiResponse.success(studentInfoService.create(studentInfo));
    }

    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<StudentImportResult> importExcel(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(excelService.importExcel(file));
    }

    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public void export(StudentInfoQuery query, HttpServletResponse response) throws IOException {
        List<StudentInfo> students = studentInfoService.listForExport(query);
        try (Workbook workbook = excelService.createExportWorkbook(students)) {
            prepareExcelResponse(response, "招生报名数据");
            workbook.write(response.getOutputStream());
        }
    }

    @GetMapping("/template")
    @PreAuthorize("hasRole('ADMIN')")
    public void template(HttpServletResponse response) throws IOException {
        try (Workbook workbook = excelService.createTemplateWorkbook()) {
            prepareExcelResponse(response, "招生报名导入模板");
            workbook.write(response.getOutputStream());
        }
    }

    private void prepareExcelResponse(HttpServletResponse response, String name) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String filename = name + "_" + timestamp + ".xlsx";
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8.name()).replace("+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build().toString());
        response.setHeader("X-Export-Filename", encoded);
    }
}

