// Estatísticas partilhadas: contadores protegidos com synchronized.
public class SystemStats {
    private int totalProduced=0;
    private int totalProcessed=0;
    private final int[] processedPerConsumer; // tarefas de cada consumidor
    private long startTimeNanos;
    private long endTimeNanos;

    public SystemStats(int numConsumer){
        this.processedPerConsumer=new int[numConsumer];
    }

    // Só a thread main mexe no cronómetro: não precisa de sincronização
    public void startTime(){
        this.startTimeNanos=System.nanoTime();
    }

    public void stopTimer(){
        this.endTimeNanos=System.nanoTime();
    }

    // synchronized: totalProduced++ não é atómico (ler, somar, escrever)
    public synchronized void incrementProduced(){
        totalProduced++;
    }

    public synchronized void recordProcessed(int consumerIndex){
        totalProcessed++;
        if(consumerIndex>=0&&consumerIndex<processedPerConsumer.length){
            processedPerConsumer[consumerIndex]++;
        }
    }

    public synchronized int getTotalProduced(){
        return totalProduced;
    }

    public synchronized int getTotalProcessed(){
        return totalProcessed;
    }

    // Devolve uma cópia, para ninguém alterar o array interno
    public synchronized int[] getProcessedPerConsumer(){
        return processedPerConsumer.clone();
    }

    public double getElapsedTimeMillis(){
        return (endTimeNanos-startTimeNanos)/1_000_000.0; // ns -> ms
    }

    public void printSummary(int numProducers, int numConsumers, int targetTasks, int queueCapacity) {
        System.out.println("\n================ RESUMO DA EXECUÇÃO ================");
        System.out.println("Configuração: " + numProducers + " Produtor(es) | "
                + numConsumers + " Consumidor(es) | Fila: " + queueCapacity);
        System.out.println("Tarefas previstas:   " + targetTasks);
        System.out.println("Tarefas produzidas:  " + getTotalProduced());
        System.out.println("Tarefas processadas: " + getTotalProcessed());
        int[] perConsumer = getProcessedPerConsumer();
        for (int i = 0; i < perConsumer.length; i++) {
            System.out.println("  -> Consumidor #" + (i + 1) + ": " + perConsumer[i] + " tarefas");
        }
        System.out.printf("Tempo total de execução: %.3f ms%n", getElapsedTimeMillis());
        System.out.println("====================================================\n");
    }
}
