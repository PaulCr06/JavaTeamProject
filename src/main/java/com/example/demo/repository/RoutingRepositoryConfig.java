package com.example.demo.repository;

import com.example.demo.config.StorageModeManager;
import com.example.demo.model.*;
import com.example.demo.repository.db.*;
import com.example.demo.repository.file.*;
import com.example.demo.repository.memory.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class RoutingRepositoryConfig {

    @Bean
    @Primary
    public AssistantRepository routingAssistantRepository(StorageModeManager modeManager,
                                                          FileAssistantRepository fileRepo,
                                                          MemoryAssistantRepository memoryRepo,
                                                          ObjectProvider<DBAssistantRepository> dbRepo) {
        return new RoutingAssistantRepository(modeManager, fileRepo, memoryRepo, dbRepo.getIfAvailable());
    }

    @Bean
    @Primary
    public CourseRepository routingCourseRepository(StorageModeManager modeManager,
                                                    FileCourseRepository fileRepo,
                                                    MemoryCourseRepository memoryRepo,
                                                    ObjectProvider<DBCourseRepository> dbRepo) {
        return new RoutingCourseRepository(modeManager, fileRepo, memoryRepo, dbRepo.getIfAvailable());
    }

    @Bean
    @Primary
    public DepartmentRepository routingDepartmentRepository(StorageModeManager modeManager,
                                                            FileDepartmentRepository fileRepo,
                                                            MemoryDepartmentRepository memoryRepo,
                                                            ObjectProvider<DBDepartmentRepository> dbRepo) {
        return new RoutingDepartmentRepository(modeManager, fileRepo, memoryRepo, dbRepo.getIfAvailable());
    }

    @Bean
    @Primary
    public EnrollmentRepository routingEnrollmentRepository(StorageModeManager modeManager,
                                                            FileEnrollmentRepository fileRepo,
                                                            MemoryEnrollmentRepository memoryRepo,
                                                            ObjectProvider<DBEnrollmentRepository> dbRepo) {
        return new RoutingEnrollmentRepository(modeManager, fileRepo, memoryRepo, dbRepo.getIfAvailable());
    }

    @Bean
    @Primary
    public RoomRepository routingRoomRepository(StorageModeManager modeManager,
                                                FileRoomRepository fileRepo,
                                                MemoryRoomRepository memoryRepo,
                                                ObjectProvider<DBRoomRepository> dbRepo) {
        return new RoutingRoomRepository(modeManager, fileRepo, memoryRepo, dbRepo.getIfAvailable());
    }

    @Bean
    @Primary
    public StudentRepository routingStudentRepository(StorageModeManager modeManager,
                                                      FileStudentRepository fileRepo,
                                                      MemoryStudentRepository memoryRepo,
                                                      ObjectProvider<DBStudentRepository> dbRepo) {
        return new RoutingStudentRepository(modeManager, fileRepo, memoryRepo, dbRepo.getIfAvailable());
    }

    @Bean
    @Primary
    public TeacherRepository routingTeacherRepository(StorageModeManager modeManager,
                                                      FileTeacherRepository fileRepo,
                                                      MemoryTeacherRepository memoryRepo,
                                                      ObjectProvider<DBTeacherRepository> dbRepo) {
        return new RoutingTeacherRepository(modeManager, fileRepo, memoryRepo, dbRepo.getIfAvailable());
    }

    @Bean
    @Primary
    public TeachingAssignmentRepository routingTeachingAssignmentRepository(StorageModeManager modeManager,
                                                                            FileTeachingAssignmentRepository fileRepo,
                                                                            MemoryTeachingAssignmentRepository memoryRepo,
                                                                            ObjectProvider<DBTeachingAssignmentRepository> dbRepo) {
        return new RoutingTeachingAssignmentRepository(modeManager, fileRepo, memoryRepo, dbRepo.getIfAvailable());
    }

    @Bean
    @Primary
    public UniversityRepository routingUniversityRepository(StorageModeManager modeManager,
                                                            FileUniversityRepository fileRepo,
                                                            MemoryUniversityRepository memoryRepo,
                                                            ObjectProvider<DBUniversityRepository> dbRepo) {
        return new RoutingUniversityRepository(modeManager, fileRepo, memoryRepo, dbRepo.getIfAvailable());
    }

    private static class RoutingAssistantRepository extends RoutingRepository<Assistant, String> implements AssistantRepository {
        RoutingAssistantRepository(StorageModeManager m, AssistantRepository f, AssistantRepository mem, AssistantRepository db) {
            super(m, f, mem, db);
        }
    }

    private static class RoutingCourseRepository extends RoutingRepository<Course, String> implements CourseRepository {
        RoutingCourseRepository(StorageModeManager m, CourseRepository f, CourseRepository mem, CourseRepository db) {
            super(m, f, mem, db);
        }
    }

    private static class RoutingDepartmentRepository extends RoutingRepository<Department, String> implements DepartmentRepository {
        RoutingDepartmentRepository(StorageModeManager m, DepartmentRepository f, DepartmentRepository mem, DepartmentRepository db) {
            super(m, f, mem, db);
        }
    }

    private static class RoutingEnrollmentRepository extends RoutingRepository<Enrollment, String> implements EnrollmentRepository {
        RoutingEnrollmentRepository(StorageModeManager m, EnrollmentRepository f, EnrollmentRepository mem, EnrollmentRepository db) {
            super(m, f, mem, db);
        }
    }

    private static class RoutingRoomRepository extends RoutingRepository<Room, String> implements RoomRepository {
        RoutingRoomRepository(StorageModeManager m, RoomRepository f, RoomRepository mem, RoomRepository db) {
            super(m, f, mem, db);
        }
    }

    private static class RoutingStudentRepository extends RoutingRepository<Student, String> implements StudentRepository {
        RoutingStudentRepository(StorageModeManager m, StudentRepository f, StudentRepository mem, StudentRepository db) {
            super(m, f, mem, db);
        }
    }

    private static class RoutingTeacherRepository extends RoutingRepository<Teacher, String> implements TeacherRepository {
        RoutingTeacherRepository(StorageModeManager m, TeacherRepository f, TeacherRepository mem, TeacherRepository db) {
            super(m, f, mem, db);
        }
    }

    private static class RoutingTeachingAssignmentRepository extends RoutingRepository<TeachingAssignment, String> implements TeachingAssignmentRepository {
        RoutingTeachingAssignmentRepository(StorageModeManager m, TeachingAssignmentRepository f, TeachingAssignmentRepository mem, TeachingAssignmentRepository db) {
            super(m, f, mem, db);
        }
    }

    private static class RoutingUniversityRepository extends RoutingRepository<University, String> implements UniversityRepository {
        RoutingUniversityRepository(StorageModeManager m, UniversityRepository f, UniversityRepository mem, UniversityRepository db) {
            super(m, f, mem, db);
        }
    }
}