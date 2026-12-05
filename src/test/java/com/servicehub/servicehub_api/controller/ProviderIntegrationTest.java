package com.servicehub.servicehub_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.servicehub.servicehub_api.model.Provider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest // Sobe a API inteira (Controller + Service + Repository + Banco H2)
@AutoConfigureMockMvc(addFilters = false) // Foca no fluxo de dados sem barrar no JWT
@Transactional // Limpa o banco H2 automaticamente após o teste terminar
class ProviderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper = new ObjectMapper();


    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Fluxo completo: deve salvar um Provider no H2 e encontrá-lo na listagem")
    void deveCriarEListarProviderNoBanco() throws Exception {
        // 1. Arrange: monta um Provider válido
        Provider novo = new Provider();
        novo.setName("Carlos Integracao");
        novo.setEmail("carlos@teste.com");
        novo.setPhone("62999999999");

        String json = objectMapper.writeValueAsString(novo);

        // 2. Act & Assert (POST): cria de verdade no banco H2
        mockMvc.perform(post("/providers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.name").value("Carlos Integracao"));

        // 3. Act & Assert (GET): busca no banco H2 para provar que persistiu
        mockMvc.perform(get("/providers")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Carlos Integracao"));


    }
}