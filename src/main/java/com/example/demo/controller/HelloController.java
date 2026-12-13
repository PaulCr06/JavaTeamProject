package com.example.demo.controller;

import com.example.demo.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HelloController {

    private final UniversityService universityService;
    private final DepartmentService departmentService;
    private final RoomService roomService;
    private final CourseService courseService;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final AssistantService assistantService;
    private final EnrollmentService enrollmentService;
    private final TeachingAssignmentService teachingAssignmentService;

    public HelloController(UniversityService universityService,
                           DepartmentService departmentService,
                           RoomService roomService,
                           CourseService courseService,
                           StudentService studentService,
                           TeacherService teacherService,
                           AssistantService assistantService,
                           EnrollmentService enrollmentService,
                           TeachingAssignmentService teachingAssignmentService) {
        this.universityService = universityService;
        this.departmentService = departmentService;
        this.roomService = roomService;
        this.courseService = courseService;
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.assistantService = assistantService;
        this.enrollmentService = enrollmentService;
        this.teachingAssignmentService = teachingAssignmentService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("universityCount", universityService.searchUniversities("", "", "name", "asc").items().size());
        model.addAttribute("departmentCount", departmentService.searchDepartments("", "", "name", "asc").items().size());
        model.addAttribute("roomCount", roomService.searchRooms("", null, "number", "asc").items().size());
        model.addAttribute("courseCount", courseService.searchCourses("", "", "title", "asc").items().size());
        model.addAttribute("studentCount", studentService.findAllStudents().size());
        model.addAttribute("teacherCount", teacherService.searchTeachers("", "", "name", "asc").items().size());
        model.addAttribute("assistantCount", assistantService.searchAssistants("", "", "name", "asc").items().size());
        model.addAttribute("enrollmentCount", enrollmentService.searchEnrollments("", "", "enrollmentDate", "asc").items().size());
        model.addAttribute("assignmentCount", teachingAssignmentService.searchAssignments("", "", "courseId", "asc").items().size());
        return "home/home";
    }

    @GetMapping("/hello")
    @ResponseBody
    public String sayHello() {
        return "Application is running successfully!";
    }
}