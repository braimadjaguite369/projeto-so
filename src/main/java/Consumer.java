import java.sql.SQLOutput;

public class Consumer implements Runnable{
    private final int consumerId;
    private final int consumerIndex;
    private final TaskQueue queue;
    private final SystemStats stats;
    private final boolean verbose;

    public Consumer(int consumerId,int consumerIndex,TaskQueue queue,SystemStats stats, boolean verbose){
        this.consumerId=consumerId;
        this.consumerIndex=consumerIndex;
        this.queue=queue;
        this.stats=stats;
        this.verbose=verbose;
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
                stats.recordProcessed(consumerIndex);
                if(verbose){
                    System.out.println("\"[Consumidor-\" + consumerId + \"] Processou \" + task\n" +
                            "                            + \" -> Quadrado = \" + result);");
                }
            }
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
            System.out.println("[Consumidor-" + consumerId + "] Interrompido.");
        }
    }
}
