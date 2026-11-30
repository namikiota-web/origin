package com.example.demo.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.repository.TodoRepository;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class TodoControllerMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TodoRepository todoRepository;

    @BeforeEach
    void setUp() {
        todoRepository.deleteAll();
    }

    // --- 正常系 ---

    @Test
    void createTodo_returns201AndCreatedItem() throws Exception {
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"JPAを復習する\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(notNullValue())))
                .andExpect(jsonPath("$.title", is("JPAを復習する")))
                .andExpect(jsonPath("$.done", is(false)));
    }

    @Test
    void getTodosAndGetById_returns200() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"1件目のタスク\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        Number idNum = JsonPath.read(created.getResponse().getContentAsString(), "$.id");
        long id = idNum.longValue();

        mockMvc.perform(get("/api/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("1件目のタスク")));

        mockMvc.perform(get("/api/todos/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) id)))
                .andExpect(jsonPath("$.title", is("1件目のタスク")))
                .andExpect(jsonPath("$.done", is(false)));
    }

    @Test
    void updateAndDeleteTodo_returns200And204() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"更新前タスク\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        Number idNum = JsonPath.read(created.getResponse().getContentAsString(), "$.id");
        long id = idNum.longValue();

        mockMvc.perform(put("/api/todos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"更新後タスク\",\"done\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("更新後タスク")))
                .andExpect(jsonPath("$.done", is(true)));

        mockMvc.perform(delete("/api/todos/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/todos/{id}", id))
                .andExpect(status().isNotFound());
    }

    // --- 異常系 ---

    @Test
    void getTodoByNonExistentId_returns404Json() throws Exception {
        mockMvc.perform(get("/api/todos/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.id", is(999)));
    }

    @Test
    void updateNonExistentId_returns404() throws Exception {
        mockMvc.perform(put("/api/todos/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"存在しない更新\",\"done\":true}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void postInvalidJson_returns400() throws Exception {
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"閉じ括弧なし"))
                .andExpect(status().isBadRequest());
    }
}