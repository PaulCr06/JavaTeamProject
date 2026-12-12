package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("memory")
class DemoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
    }

    @Test
    void allEntityListPagesRenderWithSortingAndFilters() throws Exception {
        String[][] pages = {
                {"/assistant", "role", "roleFilter", "assistants"},
                {"/courses", "credits", "departmentFilter", "courses"},
                {"/department", "id", "idFilter", "departments"},
                {"/enrollment", "grade", "studentFilter", "enrollments"},
                {"/room", "capacity", "numberFilter", "rooms"},
                {"/student", "birthDate", "emailFilter", "students"},
                {"/teacher", "title", "emailFilter", "teachers"},
                {"/teachingassignment", "staffId", "staffFilter", "assignments"},
                {"/university", "city", "cityFilter", "universities"}
        };

        for (String[] page : pages) {
            var unfiltered = mockMvc.perform(get(page[0]))
                    .andExpect(status().isOk())
                    .andReturn();
            assertFalse(((List<?>) unfiltered.getModelAndView().getModel().get(page[3])).isEmpty());

            var filtered = mockMvc.perform(get(page[0])
                            .param("sort", page[1])
                            .param("direction", "desc")
                            .param(page[2], "__no_match__"))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("sort", page[1]))
                    .andExpect(model().attribute("direction", "desc"))
                    .andExpect(model().attribute(page[2], "__no_match__"))
                    .andReturn();
            assertTrue(((List<?>) filtered.getModelAndView().getModel().get(page[3])).isEmpty());
        }
    }

}
