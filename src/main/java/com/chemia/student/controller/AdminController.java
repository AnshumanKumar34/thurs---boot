package com.chemia.student.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.chemia.student.entity.Admin;
import com.chemia.student.entity.Student;
import com.chemia.student.enums.Role;
import com.chemia.student.service.AdminService;
import com.chemia.student.service.StudentService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:4200")
public class AdminController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private AdminService adminService;

    // ✅ View admin profile (by id)
    @GetMapping("/profile/{id}")
    public ResponseEntity<?> getAdminProfile(@PathVariable Long id) {
        try {
            Optional<Admin> admin = adminService.getAdminById(id);
            if (admin.isPresent()) {
                return ResponseEntity.ok(admin.get());
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ✅ Update admin profile
    @PutMapping("/profile/update/{id}")
    public ResponseEntity<?> updateAdminProfile(@PathVariable Long id, @RequestBody Admin admin) {
        try {
            admin.setId(id);
            Admin updated = adminService.saveAdmin(admin);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    // ✅ Add Student by admin
    @PostMapping("/add")
    public ResponseEntity<?> addStudent(@RequestBody Student student) {
        try {
            Student savedStudent = studentService.saveStudent(student);
            return ResponseEntity.ok(savedStudent);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error adding student: " + e.getMessage());
        }
    }

    // ✅ Update Student by admin
 // ✅ Update Student by admin
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateStudentByAdmin(@PathVariable Long id, @RequestBody Student studentDetails) {
        try {
            Optional<Student> existingStudentOpt = studentService.getStudentById(id);

            if (existingStudentOpt.isPresent()) {
                Student existingStudent = existingStudentOpt.get();

                // ✅ Update allowed fields
                if (studentDetails.getName() != null) existingStudent.setName(studentDetails.getName());
                if (studentDetails.getDepartment() != null) existingStudent.setDepartment(studentDetails.getDepartment());
                if (studentDetails.getPhone() != null) existingStudent.setPhone(studentDetails.getPhone());
                if (studentDetails.getCourse() != null) existingStudent.setCourse(studentDetails.getCourse());
                if (studentDetails.getEmail() != null) existingStudent.setEmail(studentDetails.getEmail());
                if (studentDetails.getRollNumber() != null) existingStudent.setRollNumber(studentDetails.getRollNumber());

                // 🔒 Enforce role
                existingStudent.setRole(Role.STUDENT);

                // 🔒 Keep old password if none provided
                if (studentDetails.getPassword() != null && !studentDetails.getPassword().isBlank()) {
                    existingStudent.setPassword(studentDetails.getPassword());
                }

                Student updatedStudent = studentService.saveStudent(existingStudent);
                updatedStudent.setPassword(null); // hide password in response

                return ResponseEntity.ok(updatedStudent);
            }

            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error updating student: " + e.getMessage());
        }
    }



    // ✅ Delete student by admin
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        try {
            studentService.deleteStudent(id);
            return ResponseEntity.ok("Student deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error deleting student: " + e.getMessage());
        }
    }

    // ✅ List all students by admin
    @GetMapping("/all")
    public ResponseEntity<?> getAllStudents() {
        try {
            List<Student> students = studentService.getAllStudents();
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error fetching students: " + e.getMessage());
        }
    }

    // ✅ Search by name by admin
    @GetMapping("/search/name")
    public ResponseEntity<?> searchByName(@RequestParam String name) {
        try {
            List<Student> students = studentService.searchStudentsByName(name);
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error searching students: " + e.getMessage());
        }
    }

    // ✅ Search by roll number by admin
    @GetMapping("/search/roll")
    public ResponseEntity<?> searchByRollNumber(@RequestParam Long rollNumber) {
        try {
            Optional<Student> student = studentService.getStudentByRollNumber(rollNumber);
            if (student.isPresent()) {
                return ResponseEntity.ok(student.get());
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error searching student: " + e.getMessage());
        }
    }

}