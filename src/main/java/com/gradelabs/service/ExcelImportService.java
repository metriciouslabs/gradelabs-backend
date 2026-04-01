package com.gradelabs.service;

import com.gradelabs.entity.Attendance;
import com.gradelabs.entity.Mark;
import com.gradelabs.entity.Student;
import com.gradelabs.entity.Teacher;
import com.gradelabs.entity.User;
import com.gradelabs.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelImportService {

    private final AttendanceService attendanceService;
    private final MarkService markService;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final ClassRepository classRepository;
    private final PasswordEncoder passwordEncoder;

    public ExcelImportService(AttendanceService attendanceService,
                              MarkService markService,
                              StudentRepository studentRepository,
                              TeacherRepository teacherRepository,
                              UserRepository userRepository,
                              ClassRepository classRepository,
                              PasswordEncoder passwordEncoder) {
        this.attendanceService = attendanceService;
        this.markService = markService;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
        this.classRepository = classRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void importAttendance(MultipartFile file, Long teacherId) throws IOException {
        List<Attendance> attendances = new ArrayList<>();
        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue; // header
            Attendance att = new Attendance();
            att.setStudentId((long) row.getCell(0).getNumericCellValue());
            att.setDate(row.getCell(1).getLocalDateTimeCellValue().toLocalDate());
            att.setStatus(row.getCell(2).getStringCellValue());
            att.setTeacherId(teacherId);
            attendances.add(att);
        }
        attendanceService.batchInsertAttendance(attendances);
        workbook.close();
    }

    public void importMarks(MultipartFile file, Long teacherId) throws IOException {
        List<Mark> marks = new ArrayList<>();
        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue;
            Mark mark = new Mark();
            mark.setStudentId((long) row.getCell(0).getNumericCellValue());
            mark.setExamId((long) row.getCell(1).getNumericCellValue());
            if (row.getCell(2) != null)
                mark.setChapterId((long) row.getCell(2).getNumericCellValue());
            mark.setMarksObtained(BigDecimal.valueOf(row.getCell(3).getNumericCellValue()));
            mark.setMaxMarks(BigDecimal.valueOf(row.getCell(4).getNumericCellValue()));
            marks.add(mark);
        }
        for (Mark mark : marks) {
            markService.addMarks(mark, teacherId);
        }
        workbook.close();
    }

    public void importStudents(MultipartFile file, Long schoolId) throws IOException {
        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue;
            // Expected columns: firstName, lastName, email, password, rollNumber, fatherName, motherName, parentContact, parentEmail, className, section
            String firstName = getCellValue(row.getCell(0));
            String lastName = getCellValue(row.getCell(1));
            String email = getCellValue(row.getCell(2));
            String password = getCellValue(row.getCell(3));
            String rollNumber = getCellValue(row.getCell(4));
            String fatherName = getCellValue(row.getCell(5));
            String motherName = getCellValue(row.getCell(6));
            String parentContact = getCellValue(row.getCell(7));
            String parentEmail = getCellValue(row.getCell(8));
            String className = getCellValue(row.getCell(9));
            String section = getCellValue(row.getCell(10));

            // Find class entity
            var classOpt = classRepository.findBySchoolIdAndName(schoolId, className).stream()
                    .filter(c -> c.getSection().equals(section))
                    .findFirst();
            if (classOpt.isEmpty()) {
                throw new RuntimeException("Class " + className + " section " + section + " not found for school " + schoolId);
            }
            Long classId = classOpt.get().getId();

            // Create user
            User user = new User();
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setRole("STUDENT");
            userRepository.save(user);

            // Create student
            Student student = new Student();
            student.setUserId(user.getId());
            student.setRollNumber(rollNumber);
            student.setFatherName(fatherName);
            student.setMotherName(motherName);
            student.setParentContact(parentContact);
            student.setParentEmail(parentEmail);
            student.setClassId(classId);
            student.setFeesPaid(BigDecimal.ZERO);
            student.setFeesTotal(BigDecimal.ZERO);
            studentRepository.save(student);
        }
        workbook.close();
    }

    public void importTeachers(MultipartFile file, Long schoolId) throws IOException {
        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue;
            String firstName = getCellValue(row.getCell(0));
            String lastName = getCellValue(row.getCell(1));
            String email = getCellValue(row.getCell(2));
            String password = getCellValue(row.getCell(3));
            String salaryStr = getCellValue(row.getCell(4));
            String specialization = getCellValue(row.getCell(5));

            User user = new User();
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setRole("TEACHER");
            userRepository.save(user);

            Teacher teacher = new Teacher();
            teacher.setUserId(user.getId());
            teacher.setSchoolId(schoolId);
            teacher.setSalary(salaryStr != null ? new BigDecimal(salaryStr) : null);
            teacher.setSpecializationSubject(specialization);
            teacherRepository.save(teacher);
        }
        workbook.close();
    }

    public void importSchools(MultipartFile file) throws IOException {
        // Similar logic for admin import
        Workbook workbook = WorkbookFactory.create(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);
        for (Row row : sheet) {
            if (row.getRowNum() == 0) continue;
            // Implementation similar to student import but for school entity
        }
        workbook.close();
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell))
                    return cell.getLocalDateTimeCellValue().toString();
                else
                    return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            default: return null;
        }
    }
}