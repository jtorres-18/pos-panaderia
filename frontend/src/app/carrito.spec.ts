import { agregar, cambiarCantidad, porCategoria, totalDe } from './carrito';
import { Producto } from './modelos';

const pan = { nombre: 'Pan de prueba', precio: 1000 };
const cafe = { nombre: 'Café de prueba', precio: 2500 };

describe('carrito', () => {
  it('agregar un producto nuevo lo deja con cantidad 1', () => {
    expect(agregar([], pan)).toEqual([{ descripcion: 'Pan de prueba', precioUnitario: 1000, cantidad: 1 }]);
  });

  it('agregar el mismo producto suma la cantidad en vez de repetir la línea', () => {
    const lineas = agregar(agregar([], pan), pan);
    expect(lineas).toHaveLength(1);
    expect(lineas[0].cantidad).toBe(2);
  });

  it('el total es la suma de cantidad por precio', () => {
    const lineas = agregar(agregar(agregar([], pan), pan), cafe);
    expect(totalDe(lineas)).toBe(4500);
  });

  it('restar hasta cero saca la línea del carrito', () => {
    let lineas = agregar(agregar([], pan), cafe);
    lineas = cambiarCantidad(lineas, 'Pan de prueba', -1);
    expect(lineas.map((l) => l.descripcion)).toEqual(['Café de prueba']);
  });

  it('no modifica el arreglo original', () => {
    const original = agregar([], pan);
    cambiarCantidad(original, 'Pan de prueba', 1);
    expect(original[0].cantidad).toBe(1);
  });

  it('agrupa los productos por categoría', () => {
    const productos: Producto[] = [
      { id: '1', nombre: 'A', precio: 1, categoria: 'Panes' },
      { id: '2', nombre: 'B', precio: 2, categoria: 'Bebidas' },
      { id: '3', nombre: 'C', precio: 3, categoria: 'Panes' },
    ];
    const grupos = porCategoria(productos);
    expect(grupos.map((g) => g.categoria)).toEqual(['Panes', 'Bebidas']);
    expect(grupos[0].productos.map((p) => p.nombre)).toEqual(['A', 'C']);
  });
});
