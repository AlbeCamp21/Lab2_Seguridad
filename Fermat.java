import java.math.BigInteger;
import java.util.Random;

public class Fermat {
    private static final BigInteger CERO = BigInteger.ZERO;
    private static final BigInteger UNO = BigInteger.ONE;
    private static final BigInteger DOS = BigInteger.TWO;

    public static void main(String[] args) {
        System.out.println("FERMAT");
        int[] bits = {20, 24, 28, 32, 36};
        int[] distancia = {50, 100, 300, 800, 2000};
        Random rnd = new Random(7);

        for (int i = 0; i < bits.length; i++) {
            BigInteger[] pq = generarSemiprimoCercano(bits[i], distancia[i], rnd);
            BigInteger p = pq[0];
            BigInteger q = pq[1];
            BigInteger n = p.multiply(q);

            long inicio = System.nanoTime();
            Resultado res = factorizarFermat(n, BigInteger.valueOf(5_000_000));
            long fin = System.nanoTime();

            System.out.println("N: " + n);
            System.out.println("Digitos de N: " + n.toString().length());
            if (res.encontrado) {
                System.out.println("Factores: p=" + res.p + " q=" + res.q);
                System.out.println("Diferencia: " + res.p.subtract(res.q).abs());
                System.out.println("Iteraciones: " + res.iteraciones);
                System.out.println("Tiempo s: " + ((fin - inicio) / 1_000_000_000.0));
            } else {
                System.out.println("No se encontro");
            }
            System.out.println("");
        }
    }

    private static Resultado factorizarFermat(BigInteger n, BigInteger maxIter) {
        if (!n.testBit(0)) {
            return new Resultado(false, CERO, CERO, CERO);
        }

        BigInteger[] raiz = n.sqrtAndRemainder();
        BigInteger a = raiz[1].equals(CERO) ? raiz[0] : raiz[0].add(UNO);
        BigInteger a0 = a;

        while (a.subtract(a0).compareTo(maxIter) <= 0) {
            BigInteger b2 = a.pow(2).subtract(n);
            BigInteger[] rb = b2.sqrtAndRemainder();
            if (rb[1].equals(CERO)) {
                BigInteger b = rb[0];
                return new Resultado(true, a.subtract(b), a.add(b), a.subtract(a0));
            }
            a = a.add(UNO);
        }

        return new Resultado(false, CERO, CERO, a.subtract(a0));
    }

    private static BigInteger[] generarSemiprimoCercano(int bits, int distancia, Random rnd) {
        BigInteger p = BigInteger.probablePrime(bits, rnd);
        BigInteger q = p.add(BigInteger.valueOf(distancia)).nextProbablePrime();
        return new BigInteger[] {p, q};
    }

    private static class Resultado {
        final boolean encontrado;
        final BigInteger p;
        final BigInteger q;
        final BigInteger iteraciones;

        Resultado(boolean encontrado, BigInteger p, BigInteger q, BigInteger iteraciones) {
            this.encontrado = encontrado;
            this.p = p;
            this.q = q;
            this.iteraciones = iteraciones;
        }
    }
}
