import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Libros } from './libros';

describe('Libros (Pantalla 1 · /libros)', () => {
  let fixture: ComponentFixture<Libros>;
  let component: Libros;
  let http: HttpTestingController;
  let el: HTMLElement;
  const URL = 'http://localhost:8080/api/libros';

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Libros],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    fixture = TestBed.createComponent(Libros);
    component = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
    el = fixture.nativeElement;
    fixture.detectChanges();
    http.expectOne(URL).flush([
      { id: 1, isbn: '978-1', titulo: 'Java', autor: 'Gosling', ejemplaresDisponibles: 5, estado: 'DISPONIBLE' },
      { id: 2, isbn: '978-2', titulo: 'BD', autor: 'Silberschatz', ejemplaresDisponibles: 0, estado: 'NO DISPONIBLE' },
    ]);
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  it('muestra la lista de libros del backend', () => {
    const filas = el.querySelectorAll('[data-cy="fila-libro"]');
    expect(filas.length).toBe(2);
    expect(filas[1].textContent).toContain('NO DISPONIBLE');
  });

  it('ISBN obligatorio: muestra el error y no llama al backend', async () => {
    component.form.setValue({ isbn: '', titulo: 'Java', autor: 'Gosling', ejemplaresDisponibles: 1 });
    component.registrar();
    await fixture.whenStable();

    expect(component.form.controls.isbn.hasError('required')).toBe(true);
    expect(el.querySelector('[data-cy="error-isbn"]')).not.toBeNull();
    http.expectNone(URL);
  });

  it('ejemplares negativos: el formulario es inválido y muestra el error', async () => {
    component.form.setValue({ isbn: '978-3', titulo: 'Java', autor: 'Gosling', ejemplaresDisponibles: -1 });
    component.registrar();
    await fixture.whenStable();

    expect(component.form.controls.ejemplaresDisponibles.hasError('min')).toBe(true);
    expect(el.querySelector('[data-cy="error-ejemplares"]')).not.toBeNull();
    http.expectNone(URL);
  });

  it('ejemplares = 0 (borde) es válido y registra con POST, luego recarga la lista', async () => {
    component.form.setValue({ isbn: '978-3', titulo: 'Redes', autor: 'Tanenbaum', ejemplaresDisponibles: 0 });
    component.registrar();

    const post = http.expectOne((r) => r.method === 'POST' && r.url === URL);
    expect(post.request.body.ejemplaresDisponibles).toBe(0);
    post.flush({ id: 3, isbn: '978-3', titulo: 'Redes', autor: 'Tanenbaum', ejemplaresDisponibles: 0 });
    http.expectOne((r) => r.method === 'GET').flush([]);
    await fixture.whenStable();

    expect(el.querySelector('[data-cy="mensaje-libro"]')?.textContent).toContain('Redes');
  });

  it('muestra el mensaje 400 del backend (ISBN duplicado)', async () => {
    component.form.setValue({ isbn: '978-1', titulo: 'Java', autor: 'Gosling', ejemplaresDisponibles: 1 });
    component.registrar();
    http.expectOne(URL).flush({ mensaje: 'Ya existe un libro con el ISBN 978-1' }, { status: 400, statusText: 'Bad Request' });
    await fixture.whenStable();

    expect(el.querySelector('[data-cy="mensaje-libro"]')?.textContent).toContain('Ya existe un libro con el ISBN 978-1');
  });
});
