package com.oussama.car;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsAllCars() throws Exception {
        mockMvc.perform(get("/cars"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].brand").value("Dacia"));
    }

    @Test
    void returnsOneCar() throws Exception {
        mockMvc.perform(get("/cars/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("Clio"));
    }

    @Test
    void unknownCarReturns404() throws Exception {
        mockMvc.perform(get("/cars/99"))
                .andExpect(status().isNotFound());
    }
}
