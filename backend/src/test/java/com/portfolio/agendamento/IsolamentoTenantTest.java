package com.portfolio.agendamento;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Nos dados de demonstracao, o profissional 4 pertence a empresa 2. */
@SpringBootTest
@AutoConfigureMockMvc
class IsolamentoTenantTest {

    private static final String PROFISSIONAL_DA_EMPRESA_2 = "/api/profissionais/4";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void empresaLeOProprioProfissional() throws Exception {
        mockMvc.perform(get(PROFISSIONAL_DA_EMPRESA_2).header("X-Tenant-ID", "2"))
                .andExpect(status().isOk());
    }

    @Test
    void empresaNaoLeProfissionalDeOutra() throws Exception {
        mockMvc.perform(get(PROFISSIONAL_DA_EMPRESA_2).header("X-Tenant-ID", "1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void empresaNaoAlteraProfissionalDeOutra() throws Exception {
        mockMvc.perform(put(PROFISSIONAL_DA_EMPRESA_2)
                        .header("X-Tenant-ID", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Teste\",\"especialidade\":\"Teste\"}"))
                .andExpect(status().isNotFound());
    }
}
