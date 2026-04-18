import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public class ReduccionRaizCuadrada {
    public static void main(String[] args) {
        System.out.println("REDUCCION A RAIZ CUADRADA");
        int[] bits = {8, 9, 10};
        Random rnd = new Random(3);
        int hilos = 4;

        for (int b : bits) {
            long p = primoAleatorioBits(b, rnd);
            long q = primoAleatorioBits(b, rnd);
            long n = p * q;

            long inicio = System.nanoTime();
            Resultado res = reducirFactorizacion(n, hilos, 20, rnd);
            long fin = System.nanoTime();

            System.out.println("N: " + n);
            System.out.println("Digitos de N: " + Long.toString(n).length());
            if (res.encontrado) {
                System.out.println("Factores: p=" + res.p + " q=" + res.q);
                System.out.println("Diferencia: " + Math.abs(res.p - res.q));
                System.out.println("Iteraciones: " + res.iteraciones);
                System.out.println("Tiempo s: " + ((fin - inicio) / 1_000_000_000.0));
            } else {
                System.out.println("No se encontro");
            }
            System.out.println("");
        }
    }

    private static Resultado reducirFactorizacion(long n, int hilos, int maxIntentos, Random rnd) {
        for (int k = 0; k < maxIntentos; k++) {
            long y = 2 + Math.floorMod(rnd.nextLong(), n - 3);
            long a = (y * y) % n;

            long x = raizCuadradaModN(n, a, hilos);
            if (x == 0) {
                continue;
            }
            if (x == y || x == (n - y)) {
                continue;
            }
            long p = mcd(n, Math.abs(x - y));
            if (p > 1 && p < n) {
                return new Resultado(true, p, n / p, k + 1);
            }
        }
        return new Resultado(false, 0, 0, maxIntentos);
    }

    private static long raizCuadradaModN(long n, long a, int hilos) {
        AtomicBoolean encontrado = new AtomicBoolean(false);
        AtomicLong resultado = new AtomicLong(0);
        ExecutorService pool = Executors.newFixedThreadPool(hilos);

        for (int t = 0; t < hilos; t++) {
            final long inicio = 1 + t;
            pool.submit(() -> {
                for (long x = inicio; x < n && !encontrado.get(); x += hilos) {
                    long v = (x * x) % n;
                    if (v == a) {
                        if (encontrado.compareAndSet(false, true)) {
                            resultado.set(x);
                        }
                        break;
                    }
                }
            });
        }

        pool.shutdown();
        try {
            pool.awaitTermination(2, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return resultado.get();
    }

    private static long mcd(long a, long b) {
        while (b != 0) {
            long t = a % b;
            a = b;
            b = t;
        }
        return a;
    }

    private static long primoAleatorioBits(int bits, Random rnd) {
        long min = 1L << (bits - 1);
        long max = (1L << bits) - 1;
        long x = min + Math.floorMod(rnd.nextLong(), (max - min));
        if (x % 2 == 0) x++;
        while (!esPrimo(x)) {
            x += 2;
            if (x > max) x = min + 1;
        }
        return x;
    }

    private static boolean esPrimo(long n) {
        if (n < 2) return false;
        if (n % 2 == 0) return n == 2;
        for (long i = 3; i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }

    private static class Resultado {
        final boolean encontrado;
        final long p;
        final long q;
        final int iteraciones;

        Resultado(boolean encontrado, long p, long q, int iteraciones) {
            this.encontrado = encontrado;
            this.p = p;
            this.q = q;
            this.iteraciones = iteraciones;
        }
    }
}
