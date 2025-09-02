package com.demo.excel.service.servieImpl;

import com.demo.excel.model.Object1;
import com.demo.excel.model.Object2;
import com.demo.excel.model.Object3;
import com.demo.excel.service.ExcelService;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.sql.Statement;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExcelServiceImpl implements ExcelService {
    private final Map<String, List<String>> columnNames = new HashMap<>();
    private final Map<String, String> columnId = new HashMap<>();
    private final JdbcTemplate jdbcTemplate;

    @Value("#{'${import.excel}'.split(',')}")
    public List<String> tablesImport;

    @PostConstruct
    public void initDataBaseImport() {
        log.info("initDataBaseImport ........... start");
        getEntityColumns(Object1.class);
        getEntityColumns(Object2.class);
        getEntityColumns(Object3.class);
        log.info("initDataBaseImport ........... Done !");
    }

    @Override
    public void importSheets(MultipartFile file) {
        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                String sheetName = sheet.getSheetName();
                if (tablesImport.contains(sheetName)) {
                    log.info("import sheet: {}", sheetName);
                    importSheetToTable(sheet, sheetName);
                } else {
                    log.info("skip sheet: {}", sheetName);
                }
            }
            log.info("All sheet imported successfully!");
        } catch (Exception e) {
            log.error("Err importSheets, detail: {}", e.getMessage());
        }
    }

    private void importSheetToTable(Sheet sheet, String tableName) {
        List<String> columnsDataBase = columnNames.getOrDefault(tableName, null);
        List<String> validColumns = new ArrayList<>();
        Row header = sheet.getRow(0);
        Map<Integer, String> columnIndexMap = new LinkedHashMap<>();
        boolean isHasColumnId = false;
        for (int i = 0; i < header.getLastCellNum(); i++) {
            String columnExcel = header.getCell(i).getStringCellValue();
            if (columnId.get(tableName).contains(columnExcel.toLowerCase())) {
                isHasColumnId = true;
            }
            if (columnsDataBase.contains(columnExcel.toLowerCase())) {
                validColumns.add(columnExcel);
                columnIndexMap.put(i, columnExcel);
            }
        }
        if (validColumns.isEmpty() || !isHasColumnId) {
            log.error("Validate fail sheet {}", tableName);
            return;
        }

        String sql = buildSQL(validColumns, tableName);

        List<Object[]> listData = new ArrayList<>();
        for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) continue;

            List<Object> rowData = new ArrayList<>();

            for (Integer colIndex : columnIndexMap.keySet()) {
                Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                Object value = getCellValue(cell);
                rowData.add(value);
            }

            listData.add(rowData.toArray(new Object[0]));
        }
        int[] results = new int[0];
        int batchSize = 1000;
        for (int i = 0; i < listData.size(); i += batchSize) {
            int end = Math.min(i + batchSize, listData.size());
            results = jdbcTemplate.batchUpdate(sql, listData.subList(i, end));
        }

        for (int j = 0; j < results.length; j++) {
            if (results[j] == 0) {
                log.warn("Record failed at row {} in batch {} in table {}", j + 2, j / batchSize, tableName);
            }
        }
    }

    private void getEntityColumns(Class<?> clazz) {
        List<String> columns = new ArrayList<>();
        String tableName = clazz.getAnnotation(Table.class).name();
        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(Id.class)) {
                columnId.put(tableName, field.getAnnotation(Column.class).name().toLowerCase());
            }
            String columnName = field.getAnnotation(Column.class).name().toLowerCase();
            columns.add(columnName);
        }
        columnNames.put(tableName, columns);
    }

    private String buildSQL(List<String> validColumns, String tableName) {
        String placeholders = String.join(", ", Collections.nCopies(validColumns.size(), "?"));

        return "INSERT IGNORE INTO " + tableName +
                " (" + String.join(", ", validColumns) + ") " +
                "VALUES (" + placeholders + ")";
    }

    private Object getCellValue(Cell cell) {
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getDateCellValue();
                }
                yield cell.getNumericCellValue();
            }
            case BOOLEAN -> cell.getBooleanCellValue();
            case FORMULA -> cell.getCellFormula();
            default -> null;
        };
    }
}
