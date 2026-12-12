package com.example.demo.service;

import com.example.demo.model.Department;
import com.example.demo.model.Teacher;
import com.example.demo.model.TeachingAssignment;
import com.example.demo.repository.DepartmentRepository;
import com.example.demo.repository.TeacherRepository;
import com.example.demo.repository.TeachingAssignmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class TeacherService {
    private final TeacherRepository teacherRepository;
    private final TeachingAssignmentRepository teachingAssignmentRepository;
    private final DepartmentRepository departmentRepository;
    private final TeachingAssignmentService teachingAssignmentService;

    public TeacherService(TeacherRepository teacherRepository, TeachingAssignmentRepository teachingAssignmentRepository,
                          DepartmentRepository departmentRepository, TeachingAssignmentService teachingAssignmentService) {
        this.teachingAssignmentRepository = teachingAssignmentRepository;
        this.teacherRepository = teacherRepository;
        this.departmentRepository = departmentRepository;
        this.teachingAssignmentService = teachingAssignmentService;
    }

    private void validateTeacher(Teacher teacher) {
        if (teacher == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Teacher cannot be null!");
        }
        if (teacher.getName() == null || teacher.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Teacher name must not be empty!");
        }
        if (teacher.getEmail() == null || teacher.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Teacher email must not be empty!");
        }
        if (teacher.getDepartmentId() == null || teacher.getDepartmentId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Department ID must not be empty!");
        }
        if (departmentRepository.findById(teacher.getDepartmentId()) == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Department with this ID does not exist!");
        }
    }

    public Teacher saveTeacher(Teacher teacher) {
        validateTeacher(teacher);

        Department department = departmentRepository.findById(teacher.getDepartmentId());
        Teacher savedTeacher = teacherRepository.save(teacher);
        if (department.getTeachers() == null) {
            department.setTeachers(new ArrayList<>());
        }
        department.getTeachers().add(savedTeacher);
        departmentRepository.update(department);

        return savedTeacher;
    }

    public Teacher updateTeacher(Teacher teacher) {
        if (teacher == null || teacher.getId() == null) {
            return null;
        }
        validateTeacher(teacher);

        Teacher existing = teacherRepository.findById(teacher.getId());
        if (existing == null) {
            return null;
        }

        Department oldDepartment = departmentRepository.findById(existing.getDepartmentId());
        if (oldDepartment != null && oldDepartment.getTeachers() != null) {
            oldDepartment.getTeachers().removeIf(t -> t.getId().equals(existing.getId()));
            departmentRepository.update(oldDepartment);
        }

        teacher.setAssignments(existing.getAssignments());
        Teacher updatedTeacher = teacherRepository.update(teacher);
        Department targetDepartment = departmentRepository.findById(updatedTeacher.getDepartmentId());
        if (targetDepartment.getTeachers() == null) {
            targetDepartment.setTeachers(new ArrayList<>());
        }
        targetDepartment.getTeachers().add(updatedTeacher);
        departmentRepository.update(targetDepartment);
        return updatedTeacher;
    }

    public List<Teacher> findAllTeachers() {
        return teacherRepository.findAll();
    }

    public ListQuery.Result<Teacher> searchTeachers(String nameFilter, String emailFilter, String sort,
                                                    String direction) {
        Map<String, Comparator<Teacher>> sortOptions = Map.of(
                "name", Comparator.comparing(Teacher::getName, Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)),
                "title", Comparator.comparing(Teacher::getTitle, Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)));
        return ListQuery.apply(findAllTeachers(), sort, direction, "name", sortOptions,
                item -> ListQuery.contains(item.getName(), nameFilter)
                        && ListQuery.contains(item.getEmail(), emailFilter));
    }

    public Teacher getTeacherById(String id) {
        if (id == null) {
            return null;
        }
        Teacher teacher = teacherRepository.findById(id);
        if (teacher != null && teachingAssignmentRepository != null) {
            List<TeachingAssignment> assignments = new ArrayList<>();
            for (TeachingAssignment assignment : teachingAssignmentRepository.findAll()) {
                if (id.equals(assignment.getStaffId())) {
                    assignments.add(assignment);
                }
            }
            teacher.setAssignments(assignments);
        }
        return teacher;
    }

    public void deleteTeacher(String id) {
        Teacher existing = teacherRepository.findById(id);
        if (existing == null) {
            return;
        }

        Department department = departmentRepository.findById(existing.getDepartmentId());
        if (department != null && department.getTeachers() != null) {
            department.getTeachers().removeIf(t -> t.getId().equals(id));
            departmentRepository.update(department);
        }

        if (teachingAssignmentRepository != null && teachingAssignmentService != null) {
            for (TeachingAssignment assignment : teachingAssignmentRepository.findAll()) {
                if (id.equals(assignment.getStaffId())) {
                    teachingAssignmentService.deleteAssignment(assignment.getId());
                }
            }
        }
        teacherRepository.delete(id);
    }
}
