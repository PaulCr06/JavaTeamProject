package com.example.demo.config;

import com.example.demo.model.Assistant;
import com.example.demo.model.Course;
import com.example.demo.model.Department;
import com.example.demo.model.Enrollment;
import com.example.demo.model.Identifiable;
import com.example.demo.model.Room;
import com.example.demo.model.Student;
import com.example.demo.model.Teacher;
import com.example.demo.model.TeachingAssignment;
import com.example.demo.model.University;
import com.example.demo.repository.AssistantRepository;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.CrudRepository;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.RoomRepository;
import com.example.demo.repository.StudentRepository;
import com.example.demo.repository.TeacherRepository;
import com.example.demo.repository.TeachingAssignmentRepository;
import com.example.demo.repository.UniversityRepository;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

@Component
public class SampleDataLoader implements ApplicationRunner {
    private final StorageModeManager storageModeManager;
    private final ObjectMapper objectMapper;
    private final ObjectProvider<TransactionTemplate> transactionTemplates;
    private final AssistantRepository assistantRepository;
    private final CourseRepository courseRepository;
    private final DepartmentRepository departmentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final RoomRepository roomRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final TeachingAssignmentRepository teachingAssignmentRepository;
    private final UniversityRepository universityRepository;

    public SampleDataLoader(
            StorageModeManager storageModeManager,
            ObjectMapper objectMapper,
            ObjectProvider<TransactionTemplate> transactionTemplates,
            AssistantRepository assistantRepository,
            CourseRepository courseRepository,
            DepartmentRepository departmentRepository,
            EnrollmentRepository enrollmentRepository,
            RoomRepository roomRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            TeachingAssignmentRepository teachingAssignmentRepository,
            UniversityRepository universityRepository) {
        this.storageModeManager = storageModeManager;
        this.objectMapper = objectMapper;
        this.transactionTemplates = transactionTemplates;
        this.assistantRepository = assistantRepository;
        this.courseRepository = courseRepository;
        this.departmentRepository = departmentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.roomRepository = roomRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.teachingAssignmentRepository = teachingAssignmentRepository;
        this.universityRepository = universityRepository;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        StorageMode initialMode = storageModeManager.getCurrentMode();
        try {
            storageModeManager.setCurrentMode(StorageMode.MEMORY);
            loadSampleDataIfEmpty();

            if (storageModeManager.isMysqlAvailable()) {
                storageModeManager.setCurrentMode(StorageMode.MYSQL);
                TransactionTemplate transactionTemplate = transactionTemplates.getIfAvailable();
                if (transactionTemplate != null) {
                    transactionTemplate.executeWithoutResult(status -> {
                        try {
                            loadSampleDataIfEmpty();
                        } catch (IOException e) {
                            throw new UncheckedIOException(e);
                        }
                    });
                } else {
                    loadSampleDataIfEmpty();
                }
            }
        } finally {
            storageModeManager.setCurrentMode(initialMode);
        }
    }

    private void loadSampleDataIfEmpty() throws IOException {
        if (hasSampleData()) {
            return;
        }

        List<University> universities = readEntities("university.json", University.class);
        for (University university : universities) {
            university.setDepartments(new ArrayList<>());
            university.setRooms(new ArrayList<>());
        }
        saveEntities(universities, universityRepository);
        saveEntities(readEntities("department.json", Department.class), departmentRepository);
        saveEntities(readEntities("room.json", Room.class), roomRepository);
        saveEntities(readEntities("student.json", Student.class), studentRepository);
        saveEntities(readEntities("teacher.json", Teacher.class), teacherRepository);
        saveEntities(readEntities("assistant.json", Assistant.class), assistantRepository);
        saveEntities(readEntities("course.json", Course.class), courseRepository);
        saveEntities(readEntities("enrollment.json", Enrollment.class), enrollmentRepository);
        saveEntities(readEntities("teachingassignment.json", TeachingAssignment.class), teachingAssignmentRepository);

        University university = universityRepository.findById("u5");
        if (university != null) {
            university.setDepartments(departmentRepository.findAll());
            university.setRooms(roomRepository.findAll());
            universityRepository.update(university);
        }
    }

    private boolean hasSampleData() {
        return !assistantRepository.findAll().isEmpty()
                || !courseRepository.findAll().isEmpty()
                || !departmentRepository.findAll().isEmpty()
                || !enrollmentRepository.findAll().isEmpty()
                || !roomRepository.findAll().isEmpty()
                || !studentRepository.findAll().isEmpty()
                || !teacherRepository.findAll().isEmpty()
                || !teachingAssignmentRepository.findAll().isEmpty()
                || !universityRepository.findAll().isEmpty();
    }

    private <T extends Identifiable<String>> List<T> readEntities(String fileName, Class<T> entityClass) throws IOException {
        JavaType listType = objectMapper.getTypeFactory().constructCollectionType(List.class, entityClass);
        try (InputStream input = new ClassPathResource("data/" + fileName).getInputStream()) {
            return objectMapper.readValue(input, listType);
        }
    }

    private <T extends Identifiable<String>> void saveEntities(List<T> entities, CrudRepository<T, String> repository) {
        for (T entity : entities) {
            repository.save(entity);
        }
    }
}
