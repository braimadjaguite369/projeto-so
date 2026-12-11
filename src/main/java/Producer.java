import java.util.Random;

// Thread produtora: cria as tarefas com ids de startId a endId.
public class Producer implements Runnable{

    private final int producerId;
    private final int startId; // intervalo de ids exclusivo deste produtor
    private final int endId;   // (garante ids únicos sem sincronização)
    private final TaskQueue queue;
    private final SystemStats stats;
    private final boolean verbose; // imprime cada tarefa produzida

    public Producer(int producerId,int startId, int endId,TaskQueue queue, SystemStats stats, boolean verbose){
        this.producerId = producerId;
        this.startId = startId;
        this.endId = endId;
        this.queue = queue;
        this.stats = stats;
        this.verbose = verbose;
    }

    @Override
    public void run() {
        Random random = new Random();
        try {
            for (int taskId = startId; taskId <= endId; taskId++) {
                int value = random.nextInt(100) + 1; // valor de 1 a 100
                Task task = new Task(taskId, value);

                queue.enqueue(task); // bloqueia se a fila estiver cheia
                stats.incrementProduced();

                if (verbose) {
                    System.out.println("[Produtor-" + producerId + "] Produziu " + task);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // repõe a flag de interrupção
            System.err.println("[Produtor-" + producerId + "] Interrompido.");
        }
    }
}
