
package modelo;


public record Nota(
    int id_Nota,
    String cedulaEstudiante, 
    int id_Evaluacion, 
    double calificacion
) {}
