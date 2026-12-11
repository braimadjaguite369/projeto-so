
public class Consumer implements Runnable{
    private final int consumerId;
    private final int consumerIndex;
    private final TaskQueue queue;
    private final SystemStats stats;
    private final int delayMs;
    private final boolean printResults;

    public Consumer(int consumerId,int consumerIndex,TaskQueue queue,SystemStats stats,
                    int delayMs, boolean printResults){
        this.consumerId=consumerId;
        this.consumerIndex=consumerIndex;
        this.queue=queue;
        this.stats=stats;
        this.delayMs=delayMs;
        this.printResults=printResults;
    }

    @Override
    public void run(){
        try{
            while(true){
                Task task= queue.dequeue();
                if(task.isPoisonPill()){
                    break;
                }
                long result=task.process();

                // Simula trabalho com custo, para os tempos dos cenários terem significado.
                // Acontece fora da secção crítica (o dequeue já libertou o mutex),
                // por isso vários consumidores trabalham realmente em paralelo.
                if(delayMs>0){
                    Thread.sleep(delayMs);
                }

                stats.recordProcessed(consumerIndex);
                if (printResults) {
                    System.out.println("[Consumidor-" + consumerId + "] Tarefa " + task.getId() + ": "
                            + task.getValue() + " x " + task.getValue() + " = " + result);
                }
            }
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
            System.out.println("[Consumidor-" + consumerId + "] Interrompido.");
        }
    }
}
