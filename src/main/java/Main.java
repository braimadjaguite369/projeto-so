import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Configura, arranca e termina o sistema; também corre as experiências.
public class Main {

    // Parâmetros das experiências (iguais em todos os cenários)
    private static final int EXP_TOTAL_TASKS = 200;
    private static final int EXP_QUEUE_CAPACITY = 10;
    private static final int EXP_DELAY_MS = 10;
    private static final int EXP_RUNS_PER_SCENARIO = 5;

    private static final int[][] SCENARIOS = {
            {1, 1}, // Cenário 1: 1 produtor e 1 consumidor
            {2, 1}, // Cenário 2: 2 produtores e 1 consumidor
            {1, 2}, // Cenário 3: 1 produtor e 2 consumidores
            {2, 2}  // Cenário 4: 2 produtores e 2 consumidores
    };

    private static final String USAGE =
            "Uso: java Main [<produtores> <consumidores> <totalTarefas> <capacidadeFila> [atrasoMs] [--silencioso]]\n"
          + "  Sem argumentos: corre as experiências (4 cenários x " + EXP_RUNS_PER_SCENARIO + " execuções).\n"
          + "  atrasoMs:       tempo de processamento simulado por tarefa, em ms (por omissão 0).\n"
          + "  --silencioso:   não imprime cada tarefa produzida e processada, só o resumo.";

     static void main(String[] args) {
        if (args.length == 0) { // sem argumentos: modo experiências
            runExperiments();
            return;
        }

        // Separa a opção --silencioso dos parâmetros numéricos
        boolean printTasks = true;
        List<String> numbers = new ArrayList<>();
        for (String arg : args) {
            if (arg.equals("--silencioso")) {
                printTasks = false;
            } else {
                numbers.add(arg);
            }
        }

        if (numbers.size() < 4 || numbers.size() > 5) {
            System.err.println(USAGE);
            System.exit(1);
        }

        try {
            int numProducers = Integer.parseInt(numbers.get(0));
            int numConsumers = Integer.parseInt(numbers.get(1));
            int totalTasks = Integer.parseInt(numbers.get(2));
            int queueCapacity = Integer.parseInt(numbers.get(3));
            int delayMs = numbers.size() == 5 ? Integer.parseInt(numbers.get(4)) : 0; // opcional

            // Valida antes de criar threads
            if (numProducers <= 0 || numConsumers <= 0 || totalTasks < 0 || queueCapacity <= 0 || delayMs < 0) {
                System.err.println("Erro: produtores, consumidores e capacidade devem ser > 0; totalTarefas e atrasoMs >= 0.");
                System.exit(1);
            }

            SystemStats stats = runSimulation(numProducers, numConsumers, totalTasks, queueCapacity, delayMs, printTasks);
            stats.printSummary(numProducers, numConsumers, totalTasks, queueCapacity);
        } catch (NumberFormatException e) {
            System.err.println("Erro: os parâmetros numéricos têm de ser números inteiros.\n" + USAGE);
            System.exit(1);
        }
    }

    // Corre os 4 cenários x 5 vezes e mostra médias e CSV
    private static void runExperiments() {
        int numScenarios = SCENARIOS.length;
        int runs = EXP_RUNS_PER_SCENARIO;

        System.out.println("A executar as experiências: " + numScenarios + " cenários x " + runs + " execuções");
        System.out.println("totalTarefas=" + EXP_TOTAL_TASKS + ", capacidadeFila=" + EXP_QUEUE_CAPACITY
                + ", atrasoMs=" + EXP_DELAY_MS + " (iguais em todos os cenários)");
        System.out.println("(Em modo de medição não se imprime cada tarefa: o System.out é sincronizado e falsearia os tempos.)\n");

        // Aquecimento: o arranque da JVM não penaliza o 1.º cenário
        System.out.print("Aquecimento (não contabilizado)... ");
        runSimulation(2, 2, EXP_TOTAL_TASKS, EXP_QUEUE_CAPACITY, EXP_DELAY_MS, false);
        System.out.println("feito.\n");

        double[][] times = new double[numScenarios][runs];
        int[][][] perConsumer = new int[numScenarios][runs][];
        int[][] produced = new int[numScenarios][runs];
        int[][] processed = new int[numScenarios][runs];
        boolean allConsistent = true;

        // Alterna os cenários em cada repetição para repartir o ruído
        for (int r = 0; r < runs; r++) {
            for (int s = 0; s < numScenarios; s++) {
                int p = SCENARIOS[s][0];
                int c = SCENARIOS[s][1];
                SystemStats stats = runSimulation(p, c, EXP_TOTAL_TASKS, EXP_QUEUE_CAPACITY, EXP_DELAY_MS, false);

                times[s][r] = stats.getElapsedTimeMillis();
                perConsumer[s][r] = stats.getProcessedPerConsumer();
                produced[s][r] = stats.getTotalProduced();
                processed[s][r] = stats.getTotalProcessed();
                if (produced[s][r] != EXP_TOTAL_TASKS || processed[s][r] != EXP_TOTAL_TASKS) {
                    allConsistent = false; // perdeu ou repetiu tarefas
                }

                System.out.printf("Execução %d/%d | Cenário %d (%dP x %dC) | produzidas=%d processadas=%d | %.1f ms%n",
                        r + 1, runs, s + 1, p, c, produced[s][r], processed[s][r], times[s][r]);
            }
        }

        printResultsTable(times, perConsumer);

        System.out.println(allConsistent
                ? "Verificação: em todas as execuções produzidas = processadas = " + EXP_TOTAL_TASKS + "."
                : "ATENÇÃO: houve execuções com produzidas ou processadas diferentes de " + EXP_TOTAL_TASKS + "!");

        printCsv(times, perConsumer, produced, processed);
    }

