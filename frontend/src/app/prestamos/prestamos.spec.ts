import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Prestamos } from './prestamos';
import { PrestamoService } from './prestamo.service';

const API = 'http://localhost:8080/api';

describe('PrestamoService (HttpTestingController)', () => {
  let service: PrestamoService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(PrestamoService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('POST /api/prestamos envía estudianteId y libroId', () => {
    service.registrar(1, 2).subscribe();
    const req = http.expectOne(`${API}/prestamos`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ estudianteId: 1, libroId: 2 });
    req.flush({});
  });

  it('PUT /api/prestamos/{id}/devolucion', () => {
    service.devolver(5).subscribe();
    const req = http.expectOne(`${API}/prestamos/5/devolucion`);
    expect(req.request.method).toBe('PUT');
    req.flush({});
  });
});

describe('Prestamos (Pantalla 2 · /prestamos)', () => {
  let fixture: ComponentFixture<Prestamos>;
  let component: Prestamos;
  let http: HttpTestingController;
  let el: HTMLElement;

  const prestamo = {
    id: 4, fechaPrestamo: '2026-11-28', estado: 'ACTIVO',
    estudiante: { id: 1, dni: '70000001', nombre: 'Juan Perez' },
    libro: { id: 1, isbn: '978-1', titulo: 'Java', autor: 'Gosling', ejemplaresDisponibles: 4 },
  };

  function responderCarga(prestamos: unknown[] = []) {
    http.expectOne(`${API}/libros`).flush([]);
    http.expectOne(`${API}/estudiantes`).flush([]);
    http.expectOne((r) => r.method === 'GET' && r.url === `${API}/prestamos`).flush(prestamos);
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Prestamos],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    fixture = TestBed.createComponent(Prestamos);
    component = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
    el = fixture.nativeElement;
    fixture.detectChanges();
    responderCarga([prestamo]);
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  it('registra un préstamo y muestra el mensaje de éxito (RN-03)', async () => {
    component.formPrestamo.setValue({ estudianteId: 1, libroId: 1 });
    component.registrarPrestamo();
    http.expectOne((r) => r.method === 'POST').flush(prestamo);
    responderCarga([prestamo]);
    await fixture.whenStable();

    expect(el.querySelector('[data-cy="mensaje-prestamo"]')?.textContent).toContain('Préstamo 4 registrado');
  });

  it('muestra el rechazo de RN-03 que envía el backend', async () => {
    component.formPrestamo.setValue({ estudianteId: 1, libroId: 3 });
    component.registrarPrestamo();
    http.expectOne((r) => r.method === 'POST')
      .flush({ mensaje: 'El libro no tiene ejemplares disponibles' }, { status: 400, statusText: 'Bad Request' });
    await fixture.whenStable();

    const msg = el.querySelector('[data-cy="mensaje-prestamo"]');
    expect(msg?.textContent).toContain('El libro no tiene ejemplares disponibles');
    expect(msg?.classList.contains('error')).toBe(true);
  });

  it('devuelve un préstamo con el botón Devolver (RN-04)', async () => {
    (el.querySelector('[data-cy="btn-devolver"]') as HTMLButtonElement).click();
    http.expectOne(`${API}/prestamos/4/devolucion`).flush({ ...prestamo, estado: 'DEVUELTO' });
    responderCarga([{ ...prestamo, estado: 'DEVUELTO' }]);
    await fixture.whenStable();

    expect(el.querySelector('[data-cy="mensaje-prestamo"]')?.textContent).toContain('Préstamo 4 devuelto');
    expect(el.querySelector('[data-cy="btn-devolver"]')).toBeNull();
  });

  it('registra un estudiante con estado ACTIVO (RN-02)', async () => {
    component.formEstudiante.setValue({ dni: '70123456', nombre: 'Ana' });
    component.registrarEstudiante();
    http.expectOne(`${API}/estudiantes`).flush({ id: 9, dni: '70123456', nombre: 'Ana', estado: 'ACTIVO' });
    responderCarga();
    await fixture.whenStable();

    expect(el.querySelector('[data-cy="mensaje-prestamo"]')?.textContent).toContain('ID 9 (ACTIVO)');
  });
});
