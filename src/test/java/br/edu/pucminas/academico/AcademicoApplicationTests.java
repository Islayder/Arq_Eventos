package br.edu.pucminas.academico;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class AcademicoApplicationTests {

    @Test
    void aplicacaoPrincipalExiste() {
        assertNotNull(AcademicoApplication.class);
    }

    @Test
    void statusAuditoriaEventoValores() {
        assertEquals("PROCESSADO", br.edu.pucminas.academico.model.StatusAuditoriaEvento.PROCESSADO.name());
    }
}
