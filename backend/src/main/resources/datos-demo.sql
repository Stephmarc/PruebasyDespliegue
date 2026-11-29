-- Datos iniciales del perfil h2 (mismos que database/init.sql)
INSERT INTO estudiantes (dni, nombre, estado) VALUES
    ('70000001', 'Juan Perez', 'ACTIVO'),
    ('70000002', 'Maria Quispe', 'ACTIVO'),
    ('70000003', 'Carlos Mamani', 'INACTIVO');

INSERT INTO libros (isbn, titulo, autor, ejemplares_disponibles) VALUES
    ('978-0134685991', 'Programacion en Java', 'James Gosling', 5),
    ('978-1491999837', 'Desarrollo Web con Angular', 'Equipo Angular', 3),
    ('978-0073523323', 'Bases de Datos', 'Silberschatz', 0);
