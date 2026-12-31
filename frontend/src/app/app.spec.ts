import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { App } from './app';

describe('App', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('con la caja cerrada pide abrirla', async () => {
    const fixture = TestBed.createComponent(App);
    http.expectOne('/api/caja/actual').flush(null, { status: 204, statusText: 'No Content' });
    await fixture.whenStable();

    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texto).toContain('Abrir caja');
    expect(texto).not.toContain('Cobrar e imprimir');
  });

  it('con la caja abierta muestra los productos y la cuenta', async () => {
    const fixture = TestBed.createComponent(App);
    http.expectOne('/api/caja/actual').flush({
      id: '1',
      cajero: 'Cajero Prueba',
      baseInicial: 50000,
      abiertoEn: '2026-12-08T12:00:00Z',
      estado: 'ABIERTO',
    });
    http.expectOne('/api/productos').flush([{ id: 'p1', nombre: 'Pan de prueba', precio: 1000, categoria: 'Panes' }]);
    await fixture.whenStable();

    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texto).toContain('Cajero Prueba');
    expect(texto).toContain('Pan de prueba');
    expect(texto).toContain('$1.000');
    expect(texto).toContain('Cobrar e imprimir');
  });

  it('si el servidor no responde avisa en vez de quedarse cargando', async () => {
    const fixture = TestBed.createComponent(App);
    http.expectOne('/api/caja/actual').error(new ProgressEvent('error'), { status: 0 });
    await fixture.whenStable();

    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texto).toContain('No se pudo hablar con el servidor');
  });
});
