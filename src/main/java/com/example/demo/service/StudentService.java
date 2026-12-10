package com.example.demo.service;

import com.example.demo.dto.createStudentRequestDTO;
import com.example.demo.dto.createStudentResponseDto;
import com.example.demo.dto.updateStudentRequestDto;
import com.example.demo.dto.updateStudentResponseDto;
import com.example.demo.entity.Student;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.StudentRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public createStudentResponseDto createStudent(createStudentRequestDTO studentRequestDTO) {
        //business logic

        //currently handling maping in service later on it will be inside in mapping class
        Student student = mapToEntity(studentRequestDTO);

        if(emailExists(student))
        {
            throw new DuplicateResourceException(student.getEmail() + " already exist");
        }

        Student studentResp = studentRepository.save(student);

        return maptoDto(studentResp);

    }

    public createStudentResponseDto getStudent(Long id) {
        Student studentResp = studentRepository.findByIdAndDeletedIsFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException(id + " not found"));
//        if(studentResp.isEmpty()) return null;

        return maptoDto(studentResp);
    }

    public List<createStudentResponseDto> getAllStudent() {
        List<Student> studentList = studentRepository.findByDeletedIsFalse();

        List<createStudentResponseDto> responseList = new ArrayList<>();
        for(int i = 0;i < studentList.size();i++){
            responseList.add(maptoDto(studentList.get(i)));
        }

        return responseList;

    }

    public updateStudentResponseDto updateStudent(Long id, updateStudentRequestDto student) {
        Student existingStudent = studentRepository.findByIdAndDeletedIsFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException(id + " dont exist"));

//        Student studentToSave = existingStudent;
        existingStudent.setName(student.getName());
        existingStudent.setRollNo(student.getRollNo());
//         studentToSave.setEmail(student.getEmail());
        existingStudent.setAge(student.getAge());
        existingStudent.setSubject(student.getSubject());
        existingStudent.setUpdatedAt(LocalDateTime.now());

        Student savedStudent = studentRepository.save(existingStudent);
        return mapToUpdateDto(savedStudent);
    }

    public void deleteStudent(Long id) {
        Student studentTodelete = studentRepository.
                findById(id).orElseThrow(() -> new ResourceNotFoundException(id + "id dont exist"));

        studentRepository.delete(studentTodelete);
    }

    public boolean deleteStudentSoft(Long id) {
        Optional<Student> existingStudent = studentRepository.findByIdAndDeletedIsFalse(id);

        if (existingStudent.isEmpty()) return false;

        Student studentToSave = existingStudent.get();
        studentToSave.setDeleted(true);
        studentRepository.save(studentToSave);

        return true;
    }

    private Student mapToEntity(createStudentRequestDTO studentRequestDTO) {
        Student student = new Student();

        student.setName(studentRequestDTO.getName());
        student.setAge(studentRequestDTO.getAge());
        student.setEmail(studentRequestDTO.getEmail());
        student.setRollNo(studentRequestDTO.getRollNo());
        student.setSubject(studentRequestDTO.getSubject());

        student.setCreatedAt(LocalDateTime.now());
        student.setUpdatedAt(LocalDateTime.now());
        student.setDeleted(false);

        return student;
    }

    private createStudentResponseDto maptoDto(Student student) {
        createStudentResponseDto responseDto = new createStudentResponseDto();

        responseDto.setId(student.getId());
        responseDto.setName(student.getName());
        responseDto.setAge(student.getAge());
        responseDto.setEmail(student.getEmail());
        responseDto.setRollNo(student.getRollNo());
        responseDto.setSubject(student.getSubject());

        responseDto.setCreatedAt(student.getCreatedAt());
        responseDto.setUpdatedAt(student.getUpdatedAt());
        responseDto.setMessage("Message saved");

        return responseDto;

    }

    private updateStudentResponseDto mapToUpdateDto(Student student) {
        updateStudentResponseDto responseDto = new updateStudentResponseDto();

        responseDto.setId(student.getId());
        responseDto.setName(student.getName());
        responseDto.setAge(student.getAge());
        responseDto.setEmail(student.getEmail());
        responseDto.setRollNo(student.getRollNo());
        responseDto.setSubject(student.getSubject());

        responseDto.setUpdatedAt(student.getUpdatedAt());
        responseDto.setMessage("Message updated");

        return responseDto;
    }

    private boolean emailExists(Student student){
        //need indexing or query will run longer
        return studentRepository.existsByEmail(student.getEmail());
    }

}
