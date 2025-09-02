package com.demo.excel.service;

import org.springframework.web.multipart.MultipartFile;

public interface ExcelService {
    void importSheets(MultipartFile file);
}
