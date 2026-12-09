package controlador;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HuB4Cp01Test {

    @Test
    void calcularAsistenciaYPromedio_cp01() {
        ControladorEstudiante ctrlEstudiante = new ControladorEstudiante();
        ControladorSesion ctrlSesion = new ControladorSesion(ctrlEstudiante);
        ControladorNota ctrlNota = new ControladorNota(ctrlEstudiante);

        LocalDate fechaInasistencia = ctrlSesion.validarFecha("2026-11-10");
        double asistencia = ctrlSesion.calcularPorcentajeAsistencia(7, 8);
        double promedio = ctrlNota.calcularPromedio(List.of(14.0, 16.0, 15.0));

        assertEquals(LocalDate.of(2026, 11, 10), fechaInasistencia);
        assertEquals(87.5, asistencia, 0.001);
        assertEquals(15.00, promedio, 0.001);
    }
}
