package com.customer.service;

import com.customer.dto.CustomerDTO;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ExcelService {
    
    @Autowired
    private CustomerService customerService;
    
    private static final int BATCH_SIZE = 1000; // Process 1000 records at a time
    
    public Map<String, Object> processBulkCustomerUpload(MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger processedCount = new AtomicInteger(0);
        
        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(inputStream)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            int totalRows = sheet.getPhysicalNumberOfRows() - 1; // Skip header
            
            result.put("totalRecords", totalRows);
            
            // Process in batches to avoid memory issues
            List<CustomerDTO> batch = new ArrayList<>(BATCH_SIZE);
            
            for (int rowIndex = 1; rowIndex <= totalRows; rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;
                
                try {
                    CustomerDTO customerDTO = parseRowToCustomerDTO(row);
                    batch.add(customerDTO);
                    processedCount.incrementAndGet();
                    
                    // Process batch when it reaches BATCH_SIZE
                    if (batch.size() >= BATCH_SIZE) {
                        processBatch(batch, successCount, errors);
                        batch.clear();
                    }
                    
                } catch (Exception e) {
                    errors.add("Row " + (rowIndex + 1) + ": " + e.getMessage());
                }
            }
            
            // Process remaining records
            if (!batch.isEmpty()) {
                processBatch(batch, successCount, errors);
            }
            
            result.put("successCount", successCount.get());
            result.put("processedCount", processedCount.get());
            result.put("errors", errors);
            result.put("message", "Upload completed. Successful: " + successCount.get() + 
                    ", Failed: " + errors.size());
            
        } catch (Exception e) {
            result.put("error", "Failed to process file: " + e.getMessage());
        }
        
        return result;
    }
    
    private void processBatch(List<CustomerDTO> batch, AtomicInteger successCount, List<String> errors) {
        for (CustomerDTO customerDTO : batch) {
            try {
                customerService.createCustomer(customerDTO);
                successCount.incrementAndGet();
            } catch (Exception e) {
                errors.add("Customer " + customerDTO.getName() + ": " + e.getMessage());
            }
        }
    }
    
    private CustomerDTO parseRowToCustomerDTO(Row row) {
        CustomerDTO dto = new CustomerDTO();
        
        // Expected columns: Name, DateOfBirth, NIC, MobileNumbers
        dto.setName(getCellValueAsString(row.getCell(0)));
        dto.setDateOfBirth(LocalDate.parse(getCellValueAsString(row.getCell(1))));
        dto.setNicNumber(getCellValueAsString(row.getCell(2)));
        
        String mobiles = getCellValueAsString(row.getCell(3));
        if (mobiles != null && !mobiles.isEmpty()) {
            dto.setMobileNumbers(Arrays.asList(mobiles.split(",")));
        } else {
            dto.setMobileNumbers(new ArrayList<>());
        }
        
        // Validate mandatory fields
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new RuntimeException("Name is mandatory");
        }
        if (dto.getNicNumber() == null || dto.getNicNumber().trim().isEmpty()) {
            throw new RuntimeException("NIC number is mandatory");
        }
        if (dto.getDateOfBirth() == null) {
            throw new RuntimeException("Date of birth is mandatory");
        }
        
        return dto;
    }
    
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return null;
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toLocalDate().toString();
                }
                return String.valueOf((long) cell.getNumericCellValue());
            default:
                return null;
        }
    }
}