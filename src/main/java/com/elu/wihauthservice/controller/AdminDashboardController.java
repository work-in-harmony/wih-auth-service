package com.elu.wihauthservice.controller;


import com.elu.wihauthservice.dto.ResponseDto;
import com.elu.wihauthservice.feign.ProjectFeginCleint;
import com.elu.wihauthservice.feign.SubscriptionFeignClient;
import com.elu.wihauthservice.feign.dto.SalesReportDto;
import com.elu.wihauthservice.model.Users;
import com.elu.wihauthservice.repo.UsersRepo;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Row;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {

    private final SubscriptionFeignClient subscriptionFeignClient;
    private final UsersRepo usersRepo;
    private final ProjectFeginCleint projectFeginCleint;

    public AdminDashboardController(SubscriptionFeignClient subscriptionFeignClient, UsersRepo usersRepo, ProjectFeginCleint projectFeginCleint) {
        this.subscriptionFeignClient = subscriptionFeignClient;
        this.usersRepo = usersRepo;
        this.projectFeginCleint = projectFeginCleint;
    }

    @GetMapping("/admin")
    public ResponseEntity<ResponseDto> admin() {
        try {

        ResponseDto responseDto = ResponseDto.builder()
                .message("Success")
                .status("200")
                .success(true)
                .build();
            return ResponseEntity.ok(responseDto);
        } catch (Exception e) {
            ResponseDto responseDto = ResponseDto.builder()
                    .success(false)
                    .status("failed")
                    .message("not admin")
                    .code("404").build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseDto);
        }
    }

    @GetMapping("/test")
    public String test() {
        System.out.println("inside test");
        return "test";
    }

    @PostMapping("/sales-report")
    public List<Object> getSalesReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date endDate) {
        System.out.println("inside getSalesReport startDate " + startDate + " endDate " + endDate);
        return subscriptionFeignClient.getSalesReport(startDate, endDate);
    }

    @GetMapping("/sales-graph")
    public List<SalesReportDto> getSalesGraph(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date startDate,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date endDate,
                                              @RequestParam(defaultValue = "MONTH") String groupBy) {
        System.out.println("inside getSalesGraph startDate " + startDate + " endDate " + endDate);
        return subscriptionFeignClient.getSalesGraphReport(startDate, endDate, groupBy);
    }

    @GetMapping("/sales-graph/excel")
    public void downloadSalesReportExcel(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date endDate,
            @RequestParam(defaultValue = "MONTH") String groupBy,
            HttpServletResponse response) throws IOException {

        List<SalesReportDto> reportList = subscriptionFeignClient.getSalesGraphReport(startDate, endDate, groupBy);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=sales-report.xlsx");

        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("Sales Report");

        // Header
        XSSFRow header = sheet.createRow(0);
        String[] columns = {"Period", "Basic Sales", "Pro Sales", "Total Sales", "Basic Count", "Pro Count"};
        for (int i = 0; i < columns.length; i++) {
            header.createCell(i).setCellValue(columns[i]);
        }

        // Data rows
        int rowNum = 1;
        for (SalesReportDto dto : reportList) {
            XSSFRow row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(dto.getPeriod());
            row.createCell(1).setCellValue(dto.getBasicSales());
            row.createCell(2).setCellValue(dto.getProSales());
            row.createCell(3).setCellValue(dto.getTotalSales());
            row.createCell(4).setCellValue(dto.getBasicCount());
            row.createCell(5).setCellValue(dto.getProCount());
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @GetMapping("/sales-graph/pdf")
    public void downloadSalesReportPdf(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date endDate,
            @RequestParam(defaultValue = "MONTH") String groupBy,
            HttpServletResponse response) throws IOException, DocumentException {

        List<SalesReportDto> reportList = subscriptionFeignClient.getSalesGraphReport(startDate, endDate, groupBy);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=sales-report.pdf");

        Document document = new Document();
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        document.add(new Paragraph("Sales Report"));
        document.add(new Paragraph("Period: " + startDate + " - " + endDate));
        document.add(new Paragraph("Group By: " + groupBy));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(6);
        table.addCell("Period");
        table.addCell("Basic Sales");
        table.addCell("Pro Sales");
        table.addCell("Total Sales");
        table.addCell("Basic Count");
        table.addCell("Pro Count");

        for (SalesReportDto dto : reportList) {
            table.addCell(dto.getPeriod());
            table.addCell(String.valueOf(dto.getBasicSales()));
            table.addCell(String.valueOf(dto.getProSales()));
            table.addCell(String.valueOf(dto.getTotalSales()));
            table.addCell(String.valueOf(dto.getBasicCount()));
            table.addCell(String.valueOf(dto.getProCount()));
        }

        document.add(table);
        document.close();
    }

    @GetMapping("/users")
    public Page<Users> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return usersRepo.findAll(PageRequest.of(page, size));
    }


    @PutMapping("/users/{id}/toggle-block")
    public Users toggleBlock(@PathVariable String id) {
        System.out.println("toggleBlock indise");
        Users user = usersRepo.findById(UUID.fromString(id))
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setBlocked(user.getBlocked() == null ? true : !user.getBlocked());
        return usersRepo.save(user);
    }

    @GetMapping("/projects")
    public ResponseEntity<?> getProjects() {
        return projectFeginCleint.getProjectSummary();
    }
}

