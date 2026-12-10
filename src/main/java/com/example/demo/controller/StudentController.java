package com.example.demo.controller;

import com.example.demo.dto.createStudentRequestDTO;
import com.example.demo.dto.createStudentResponseDto;
import com.example.demo.dto.updateStudentRequestDto;
import com.example.demo.dto.updateStudentResponseDto;
import com.example.demo.entity.Student;
import com.example.demo.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private StudentService studentService;

    @Autowired
    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<createStudentResponseDto> createStudent(@RequestBody @Valid createStudentRequestDTO studentRequestDTO) {

        //curretly student service will handle the mapping
        //later we create the seprate classes
        createStudentResponseDto createdStudent = studentService.createStudent(studentRequestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdStudent);
    }

    //two ways to getting anything -> path varibale and query parameters
    //but the thing in request para is that the variable name sending and receiving should be same

    @GetMapping("/{id}")
    public ResponseEntity<createStudentResponseDto> getStudent(@PathVariable Long id) {
        createStudentResponseDto studentResp = studentService.getStudent(id);

//        if (!studentResp.isPresent()) return ResponseEntity.notFound().build();
//        if(studentResp == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(studentResp);
    }

    @GetMapping
    public ResponseEntity<List<createStudentResponseDto>> getAllStudent() {
        List<createStudentResponseDto> studentList = studentService.getAllStudent();

//        if (studentList.isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(studentList);

    }

    @PutMapping
    public ResponseEntity<updateStudentResponseDto> updateStudent(@RequestParam Long id,
                                                                  @RequestBody updateStudentRequestDto student) {
        updateStudentResponseDto studentResp = studentService.updateStudent(id, student);

        return ResponseEntity.ok(studentResp);
    }

    @DeleteMapping
    public ResponseEntity<String> deleteStudent(@RequestParam Long id){
        Boolean isDeleted = studentService.deleteStudent(id);

        if(isDeleted) return ResponseEntity.ok("DELETED");
        return ResponseEntity.notFound().build();
    }

    //doesnt changed mapping for patch cuz there can be multiple meaning for patch request
    @PatchMapping("/delete-soft")
    public ResponseEntity<String> deleteStudentSoft(@RequestParam Long id)
    {
        Boolean isDeleted = studentService.deleteStudentSoft(id);

        if(!isDeleted) return ResponseEntity.notFound().build();
        return ResponseEntity.ok("Record Deleted");
    }
}
