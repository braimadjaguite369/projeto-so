public class Task {
    private final int id;
    private final int value;
    private final boolean poisonPill;

    // Construtor para tarefas normais
    public Task(int id, int value){
        this.id=id;
        this.value=value;
        this.poisonPill=false;
    }

    // Construtor privado para sinal de terminacao
    private Task(boolean poisonPill){
        this.id=-1;
        this.value=0;
        this.poisonPill=poisonPill;
    }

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

    public long process(){
        return (long) value*value;
    }

    @Override
    public String toString(){
        return "Task{id=" + id + ", value=" + value + "}";
    }

}
