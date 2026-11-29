package upeu.bibliotech_v2.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.service.ValidadorReglas;

import static org.junit.jupiter.api.Assertions.*;

/** RN-02 · Validaciones de formato del estudiante con patrón AAA. */
class ValidadorEstudianteTest {

    @Test
    @DisplayName("Estudiante con DNI y nombre se acepta")
    void estudianteValido() {
        // Arrange
        Estudiante estudiante = new Estudiante("70123456", "Ana Torres", null);
        // Act + Assert
        assertDoesNotThrow(() -> ValidadorReglas.validarEstudiante(estudiante));
    }

    @Test
    @DisplayName("DNI nulo se rechaza")
    void dniNulo() {
        // Arrange
        Estudiante estudiante = new Estudiante(null, "Ana Torres", null);
        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> ValidadorReglas.validarEstudiante(estudiante));
        // Assert
        assertEquals("El DNI es obligatorio", ex.getMessage());
    }

    @Test
    @DisplayName("Nombre en blanco (borde) se rechaza")
    void nombreEnBlanco() {
        Estudiante estudiante = new Estudiante("70123456", "  ", null);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> ValidadorReglas.validarEstudiante(estudiante));

        assertEquals("El nombre es obligatorio", ex.getMessage());
    }

    @Test
    @DisplayName("Estudiante nulo se rechaza")
    void estudianteNulo() {
        assertThrows(ReglaNegocioException.class, () -> ValidadorReglas.validarEstudiante(null));
    }
}
