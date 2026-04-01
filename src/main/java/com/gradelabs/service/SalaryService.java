package com.gradelabs.service;

import com.gradelabs.dto.response.SalarySlipResponse;
import com.gradelabs.entity.Teacher;
import com.gradelabs.entity.User;
import com.gradelabs.repository.AttendanceRepository;
import com.gradelabs.repository.TeacherRepository;
import com.gradelabs.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class SalaryService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;

    public SalaryService(TeacherRepository teacherRepository,
                         UserRepository userRepository,
                         AttendanceRepository attendanceRepository) {
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
        this.attendanceRepository = attendanceRepository;
    }

    public SalarySlipResponse generateSalarySlip(Long teacherId, YearMonth month) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        User user = userRepository.findById(teacher.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Calculate attendance for the month
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        var attendances = attendanceRepository.findByTeacherIdAndDateRange(teacherId, start, end);

        long presentDays = attendances.stream().filter(a -> "PRESENT".equals(a.getStatus())).count();
        long absentDays = attendances.stream().filter(a -> "ABSENT".equals(a.getStatus())).count();
        long leaveDays = attendances.stream().filter(a -> "LEAVE".equals(a.getStatus())).count();

        BigDecimal basicSalary = teacher.getSalary() != null ? teacher.getSalary() : BigDecimal.ZERO;
        BigDecimal allowances = basicSalary.multiply(BigDecimal.valueOf(0.1)); // 10% allowances
        BigDecimal deductionPerAbsent = basicSalary.divide(BigDecimal.valueOf(30), BigDecimal.ROUND_HALF_UP);
        BigDecimal deductions = deductionPerAbsent.multiply(BigDecimal.valueOf(absentDays));
        BigDecimal netSalary = basicSalary.add(allowances).subtract(deductions);

        SalarySlipResponse response = new SalarySlipResponse();
        response.setTeacherId(teacherId);
        response.setTeacherName(user.getFirstName() + " " + user.getLastName());
        response.setMonth(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        response.setBasicSalary(basicSalary);
        response.setAllowances(allowances);
        response.setDeductions(deductions);
        response.setNetSalary(netSalary);
        response.setPresentDays((int) presentDays);
        response.setAbsentDays((int) absentDays);
        response.setLeaveDays((int) leaveDays);
        response.setGeneratedDate(LocalDate.now().toString());
        return response;
    }
}