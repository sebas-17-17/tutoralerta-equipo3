
package controlador;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ControladorRiesgoTest {
    
    @Test
    public void RiesgoAltoPorAsistenciaMenor() {
        ControladorRiesgo controlador = new ControladorRiesgo();

        double porcentajeAsistencia = 65.0;
        double promedio = 18.0;

        String resultado = controlador.clasificarRiesgo(
                porcentajeAsistencia, promedio);

        assertEquals("Alto", resultado);
    }
    
    
    @Test
    public void RiesgoAltoPorPromedioMenor() {
        ControladorRiesgo controlador = new ControladorRiesgo();

        double porcentajeAsistencia = 85.0;
        double promedio = 13.0;

        String resultado = controlador.clasificarRiesgo(
                porcentajeAsistencia, promedio);

        assertEquals("Alto", resultado);
    }
    
    @Test
    public void RiesgoMedioPorAsistenciaMenor(){
        ControladorRiesgo controlador = new ControladorRiesgo();
        double porcentajeAsistencia = 75.0;
        double promedio = 18.0;
        
        String resultado = controlador.clasificarRiesgo(porcentajeAsistencia, promedio);
        assertEquals("Medio", resultado);
    }
    
    @Test
    public void RiesgoMedioPorPromedioMenor() {
        ControladorRiesgo controlador = new ControladorRiesgo();
        double porcentajeAsistencia = 90.0;
        double promedio = 15.0;

        String resultado = controlador.clasificarRiesgo(porcentajeAsistencia, promedio);
        assertEquals("Medio", resultado);
    }
    
    @Test
    public void RiesgoMedioPorAsistenciaIgual70() {
       ControladorRiesgo controlador = new ControladorRiesgo();
        double porcentajeAsistencia = 70.0;
        double promedio = 17.0;
        String resultado = controlador.clasificarRiesgo(porcentajeAsistencia, promedio);
        assertEquals("Medio", resultado);
    }
    
    @Test
    public void RiesgoMedioPorLimiteExactoPromedio() {
        ControladorRiesgo controlador = new ControladorRiesgo();
        double porcentajeAsistencia = 85.0;
        double promedio = 14.0;

        String resultado = controlador.clasificarRiesgo(porcentajeAsistencia, promedio);
        assertEquals("Medio", resultado);
    }
    
    @Test
    public void RiesgoBajoPorValoresLimite() {
        ControladorRiesgo controlador = new ControladorRiesgo();
        double porcentajeAsistencia = 80.0;
        double promedio = 16.0;
        String resultado = controlador.clasificarRiesgo(porcentajeAsistencia, promedio);
        assertEquals("Bajo", resultado);
    }
    
    @Test
    public void ClasificacionSinNotasSoloPorAsistencia() {
        ControladorRiesgo controlador = new ControladorRiesgo();
        double porcentajeAsistencia = 65.0; 
        Double promedio = null;             

        String resultado = controlador.clasificarRiesgo(porcentajeAsistencia, promedio);

        assertEquals("Alto", resultado);
    }
    
    @Test
    public void RiesgoMedioPorPromedioSinAsistencia() {
        ControladorRiesgo controlador = new ControladorRiesgo();
        Double porcentajeAsistencia = null;
        double promedio = 15.5;
        String resultado = controlador.clasificarRiesgo(porcentajeAsistencia, promedio);
        assertEquals("Medio", resultado);
    }

}
