package controlador;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HuB4Cp02Test{
    @Test
    void promedioConCeroSesionesAsistencia_cp02(){
        ControladorEstudiante ctrlEstudiante = new ControladorEstudiante();
        ControladorSesion ctrlSesion = new ControladorSesion(ctrlEstudiante);
        ControladorNota ctrlNota = new ControladorNota(ctrlEstudiante);

        List<LocalDate> fechasInasistencia = List.of();
        String asistencia = ctrlSesion.formatearPorcentajeAsistencia(0, 0);
        double promedio = ctrlNota.calcularPromedio(List.of(15.0, 17.0));

        assertTrue(fechasInasistencia.isEmpty());
        assertEquals("Sin datos", asistencia);
        assertEquals(16.00, promedio, 0.001);
    }
}