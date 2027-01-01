package com.portfolio.agendamento;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** O servico 1 (Corte Feminino) dura 60 minutos. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ConflitoDeHorarioTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void recusaHorarioSobreposto() throws Exception {
        agendar("10:00").andExpect(status().isCreated());
        agendar("10:30").andExpect(status().isBadRequest());
    }

    @Test
    void aceitaHorarioLogoDepoisDoAnterior() throws Exception {
        agendar("10:00").andExpect(status().isCreated());
        agendar("11:00").andExpect(status().isCreated());
    }

    private ResultActions agendar(String hora) throws Exception {
        String corpo = """
                {
                  "clienteNome": "Cliente Teste",
                  "clienteTelefone": "(11) 99999-0000",
                  "dataHora": "%sT%s:00",
                  "profissionalId": 1,
                  "servicoId": 1
                }
                """.formatted(LocalDate.now().plusDays(30), hora);

        return mockMvc.perform(post("/api/agendamentos")
                .header("X-Tenant-ID", "1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo));
    }
}
