# Projeto de Sistemas Operativos — Sistema Concorrente Produtor-Consumidor

Implementação em Java de um sistema concorrente baseado no modelo Produtor-Consumidor com fila limitada FIFO sincronizada por semáforos (`java.util.concurrent.Semaphore`), recolha de estatísticas *thread-safe* (`synchronized`), terminação controlada via *Poison Pill* e demonstração prática de *race condition*.

## Requisitos
- **Java Development Kit (JDK):** Java 21 (compatível com Java 17+)
- **Build tool:** Gradle Wrapper incluído (`gradlew` / `gradlew.bat`) ou compilação direta via `javac`

## Estrutura do Código (`src/main/java/`)
- `Task.java`: unidade de trabalho imutável (`id`, `value`), cálculo do quadrado e sinal de encerramento (*Poison Pill*).
- `TaskQueue.java`: fila circular FIFO de capacidade fixa sincronizada com três semáforos (`emptySlots`, `filledSlots`, `mutex`), sem recurso a `BlockingQueue`.
- `SystemStats.java`: registo *thread-safe* (`synchronized`) de tarefas produzidas, processadas, contagem por consumidor e medição de tempo (`System.nanoTime()`).
- `Producer.java`: thread `Runnable` responsável pela geração de tarefas dentro de um intervalo exclusivo de IDs.
- `Consumer.java`: thread `Runnable` responsável por retirar tarefas da fila, processar o quadrado do valor e encerrar ao receber a *Poison Pill*.
- `Main.java`: configuração da simulação, execução dos 4 cenários obrigatórios (1P/1C, 2P/1C, 1P/2C, 2P/2C) e coordenação da terminação controlada.
- `RaceConditionDemo.java`: demonstração comparativa da atualização concorrente de um contador partilhado sem sincronização vs. com `synchronized`.

## Compilação

### Opção A — Via Gradle
```powershell
.\gradlew build