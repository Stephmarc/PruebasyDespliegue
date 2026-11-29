import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { LibroService } from './libro.service';
import { Libro } from '../modelos';

describe('LibroService (HttpTestingController)', () => {
  let service: LibroService;
  let http: HttpTestingController;
  const URL = 'http://localhost:8080/api/libros';

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(LibroService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('GET /api/libros devuelve la lista con su estado', () => {
    const libros: Libro[] = [{ id: 1, isbn: '978-1', titulo: 'Java', autor: 'Gosling', ejemplaresDisponibles: 2, estado: 'DISPONIBLE' }];
    let recibido: Libro[] = [];

    service.listar().subscribe((l) => (recibido = l));
    const req = http.expectOne(URL);
    req.flush(libros);

    expect(req.request.method).toBe('GET');
    expect(recibido).toEqual(libros);
  });

  it('POST /api/libros envía el libro en el cuerpo y recibe 201', () => {
    const nuevo: Libro = { isbn: '978-2', titulo: 'Angular', autor: 'Equipo', ejemplaresDisponibles: 3 };
    let creado: Libro | undefined;

    service.registrar(nuevo).subscribe((l) => (creado = l));
    const req = http.expectOne(URL);
    req.flush({ ...nuevo, id: 7 }, { status: 201, statusText: 'Created' });

    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(nuevo);
    expect(creado?.id).toBe(7);
  });

  it('POST con ISBN duplicado propaga el 400 y su mensaje', () => {
    let mensaje = '';

    service.registrar({ isbn: '978-1', titulo: 'X', autor: 'Y', ejemplaresDisponibles: 1 })
      .subscribe({ error: (e) => (mensaje = e.error.mensaje) });
    http.expectOne(URL).flush({ mensaje: 'Ya existe un libro con el ISBN 978-1' }, { status: 400, statusText: 'Bad Request' });

    expect(mensaje).toBe('Ya existe un libro con el ISBN 978-1');
  });
});
