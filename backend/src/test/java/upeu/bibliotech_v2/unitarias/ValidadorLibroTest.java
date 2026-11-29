package upeu.bibliotech_v2.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.service.ValidadorReglas;

import static org.junit.jupiter.api.Assertions.*;

/** RN-01 · Casos CP01–CP06 de la Sesión 1 automatizados con JUnit 5 y patrón AAA. */
class ValidadorLibroTest {

    @Test
    @DisplayName("CP01 · Libro con todos los datos válidos se acepta y queda DISPONIBLE")
    void cp01_libroValido() {
        // Arrange
        Libro libro = new Libro("978-0134685991", "Java Efectivo", "Joshua Bloch", 5);
        // Act
        ValidadorReglas.validarLibro(libro);
        // Assert
        assertEquals(Libro.DISPONIBLE, libro.getEstado());
    }

    @Test
    @DisplayName("CP02 · ISBN vacío se rechaza")
    void cp02_isbnVacio() {
        // Arrange
        Libro libro = new Libro("", "Java Efectivo", "Joshua Bloch", 5);
        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> ValidadorReglas.validarLibro(libro));
        // Assert
        assertEquals("El ISBN es obligatorio", ex.getMessage());
    }

    @Test
    @DisplayName("CP02-b · ISBN con solo espacios (borde) se rechaza")
    void cp02b_isbnSoloEspacios() {
        Libro libro = new Libro("   ", "Java Efectivo", "Joshua Bloch", 5);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> ValidadorReglas.validarLibro(libro));

        assertEquals("El ISBN es obligatorio", ex.getMessage());
    }

    @Test
    @DisplayName("CP03 · Título nulo se rechaza")
    void cp03_tituloNulo() {
        Libro libro = new Libro("978-0134685991", null, "Joshua Bloch", 5);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> ValidadorReglas.validarLibro(libro));

        assertEquals("El título es obligatorio", ex.getMessage());
    }

    @Test
    @DisplayName("CP04 · Autor vacío se rechaza")
    void cp04_autorVacio() {
        Libro libro = new Libro("978-0134685991", "Java Efectivo", "", 5);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> ValidadorReglas.validarLibro(libro));

        assertEquals("El autor es obligatorio", ex.getMessage());
    }

    @Test
    @DisplayName("CP05 · Ejemplares negativos (-1, borde inferior inválido) se rechazan")
    void cp05_ejemplaresNegativos() {
        Libro libro = new Libro("978-0134685991", "Java Efectivo", "Joshua Bloch", -1);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> ValidadorReglas.validarLibro(libro));

        assertEquals("Los ejemplares no pueden ser negativos", ex.getMessage());
    }

    @Test
    @DisplayName("CP06 · Ejemplares = 0 (borde válido) se acepta y queda NO DISPONIBLE")
    void cp06_ejemplaresCero() {
        Libro libro = new Libro("978-0134685991", "Java Efectivo", "Joshua Bloch", 0);

        assertDoesNotThrow(() -> ValidadorReglas.validarLibro(libro));

        assertEquals(Libro.NO_DISPONIBLE, libro.getEstado());
    }

    @Test
    @DisplayName("CA-06 · Con 1 ejemplar (borde) el estado es DISPONIBLE")
    void estadoConUnEjemplar() {
        Libro libro = new Libro("978-0134685991", "Java Efectivo", "Joshua Bloch", 1);

        String estado = libro.getEstado();

        assertEquals(Libro.DISPONIBLE, estado);
    }

    @Test
    @DisplayName("Libro nulo se rechaza")
    void libroNulo() {
        assertThrows(ReglaNegocioException.class, () -> ValidadorReglas.validarLibro(null));
    }
}
