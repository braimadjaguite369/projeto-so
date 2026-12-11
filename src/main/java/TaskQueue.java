import java.util.concurrent.Semaphore;

// Fila circular limitada (produtor-consumidor) com 3 semáforos.
public class TaskQueue {
    private final Task[] buffer;
    private final int capacity;
    private int head=0;  // próxima posição a ler
    private int tail=0;  // próxima posição a escrever
    private int count=0; // nº de tarefas na fila

    private final Semaphore emptySlots;  // lugares livres
    private final Semaphore filledSlots; // tarefas disponíveis
    private final Semaphore mutex;       // exclusão mútua no buffer

    public TaskQueue(int capacity){
        if(capacity<=0){
            throw new IllegalArgumentException("A capacidade da fila deve ser superior a zero");
        }
        this.capacity=capacity;
        this.buffer=new Task[capacity];
        this.emptySlots=new Semaphore(capacity); // começa toda livre
        this.filledSlots=new Semaphore(0);       // começa vazia
        this.mutex=new Semaphore(1);             // semáforo binário = mutex
    }

    // Produtor: bloqueia se a fila estiver cheia
    public void enqueue(Task task) throws InterruptedException{
        emptySlots.acquire(); // espera lugar livre (antes do mutex, senão deadlock)
        mutex.acquire();
        try{
            buffer[tail]=task;
            tail=(tail+1)%capacity; // avança circularmente
            count++;
        }finally {
            mutex.release(); // liberta sempre, mesmo com exceção
        }
        filledSlots.release(); // avisa: mais uma tarefa
    }

    // Consumidor: bloqueia se a fila estiver vazia
    public Task dequeue() throws InterruptedException{
        filledSlots.acquire(); // espera tarefa (antes do mutex, senão deadlock)
        mutex.acquire();
        Task task;
        try {
            task=buffer[head];
            buffer[head]=null; // larga a referência
            head=(head+1)%capacity;
            count--;
        }finally {
            mutex.release();
        }
        emptySlots.release(); // avisa: mais um lugar livre
        return task;
    }
    public int getCapacity(){
        return capacity;
    }
    // Nº atual de tarefas (lido dentro do mutex)
    public int size() throws InterruptedException{
        mutex.acquire();
        try{
            return count;
        }finally {
            mutex.release();
        }
    }
}