    // Tabela por cenário: média, desvio, mín, máx e tarefas por consumidor
    private static void printResultsTable(double[][] times, int[][][] perConsumer) {
        System.out.println("\n===================== RESULTADOS (" + EXP_RUNS_PER_SCENARIO + " execuções por cenário) =====================");
        System.out.printf("%-9s %-6s %10s %10s %10s %10s   %s%n",
                "Cenário", "PxC", "Média(ms)", "Desvio", "Mín", "Máx", "Média de tarefas por consumidor");
        for (int s = 0; s < SCENARIOS.length; s++) {
            double[] t = times[s];
            double mean = 0, min = Double.MAX_VALUE, max = 0;
            for (double v : t) {
                mean += v;
                min = Math.min(min, v);
                max = Math.max(max, v);
            }
            mean /= t.length;
            double sq = 0;
            for (double v : t) {
                sq += (v - mean) * (v - mean);
            }
            double stdev = t.length > 1 ? Math.sqrt(sq / (t.length - 1)) : 0; // desvio padrão amostral

            int numConsumers = SCENARIOS[s][1];
            StringBuilder consumers = new StringBuilder();
            for (int c = 0; c < numConsumers; c++) {
                double sum = 0;
                for (int[] run : perConsumer[s]) {
                    sum += run[c];
                }
                if (c > 0) consumers.append(" | ");
                consumers.append(String.format("C%d: %.1f", c + 1, sum / perConsumer[s].length));
            }

            System.out.printf("%-9s %-6s %10.1f %10.1f %10.1f %10.1f   %s%n",
                    "#" + (s + 1), SCENARIOS[s][0] + "x" + SCENARIOS[s][1], mean, stdev, min, max, consumers);
        }
        System.out.println("=====================================================================================\n");
    }

    // CSV para colar na folha de cálculo (ponto decimal, separador vírgula)
    private static void printCsv(double[][] times, int[][][] perConsumer, int[][] produced, int[][] processed) {
        System.out.println("\n--- CSV ---");
        System.out.println("cenario,execucao,produtores,consumidores,tarefas,capacidade,atraso_ms,produzidas,processadas,tempo_ms,tarefas_c1,tarefas_c2");
        for (int s = 0; s < SCENARIOS.length; s++) {
            for (int r = 0; r < EXP_RUNS_PER_SCENARIO; r++) {
                int[] pc = perConsumer[s][r];
                System.out.printf(Locale.ROOT, "%d,%d,%d,%d,%d,%d,%d,%d,%d,%.3f,%d,%s%n",
                        s + 1, r + 1, SCENARIOS[s][0], SCENARIOS[s][1], EXP_TOTAL_TASKS, EXP_QUEUE_CAPACITY,
                        EXP_DELAY_MS, produced[s][r], processed[s][r], times[s][r],
                        pc[0], pc.length > 1 ? String.valueOf(pc[1]) : "");
            }
        }
    }

    // Uma execução completa: cria threads, espera por elas e devolve as estatísticas
    public static SystemStats runSimulation(int numProducers, int numConsumers, int totalTasks,
                                            int queueCapacity, int delayMs, boolean printTasks) {
        TaskQueue queue = new TaskQueue(queueCapacity);
        SystemStats stats = new SystemStats(numConsumers);

        List<Thread> producerThreads = new ArrayList<>();
        List<Thread> consumerThreads = new ArrayList<>();

        stats.startTime();

        // Consumidores primeiro: ficam à espera de tarefas
        for (int c = 0; c < numConsumers; c++) {
            Thread consumerThread = new Thread(
                    new Consumer(c + 1, c, queue, stats, delayMs, printTasks),
                    "Consumer-" + (c + 1)
            );
            consumerThreads.add(consumerThread);
            consumerThread.start();
        }

        // Reparte as tarefas: o resto vai para os primeiros produtores
        int baseTasks = totalTasks / numProducers;
        int remainder = totalTasks % numProducers;
        int currentStartId = 1;

        for (int p = 0; p < numProducers; p++) {
            int extra = (p < remainder) ? 1 : 0;
            int countForProducer = baseTasks + extra;
            int startId = currentStartId;
            int endId = (countForProducer > 0) ? (startId + countForProducer - 1) : (startId - 1); // intervalo vazio se 0
            currentStartId += countForProducer;

            Thread producerThread = new Thread(
                    new Producer(p + 1, startId, endId, queue, stats, printTasks),
                    "Producer-" + (p + 1)
            );
            producerThreads.add(producerThread);
            producerThread.start();
        }

        // Terminação controlada
        try {
            for (Thread pt : producerThreads) {
                pt.join(); // 1. espera que os produtores acabem
            }

            for (int c = 0; c < numConsumers; c++) {
                queue.enqueue(Task.createPoisonPill()); // 2. uma pílula por consumidor (FIFO: ficam depois das tarefas reais)
            }

            for (Thread ct : consumerThreads) {
                ct.join(); // 3. espera que os consumidores esvaziem a fila
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Execução principal interrompida.");
        } finally {
            stats.stopTimer();
        }

        return stats;
    }
}
