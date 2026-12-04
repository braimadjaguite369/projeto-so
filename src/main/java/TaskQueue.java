import java.util.concurrent.Semaphore;

public class TaskQueue {
    private final Task[] buffer;
    private final int capacity;
    private int head=0;
    private int tail=0;
    private int count=0;

    // Semáforos para sincronização produtor-consumidor
    private final Semaphore emptySlots;
    private final Semaphore filledSlots;
    private final Semaphore mutex;

    public TaskQueue(int capacity){
        if(capacity<=0){
            throw new IllegalArgumentException("A capacidade da fila deve ser superior a zero");
        }
        this.capacity=capacity;
        this.buffer=new Task[capacity];
        this.emptySlots=new Semaphore(capacity);
        this.filledSlots=new Semaphore(0);
        this.mutex=new Semaphore(1);
    }

    public void enqueue(Task task) throws InterruptedException{
        //1.Aguarda ate existir espaço livre na fila
        emptySlots.acquire();
        //2.Entra na secçao critica para manipulalr o buffer
        mutex.acquire();
        try{
            buffer[tail]=task;
            tail=(tail+1)%capacity;
            count++;
        }finally {
            //3.Liberta a secção crítica (sempre no finally para evitar deadlocks)
            mutex.release();
        }
        // 4. Sinaliza aos consumidores que há mais uma tarefa disponível
        filledSlots.release();
    }
    public Task dequeue() throws InterruptedException{
        // 1. Aguarda até existir uma tarefa na fila
        filledSlots.acquire();
        // 2. Entra na secção crítica para retirar a tarefa
        mutex.acquire();
        Task task;
        try {
            task=buffer[head];
            buffer[head]=null;
            head=(head+1)%capacity;
            count--;
        }finally {
            // 3. Liberta a secção crítica
            mutex.release();
        }
        emptySlots.release();
        return task;
    }
    public int getCapacity(){
        return capacity;
    }
    public int size() throws InterruptedException{
        mutex.acquire();
        try{
            return count;
        }finally {
            mutex.release();
        }
    }
}
