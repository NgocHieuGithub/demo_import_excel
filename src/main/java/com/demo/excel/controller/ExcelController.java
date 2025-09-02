package com.demo.excel.controller;

import com.demo.excel.service.ExcelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/v1.0")
@RequiredArgsConstructor
public class ExcelController {

    private final ExcelService importService;
    @PostMapping("/import")
    public String importExcel() {
        return "";
    }

    @PostMapping("/imports")
    public ResponseEntity<String> importExcels(@RequestParam("file") MultipartFile file) {
        try {
            importService.importSheets(file);
            return ResponseEntity.ok("Import thành công!");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Import thất bại: " + e.getMessage());
        }
    }

    @GetMapping("/export")
    public String exportExcel() {
        return "";
    }

}
