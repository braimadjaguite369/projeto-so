import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        if (args.length == 0) {
            int totalTasks = 100;
            int queueCapacity = 5;
            boolean verbose = false;

            int[][] scenarios = {
                    {1, 1}, // Cenário 1: 1 produtor e 1 consumidor
                    {2, 1}, // Cenário 2: 2 produtores e 1 consumidor
                    {1, 2}, // Cenário 3: 1 produtor e 2 consumidores
                    {2, 2}  // Cenário 4: 2 produtores e 2 consumidores
            };

            System.out.println("A executar os 4 cenários (totalTasks=" + totalTasks
                    + ", queueCapacity=" + queueCapacity + ")...\n");

            for (int i = 0; i < scenarios.length; i++) {
                System.out.println("--- Cenário " + (i + 1) + " ---");
                runSimulation(scenarios[i][0], scenarios[i][1], totalTasks, queueCapacity, verbose);
            }
            return;
        }

        if (args.length < 4) {
            System.err.println("Uso: java Main [<produtores> <consumidores> <totalTarefas> <capacidadeFila> [verbose]]");
            return;
        }

        try {
            int numProducers = Integer.parseInt(args[0]);
            int numConsumers = Integer.parseInt(args[1]);
            int totalTasks = Integer.parseInt(args[2]);
            int queueCapacity = Integer.parseInt(args[3]);
            boolean verbose = args.length >= 5 && Boolean.parseBoolean(args[4]);

            if (numProducers <= 0 || numConsumers <= 0 || totalTasks < 0 || queueCapacity <= 0) {
                System.err.println("Erro: produtores, consumidores e capacidade devem ser > 0; totalTarefas >= 0.");
                return;
            }

            runSimulation(numProducers, numConsumers, totalTasks, queueCapacity, verbose);
        } catch (NumberFormatException e) {
            System.err.println("Erro: os 4 primeiros argumentos têm de ser números inteiros.");
        }
    }

    public static void runSimulation(int numProducers, int numConsumers,
                                     int totalTasks, int queueCapacity, boolean verbose) {
        TaskQueue queue = new TaskQueue(queueCapacity);
        SystemStats stats = new SystemStats(numConsumers);

        List<Thread> producerThreads = new ArrayList<>();
        List<Thread> consumerThreads = new ArrayList<>();

        stats.startTime();

        for (int c = 0; c < numConsumers; c++) {
            Thread consumerThread = new Thread(
                    new Consumer(c + 1, c, queue, stats, verbose),
                    "Consumer-" + (c + 1)
            );
            consumerThreads.add(consumerThread);
            consumerThread.start();
        }

        int baseTasks = totalTasks / numProducers;
        int remainder = totalTasks % numProducers;
        int currentStartId = 1;

        for (int p = 0; p < numProducers; p++) {
            int extra = (p < remainder) ? 1 : 0;
            int countForProducer = baseTasks + extra;
            int startId = currentStartId;
            int endId = (countForProducer > 0) ? (startId + countForProducer - 1) : (startId - 1);
            currentStartId += countForProducer;

            Thread producerThread = new Thread(
                    new Producer(p + 1, startId, endId, queue, stats, verbose),
                    "Producer-" + (p + 1)
            );
            producerThreads.add(producerThread);
            producerThread.start();
        }

        try {
            for (Thread pt : producerThreads) {
                pt.join();
            }

            for (int c = 0; c < numConsumers; c++) {
                queue.enqueue(Task.createPoisonPill());
            }

            for (Thread ct : consumerThreads) {
                ct.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Execução principal interrompida.");
        } finally {
            stats.stopTimer();
        }

        stats.printSummary(numProducers, numConsumers, totalTasks, queueCapacity);
    }
}