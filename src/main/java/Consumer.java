
// Thread consumidora: retira e processa tarefas até receber a pílula venenosa.
public class Consumer implements Runnable{
    private final int consumerId;
    private final int consumerIndex; // posição nas estatísticas (0..n-1)
    private final TaskQueue queue;
    private final SystemStats stats;
    private final int delayMs;            // trabalho simulado por tarefa
    private final boolean printResults;   // imprime cada resultado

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
                Task task= queue.dequeue(); // bloqueia se a fila estiver vazia
                if(task.isPoisonPill()){
                    break; // fim: não há mais tarefas
                }
                long result=task.process();

                // Simula trabalho; fora do mutex, por isso os consumidores trabalham em paralelo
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
            Thread.currentThread().interrupt(); // repõe a flag de interrupção
            System.out.println("[Consumidor-" + consumerId + "] Interrompido.");
        }
    }
}
