package controlador;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HuB4Cp06Test{
    @Test
    void redondeoDivisionesPeriodicas_cp06(){
        ControladorEstudiante ctrlEstudiante = new ControladorEstudiante();
        ControladorSesion ctrlSesion = new ControladorSesion(ctrlEstudiante);
        ControladorNota ctrlNota = new ControladorNota(ctrlEstudiante);

        List<Double> notasEntrada = List.of(14.0, 15.0, 15.0);
        List<LocalDate> fechasEntrada = List.of(LocalDate.parse("2026-11-15"));

        String asistencia = ctrlSesion.formatearPorcentajeAsistencia(2, 3);
        String promedioTexto = ctrlNota.formatearPromedio(notasEntrada);
        List<LocalDate> faltasOrdenadas = ctrlSesion.ordenarFechasInasistenciaDesc(fechasEntrada);

        assertEquals("66,7 %", asistencia);
        assertEquals("14,67", promedioTexto);
        assertEquals(List.of(LocalDate.parse("2026-11-15")), faltasOrdenadas);
    }
}