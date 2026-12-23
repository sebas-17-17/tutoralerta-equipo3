package controlador;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import modelo.RegistroRiesgo;

public class ControladorRiesgo {

    private static final double Asistencia_Minima = 70.0;
    private static final double Promedio_Minimo = 14.0;
    private static final double Asistencia_Media = 80.0;
    private static final double Promedio_Medio = 16.0;

    private static final String RIESGO_ALTO = "Alto";
    private static final String RIESGO_MEDIO = "Medio";
    private static final String RIESGO_BAJO = "Bajo";

    public String clasificarRiesgo(Double porcentajeAsistencia, Double promedio) {
        if ((porcentajeAsistencia != null && porcentajeAsistencia < Asistencia_Minima)
                || (promedio != null && promedio < Promedio_Minimo)) {
            return RIESGO_ALTO;
        }
        if ((porcentajeAsistencia != null && porcentajeAsistencia < Asistencia_Media)
                || (promedio != null && promedio < Promedio_Medio)) {
            return RIESGO_MEDIO;
        }
        return RIESGO_BAJO;
    }

    public List<RegistroRiesgo> filtrarYOrdenarRiesgo(List<RegistroRiesgo> entradas) {
        List<RegistroRiesgo> resultado = new ArrayList<>();
        for (RegistroRiesgo registro : entradas) {
            String riesgo = clasificarRiesgo(
                    registro.porcentajeAsistencia(),
                    registro.promedio());
            if (!riesgo.equals(RIESGO_BAJO)) {
                resultado.add(registro);
            }
        }
        resultado.sort(
                Comparator.comparingInt((RegistroRiesgo registro) ->
                        clasificarRiesgo(
                                registro.porcentajeAsistencia(),
                                registro.promedio()
                        ).equals(RIESGO_ALTO) ? 0 : 1
                ).thenComparing(RegistroRiesgo::apellido)
        );
        return resultado;
    }
    
}