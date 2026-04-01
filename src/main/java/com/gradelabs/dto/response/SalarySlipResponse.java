package com.gradelabs.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.YearMonth;

@Data
public class SalarySlipResponse {
    private Long teacherId;
    private String teacherName;
    private String month;          // e.g., "January 2025"
    private BigDecimal basicSalary;
    private BigDecimal allowances;
    private BigDecimal deductions;
    private BigDecimal netSalary;
    private Integer presentDays;
    private Integer absentDays;
    private Integer leaveDays;
    private String generatedDate;
}