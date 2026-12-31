/** 7500 -> "$7.500" (pesos colombianos, sin centavos). */
export function pesos(valor: number): string {
  const signo = valor < 0 ? '-' : '';
  const digitos = Math.abs(Math.trunc(valor)).toString().replace(/\B(?=(\d{3})+(?!\d))/g, '.');
  return `${signo}$${digitos}`;
}

/** "10.000" o "$ 10000" -> 10000. Lo que no sea un número queda en 0. */
export function aNumero(texto: string): number {
  const digitos = texto.replace(/\D/g, '');
  return digitos === '' ? 0 : Number(digitos);
}

export function hora(iso: string): string {
  return new Date(iso).toLocaleTimeString('es-CO', { hour: '2-digit', minute: '2-digit', timeZone: 'America/Bogota' });
}
