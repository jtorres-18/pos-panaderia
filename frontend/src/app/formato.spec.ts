import { aNumero, pesos } from './formato';

describe('pesos', () => {
  it('pone punto de miles y signo de pesos', () => {
    expect(pesos(0)).toBe('$0');
    expect(pesos(500)).toBe('$500');
    expect(pesos(7500)).toBe('$7.500');
    expect(pesos(1234567)).toBe('$1.234.567');
  });

  it('muestra los negativos con signo', () => {
    expect(pesos(-500)).toBe('-$500');
  });
});

describe('aNumero', () => {
  it('lee números escritos de varias formas', () => {
    expect(aNumero('10000')).toBe(10000);
    expect(aNumero('10.000')).toBe(10000);
    expect(aNumero('$ 10.000')).toBe(10000);
  });

  it('deja en cero lo que no es número', () => {
    expect(aNumero('')).toBe(0);
    expect(aNumero('abc')).toBe(0);
  });
});
