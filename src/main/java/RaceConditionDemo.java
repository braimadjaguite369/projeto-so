import java.util.ArrayList;
import java.util.List;

// Demonstra uma race condition num contador partilhado e a sua correção.
public class RaceConditionDemo {

    // Sem sincronização: count++ (ler, somar, escrever) intercala-se e perde incrementos
    private static class UnsafeCounter {
        private int count = 0;

        public void increment() {
            count++;
        }

        public int getCount() {
            return count;
        }
    }

    // Com synchronized: uma thread de cada vez, nenhum incremento se perde
    private static class SafeCounter {
        private int count = 0;

        public synchronized void increment() {
            count++;
        }

        public synchronized int getCount() {
            return count;
        }
    }

    public static void main(String[] args) {

        int numThreads = 4;
        int incrementsPerThread = 100_000;
        int expectedTotal = numThreads * incrementsPerThread;

        int unsafeResult = runUnsafeTest(numThreads, incrementsPerThread);
        int safeResult = runSafeTest(numThreads, incrementsPerThread);

        System.out.println("================ DEMOSTRAÇÃO DE RACE CONDITION ================");
        System.out.println("Threads: " + numThreads + " | Incrementos por thread: " + incrementsPerThread);
        System.out.println("Valor esperado:                   " + expectedTotal);
        System.out.println("Resultado SEM sincronização:      " + unsafeResult
                + " (Perdas: " + (expectedTotal - unsafeResult) + ")");
        System.out.println("Resultado COM sincronização:      " + safeResult
                + " (Perdas: " + (expectedTotal - safeResult) + ")");
        System.out.println("==============================================================");
    }

    // Várias threads a incrementar o contador sem proteção
    private static int runUnsafeTest(int numThreads, int incrementsPerThread) {
        UnsafeCounter counter = new UnsafeCounter();
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < numThreads; i++) {
            Thread t = new Thread(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    counter.increment();
                }
            }, "UnSafeWorker-" + (i + 1));
            threads.add(t);
            t.start();
        }
        joinAll(threads);
        return counter.getCount();
    }

    // Mesmo teste, com o contador sincronizado
    private static int runSafeTest(int numThreads, int incrementsPerThread) {
        SafeCounter counter = new SafeCounter();
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < numThreads; i++) {
            Thread t = new Thread(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    counter.increment();
                }
            }, "SafeWorker-" + (i + 1));
            threads.add(t);
            t.start();
        }
        joinAll(threads);
        return counter.getCount();
    }

    // Espera que todas as threads terminem antes de ler o resultado
    private static void joinAll(List<Thread> threads) {
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Thread principal interrompida ao aguardar" + t.getName());
            }
        }
    }
}
