package controlador;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HuB4Cp03Test {

    @Test
    void asistenciaCompletaSinCalificaciones_cp03() {
        ControladorEstudiante ctrlEstudiante = new ControladorEstudiante();
        ControladorSesion ctrlSesion = new ControladorSesion(ctrlEstudiante);
        ControladorNota ctrlNota = new ControladorNota(ctrlEstudiante);

        List<LocalDate> fechasInasistencia = List.of();
        String asistencia = ctrlSesion.formatearPorcentajeAsistencia(5, 5);
        String promedioTexto = ctrlNota.formatearPromedio(List.of());

        assertTrue(fechasInasistencia.isEmpty());
        assertEquals("100,0 %", asistencia);
        assertEquals("Sin notas", promedioTexto);
    }
}