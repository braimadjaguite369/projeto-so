import javax.management.relation.RelationNotFoundException;
import java.util.Random;

public class Producer implements Runnable{

    private final int producerId;
    private final int startId;
    private final int endId;
    private final TaskQueue queue;
    private final SystemStats stats;
    private final boolean verbose;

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
                // Gera um valor inteiro aleatório entre 1 e 100 para simular a tarefa
                int value = random.nextInt(100) + 1;
                Task task = new Task(taskId, value);

                // Insere na fila (bloqueia automaticamente se estiver cheia)
                queue.enqueue(task);
                stats.incrementProduced();

                if (verbose) {
                    System.out.println("[Produtor-" + producerId + "] Produziu " + task);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("[Produtor-" + producerId + "] Interrompido.");
        }
    }
}