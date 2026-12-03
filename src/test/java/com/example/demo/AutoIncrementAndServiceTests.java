package com.example.demo;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.repository.file.*;
import com.example.demo.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AutoIncrementAndServiceTests {

    @Test
    void studentRepositoryAutoIncrementsNumericIds(@TempDir Path tempDir) {
        File file = tempDir.resolve("students.json").toFile();
        StudentRepository repo = new FileStudentRepository(file.getAbsolutePath());

        Student s1 = new Student("Alice", LocalDate.of(2003, 5, 10), "alice@test.com");
        Student saved1 = repo.save(s1);
        assertEquals("1", saved1.getId());

        Student s2 = new Student("Bob", LocalDate.of(2004, 3, 12), "bob@test.com");
        Student saved2 = repo.save(s2);
        assertEquals("2", saved2.getId());

        Student s3 = new Student("Charlie", LocalDate.of(2002, 1, 1), "charlie@test.com");
        Student saved3 = repo.save(s3);
        assertEquals("3", saved3.getId());
    }

    @Test
    void allRepositoriesApplyCorrectPrefixesAndAutoincrement(@TempDir Path tempDir) {
        AssistantRepository assistantRepo = new FileAssistantRepository(tempDir.resolve("assistant.json").toFile().getAbsolutePath());
        Assistant assistant = assistantRepo.save(new Assistant("Assistant 1", Roles.TA));
        assertEquals("a1", assistant.getId());

        CourseRepository courseRepo = new FileCourseRepository(tempDir.resolve("course.json").toFile().getAbsolutePath());
        Course course = courseRepo.save(new Course("Math", 5, "dep1", "r1"));
        assertEquals("c1", course.getId());

        DepartmentRepository departmentRepo = new FileDepartmentRepository(tempDir.resolve("department.json").toFile().getAbsolutePath());
        Department department = departmentRepo.save(new Department("Informatics"));
        assertEquals("dep1", department.getId());

        EnrollmentRepository enrollmentRepo = new FileEnrollmentRepository(tempDir.resolve("enrollment.json").toFile().getAbsolutePath());
        Enrollment enrollment = enrollmentRepo.save(new Enrollment("1", "c1", Grade.A, LocalDate.now()));
        assertEquals("e1", enrollment.getId());

        RoomRepository roomRepo = new FileRoomRepository(tempDir.resolve("room.json").toFile().getAbsolutePath());
        Room room = roomRepo.save(new Room(50.0, "C101"));
        assertEquals("r1", room.getId());

        TeacherRepository teacherRepo = new FileTeacherRepository(tempDir.resolve("teacher.json").toFile().getAbsolutePath());
        Teacher teacher = teacherRepo.save(new Teacher("Prof Smith", "Prof", "dep1", "smith@test.com", LocalDate.now()));
        assertEquals("t1", teacher.getId());

        TeachingAssignmentRepository taRepo = new FileTeachingAssignmentRepository(tempDir.resolve("ta.json").toFile().getAbsolutePath());
        TeachingAssignment ta = taRepo.save(new TeachingAssignment("c1", "t1", ManagingType.Course));
        assertEquals("ta1", ta.getId());

        UniversityRepository universityRepo = new FileUniversityRepository(tempDir.resolve("university.json").toFile().getAbsolutePath());
        University university = universityRepo.save(new University("UBB", "Cluj"));
        assertEquals("u1", university.getId());
    }

    @Test
    void inMemoryRepositoryAlsoAutoIncrements() {
        InMemoryRepository<Student, String> inMemoryRepo = new InMemoryRepository<Student, String>("") {};

        Student s1 = inMemoryRepo.save(new Student("Student 1", LocalDate.now(), "s1@test.com"));
        assertEquals("1", s1.getId());

        Student s2 = inMemoryRepo.save(new Student("Student 2", LocalDate.now(), "s2@test.com"));
        assertEquals("2", s2.getId());
    }

    @Test
    void roomServiceSynchronizesWithUniversity(@TempDir Path tempDir) {
        RoomRepository roomRepo = new FileRoomRepository(tempDir.resolve("room.json").toFile().getAbsolutePath());
        UniversityRepository universityRepo = new FileUniversityRepository(tempDir.resolve("university.json").toFile().getAbsolutePath());

        University university = new University("u1", "Tech Uni", "Cluj", new ArrayList<>(), new ArrayList<>());
        universityRepo.save(university);

        CourseService dummyCourseService = new CourseService(null, null, null, roomRepo, null, null, null);
        RoomService roomService = new RoomService(roomRepo, dummyCourseService, universityRepo);

        Room room = new Room(100.0, "Auditorium");
        Room savedRoom = roomService.saveRoom(room);
        assertEquals("r1", savedRoom.getId());

        University loadedUni = universityRepo.findById("u1");
        assertNotNull(loadedUni.getRooms());
        assertEquals(1, loadedUni.getRooms().size());
        assertEquals("r1", loadedUni.getRooms().get(0).getId());

        savedRoom.setNumber("Auditorium Updated");
        roomService.updateRoom(savedRoom);

        loadedUni = universityRepo.findById("u1");
        assertEquals("Auditorium Updated", loadedUni.getRooms().get(0).getNumber());

        roomService.deleteRoom("r1");
        loadedUni = universityRepo.findById("u1");
        assertEquals(0, loadedUni.getRooms().size());
        assertNull(roomRepo.findById("r1"));
    }

    @Test
    void studentServiceFindAllStudentsPopulatesEnrollments(@TempDir Path tempDir) {
        StudentRepository studentRepo = new FileStudentRepository(tempDir.resolve("student.json").toFile().getAbsolutePath());
        EnrollmentRepository enrollmentRepo = new FileEnrollmentRepository(tempDir.resolve("enrollment.json").toFile().getAbsolutePath());
        EnrollmentService enrollmentService = new EnrollmentService(enrollmentRepo, studentRepo, null);
        StudentService studentService = new StudentService(studentRepo, enrollmentRepo, enrollmentService);

        Student student = studentRepo.save(new Student("Jane", LocalDate.of(2003, 4, 15), "jane@test.com"));
        enrollmentRepo.save(new Enrollment(student.getId(), "c1", Grade.B, LocalDate.now()));

        List<Student> all = studentService.findAllStudents();
        assertEquals(1, all.size());
        assertNotNull(all.get(0).getEnrollments());
        assertEquals(1, all.get(0).getEnrollments().size());
        assertEquals("c1", all.get(0).getEnrollments().get(0).getCourseId());
    }

    @Test
    void enrollmentServiceRejectsDuplicateEnrollment(@TempDir Path tempDir) {
        StudentRepository studentRepo = new FileStudentRepository(tempDir.resolve("student.json").toFile().getAbsolutePath());
        CourseRepository courseRepo = new FileCourseRepository(tempDir.resolve("course.json").toFile().getAbsolutePath());
        EnrollmentRepository enrollmentRepo = new FileEnrollmentRepository(tempDir.resolve("enrollment.json").toFile().getAbsolutePath());

        Student s = studentRepo.save(new Student("Popescu Dan", LocalDate.of(2001, 2, 3), "dan@test.com"));
        Course c = courseRepo.save(new Course("Algorithms", 6, "dep1", "r1"));

        EnrollmentService service = new EnrollmentService(enrollmentRepo, studentRepo, courseRepo);
        service.saveEnrollment(new Enrollment(s.getId(), c.getId(), Grade.A, LocalDate.now()));

        assertThrows(ResponseStatusException.class, () ->
                service.saveEnrollment(new Enrollment(s.getId(), c.getId(), Grade.B, LocalDate.now())));
    }

    @Test
    void teachingAssignmentServiceRejectsDuplicateRole(@TempDir Path tempDir) {
        CourseRepository courseRepo = new FileCourseRepository(tempDir.resolve("course.json").toFile().getAbsolutePath());
        TeacherRepository teacherRepo = new FileTeacherRepository(tempDir.resolve("teacher.json").toFile().getAbsolutePath());
        AssistantRepository assistantRepo = new FileAssistantRepository(tempDir.resolve("assistant.json").toFile().getAbsolutePath());
        TeachingAssignmentRepository taRepo = new FileTeachingAssignmentRepository(tempDir.resolve("ta.json").toFile().getAbsolutePath());

        Course c = courseRepo.save(new Course("Databases", 5, "dep1", "r1"));
        Teacher t = teacherRepo.save(new Teacher("Ionescu", "Lecturer", "dep1", "ionescu@test.com", LocalDate.now()));

        TeachingAssignmentService service = new TeachingAssignmentService(taRepo, courseRepo, teacherRepo, assistantRepo);
        service.saveAssignment(new TeachingAssignment(c.getId(), t.getId(), ManagingType.Course));

        assertThrows(ResponseStatusException.class, () ->
                service.saveAssignment(new TeachingAssignment(c.getId(), t.getId(), ManagingType.Course)));
    }

    @Test
    void studentValidationRejectsFutureBirthDate(@TempDir Path tempDir) {
        StudentRepository studentRepo = new FileStudentRepository(tempDir.resolve("student.json").toFile().getAbsolutePath());
        StudentService service = new StudentService(studentRepo, null, null);

        Student s = new Student("Future Baby", LocalDate.now().plusDays(10), "future@test.com");
        assertThrows(ResponseStatusException.class, () -> service.saveStudent(s));
    }

    @Test
    void courseValidationRejectsNegativeCredits(@TempDir Path tempDir) {
        CourseRepository courseRepo = new FileCourseRepository(tempDir.resolve("course.json").toFile().getAbsolutePath());
        DepartmentRepository deptRepo = new FileDepartmentRepository(tempDir.resolve("dept.json").toFile().getAbsolutePath());
        RoomRepository roomRepo = new FileRoomRepository(tempDir.resolve("room.json").toFile().getAbsolutePath());

        deptRepo.save(new Department("dep1", "CS", new ArrayList<>(), new ArrayList<>()));
        roomRepo.save(new Room("r1", 30.0, "101", new ArrayList<>()));

        CourseService service = new CourseService(courseRepo, null, null, roomRepo, deptRepo, null, null);
        Course c = new Course("Invalid", -2, "dep1", "r1");
        assertThrows(ResponseStatusException.class, () -> service.saveCourse(c));
    }

    @Test
    void roomValidationRejectsNonPositiveCapacity(@TempDir Path tempDir) {
        RoomRepository roomRepo = new FileRoomRepository(tempDir.resolve("room.json").toFile().getAbsolutePath());
        RoomService service = new RoomService(roomRepo, null, new FileUniversityRepository(tempDir.resolve("u.json").toFile().getAbsolutePath()));

        Room r = new Room(0.0, "ZeroRoom");
        assertThrows(ResponseStatusException.class, () -> service.saveRoom(r));
    }

    @Test
    void cascadeDeleteDepartmentCleansUpCoursesAndTeachers(@TempDir Path tempDir) {
        DepartmentRepository deptRepo = new FileDepartmentRepository(tempDir.resolve("dept.json").toFile().getAbsolutePath());
        CourseRepository courseRepo = new FileCourseRepository(tempDir.resolve("course.json").toFile().getAbsolutePath());
        TeacherRepository teacherRepo = new FileTeacherRepository(tempDir.resolve("teacher.json").toFile().getAbsolutePath());
        RoomRepository roomRepo = new FileRoomRepository(tempDir.resolve("room.json").toFile().getAbsolutePath());
        UniversityRepository uniRepo = new FileUniversityRepository(tempDir.resolve("u.json").toFile().getAbsolutePath());
        EnrollmentRepository enrollRepo = new FileEnrollmentRepository(tempDir.resolve("e.json").toFile().getAbsolutePath());
        TeachingAssignmentRepository taRepo = new FileTeachingAssignmentRepository(tempDir.resolve("ta.json").toFile().getAbsolutePath());

        EnrollmentService enrollmentService = new EnrollmentService(enrollRepo, null, courseRepo);
        TeachingAssignmentService taService = new TeachingAssignmentService(taRepo, courseRepo, teacherRepo, null);
        CourseService courseService = new CourseService(courseRepo, enrollRepo, taRepo, roomRepo, deptRepo, enrollmentService, taService);
        TeacherService teacherService = new TeacherService(teacherRepo, taRepo, deptRepo, taService);
        DepartmentService deptService = new DepartmentService(deptRepo, courseService, teacherService, uniRepo);

        Department dept = deptRepo.save(new Department("CS Dept"));
        Room room = roomRepo.save(new Room(40.0, "101"));
        Course course = courseRepo.save(new Course("Java", 5, dept.getId(), room.getId()));
        Teacher teacher = teacherRepo.save(new Teacher("Prof", "Doc", dept.getId(), "prof@test.com", LocalDate.now()));

        assertEquals(1, deptRepo.findAll().size());
        assertEquals(1, courseRepo.findAll().size());
        assertEquals(1, teacherRepo.findAll().size());

        deptService.deleteDepartment(dept.getId());

        assertEquals(0, deptRepo.findAll().size());
        assertEquals(0, courseRepo.findAll().size());
        assertEquals(0, teacherRepo.findAll().size());
    }
}
