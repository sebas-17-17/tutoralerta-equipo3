package controlador;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HuB4Cp05Test {

    @Test
    void detalleNotasYFaltasOrdenadas_cp05() {
        ControladorEstudiante ctrlEstudiante = new ControladorEstudiante();
        ControladorSesion ctrlSesion = new ControladorSesion(ctrlEstudiante);
        ControladorNota ctrlNota = new ControladorNota(ctrlEstudiante);

        List<Double> notasEntrada = List.of(12.0, 18.0, 15.0);
        List<LocalDate> fechasEntrada = List.of(
                LocalDate.parse("2026-10-05"),
                LocalDate.parse("2026-11-20"),
                LocalDate.parse("2026-11-01")
        );

        String asistencia = ctrlSesion.formatearPorcentajeAsistencia(3, 6);
        List<Double> notasDetalle = ctrlNota.obtenerDetalleNotas(notasEntrada);
        List<LocalDate> faltasOrdenadas = ctrlSesion.ordenarFechasInasistenciaDesc(fechasEntrada);

        assertEquals("50,0 %", asistencia);
        assertEquals(List.of(12.0, 18.0, 15.0), notasDetalle);
        assertEquals(
                List.of(
                        LocalDate.parse("2026-11-20"),
                        LocalDate.parse("2026-11-01"),
                        LocalDate.parse("2026-10-05")
                ),
                faltasOrdenadas
        );
    }
}