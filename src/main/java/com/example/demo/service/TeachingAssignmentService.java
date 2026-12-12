package com.example.demo.service;

import com.example.demo.model.Assistant;
import com.example.demo.model.Course;
import com.example.demo.model.TeachingAssignment;
import com.example.demo.model.Teacher;
import com.example.demo.repository.AssistantRepository;
import com.example.demo.repository.CourseRepository;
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
public class TeachingAssignmentService {
    private final TeachingAssignmentRepository assignmentRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final AssistantRepository assistantRepository;

    public TeachingAssignmentService(TeachingAssignmentRepository assignmentRepository, CourseRepository courseRepository,
                                     TeacherRepository teacherRepository, AssistantRepository assistantRepository) {
        this.assignmentRepository = assignmentRepository;
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
        this.assistantRepository = assistantRepository;
    }

    public TeachingAssignment saveAssignment(TeachingAssignment assignment) {
        if (assignment == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Teaching assignment cannot be null!");
        }
        if (assignment.getCourseId() == null || assignment.getCourseId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Course ID must not be empty!");
        }
        if (assignment.getStaffId() == null || assignment.getStaffId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Staff ID must not be empty!");
        }

        Course course = courseRepository.findById(assignment.getCourseId());
        if (course == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Course with this ID does not exist!");
        }
        if (teacherRepository.findById(assignment.getStaffId()) == null
                && assistantRepository.findById(assignment.getStaffId()) == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Teacher or Assistant with this ID does not exist!");
        }

        if (assignment.getManaging() != null) {
            boolean alreadyAssigned = assignmentRepository.findAll().stream()
                    .anyMatch(a -> assignment.getCourseId().equals(a.getCourseId())
                            && assignment.getStaffId().equals(a.getStaffId())
                            && assignment.getManaging() == a.getManaging());
            if (alreadyAssigned) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Staff member already has this managing role for this course!");
            }
        }

        TeachingAssignment savedAssignment = assignmentRepository.save(assignment);
        addToCourse(course, savedAssignment);
        courseRepository.update(course);
        addToStaff(savedAssignment.getStaffId(), savedAssignment);
        return savedAssignment;
    }

    public TeachingAssignment updateAssignment(TeachingAssignment assignment) {
        if (assignment == null || assignment.getId() == null) {
            return null;
        }

        TeachingAssignment existing = assignmentRepository.findById(assignment.getId());
        if (existing == null) {
            return null;
        }

        if (assignment.getCourseId() == null || assignment.getCourseId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Course ID must not be empty!");
        }
        if (assignment.getStaffId() == null || assignment.getStaffId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Staff ID must not be empty!");
        }
        if (assignment.getManaging() == null) {
            assignment.setManaging(existing.getManaging());
        }

        Course targetCourse = courseRepository.findById(assignment.getCourseId());
        if (targetCourse == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Course with this ID does not exist!");
        }
        if (teacherRepository.findById(assignment.getStaffId()) == null
                && assistantRepository.findById(assignment.getStaffId()) == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Teacher or Assistant with this ID does not exist!");
        }

        if (assignment.getManaging() != null) {
            boolean duplicateOther = assignmentRepository.findAll().stream()
                    .anyMatch(a -> !a.getId().equals(assignment.getId())
                            && assignment.getCourseId().equals(a.getCourseId())
                            && assignment.getStaffId().equals(a.getStaffId())
                            && assignment.getManaging() == a.getManaging());
            if (duplicateOther) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error: Staff member already has this managing role for this course!");
            }
        }

        Course oldCourse = courseRepository.findById(existing.getCourseId());
        if (oldCourse != null && oldCourse.getAssignments() != null) {
            oldCourse.getAssignments().removeIf(a -> a.getId().equals(existing.getId()));
            courseRepository.update(oldCourse);
        }
        removeFromStaff(existing.getStaffId(), existing.getId());

        TeachingAssignment updatedAssignment = assignmentRepository.update(assignment);
        targetCourse = courseRepository.findById(updatedAssignment.getCourseId());
        addToCourse(targetCourse, updatedAssignment);
        courseRepository.update(targetCourse);
        addToStaff(updatedAssignment.getStaffId(), updatedAssignment);
        return updatedAssignment;
    }

    public List<TeachingAssignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    public ListQuery.Result<TeachingAssignment> searchAssignments(String courseFilter, String staffFilter,
                                                                   String sort, String direction) {
        Map<String, Comparator<TeachingAssignment>> sortOptions = Map.of(
                "courseId", Comparator.comparing(TeachingAssignment::getCourseId,
                        Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)),
                "staffId", Comparator.comparing(TeachingAssignment::getStaffId,
                        Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER)));
        return ListQuery.apply(getAllAssignments(), sort, direction, "courseId", sortOptions,
                item -> ListQuery.contains(item.getCourseId(), courseFilter)
                        && ListQuery.contains(item.getStaffId(), staffFilter));
    }

    public TeachingAssignment getAssignmentById(String id) {
        return assignmentRepository.findById(id);
    }

    public void deleteAssignment(String id) {
        TeachingAssignment existing = assignmentRepository.findById(id);
        if (existing != null) {
            Course course = courseRepository.findById(existing.getCourseId());
            if (course != null && course.getAssignments() != null) {
                course.getAssignments().removeIf(a -> a.getId().equals(id));
                courseRepository.update(course);
            }
            removeFromStaff(existing.getStaffId(), id);
        }
        assignmentRepository.delete(id);
    }

    private void addToCourse(Course course, TeachingAssignment assignment) {
        if (course.getAssignments() == null) {
            course.setAssignments(new ArrayList<>());
        }
        course.getAssignments().add(assignment);
    }

    private void addToStaff(String staffId, TeachingAssignment assignment) {
        Teacher teacher = teacherRepository.findById(staffId);
        if (teacher != null) {
            if (teacher.getAssignments() == null) {
                teacher.setAssignments(new ArrayList<>());
            }
            teacher.getAssignments().add(assignment);
            teacherRepository.update(teacher);
        }

        Assistant assistant = assistantRepository.findById(staffId);
        if (assistant != null) {
            if (assistant.getAssignments() == null) {
                assistant.setAssignments(new ArrayList<>());
            }
            assistant.getAssignments().add(assignment);
            assistantRepository.update(assistant);
        }
    }

    private void removeFromStaff(String staffId, String assignmentId) {
        Teacher teacher = teacherRepository.findById(staffId);
        if (teacher != null && teacher.getAssignments() != null) {
            teacher.getAssignments().removeIf(a -> a.getId().equals(assignmentId));
            teacherRepository.update(teacher);
        }

        Assistant assistant = assistantRepository.findById(staffId);
        if (assistant != null && assistant.getAssignments() != null) {
            assistant.getAssignments().removeIf(a -> a.getId().equals(assignmentId));
            assistantRepository.update(assistant);
        }
    }
}
