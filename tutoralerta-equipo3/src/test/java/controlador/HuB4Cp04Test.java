package controlador;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HuB4Cp04Test {

    @Test
    void estudianteSinAsistenciaNiNotas_cp04() {
        ControladorEstudiante ctrlEstudiante = new ControladorEstudiante();
        ControladorSesion ctrlSesion = new ControladorSesion(ctrlEstudiante);
        ControladorNota ctrlNota = new ControladorNota(ctrlEstudiante);

        List<LocalDate> fechasInasistencia = List.of();
        String asistencia = ctrlSesion.formatearPorcentajeAsistencia(0, 0);
        String promedioTexto = ctrlNota.formatearPromedio(List.of());

        assertTrue(fechasInasistencia.isEmpty());
        assertEquals("Sin datos", asistencia);
        assertEquals("Sin notas", promedioTexto);
    }
}