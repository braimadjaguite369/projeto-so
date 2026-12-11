// Tarefa: id único + valor a processar (imutável, segura entre threads).
public class Task {
    private final int id;
    private final int value;
    private final boolean poisonPill; // true = sinal de fim para o consumidor

    // Tarefa normal
    public Task(int id, int value){
        this.id=id;
        this.value=value;
        this.poisonPill=false;
    }

    // Só usado por createPoisonPill()
    private Task(boolean poisonPill){
        this.id=-1;
        this.value=0;
        this.poisonPill=poisonPill;
    }

    // Cria a "pílula venenosa" que manda um consumidor terminar
    public static Task createPoisonPill(){
        return new Task(true);
    }

    public int getId(){
        return id;
    }

    public int getValue(){
        return value;
    }

    public boolean isPoisonPill(){
        return poisonPill;
    }

    // Processamento: quadrado do valor (long evita overflow)
    public long process(){
        return (long) value*value;
    }

    @Override
    public String toString(){
        return "Task{id=" + id + ", value=" + value + "}";
    }

}
