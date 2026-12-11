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

## Compilação e execução
Todos os comandos seguintes devem ser executados a partir da diretoria raiz do projeto, onde se encontra o ficheiro `build.gradle`.

### 1. Compilar e realizar as verificações de construção do projeto

**Windows (PowerShell):**

```powershell
.\gradlew build
```
**Linux / macOS:**

```bash
./gradlew build
```

### 2. Executar o sistema principal (Main)

O programa tem dois modos.

#### 2.1 Execução com parâmetros definidos pelo utilizador

```
Main <produtores> <consumidores> <totalTarefas> <capacidadeFila> [atrasoMs] [--silencioso]
```

| Parâmetro | Significado | Valores |
|---|---|---|
| `produtores` | Nº de threads produtoras | inteiro > 0 |
| `consumidores` | Nº de threads consumidoras | inteiro > 0 |
| `totalTarefas` | Nº total de tarefas a produzir (repartidas pelos produtores) | inteiro ≥ 0 |
| `capacidadeFila` | Capacidade máxima da fila partilhada | inteiro > 0 |
| `atrasoMs` (opcional) | Tempo de processamento simulado por tarefa, em ms | inteiro ≥ 0, por omissão 0 |
| `--silencioso` (opcional) | Não imprime cada tarefa; mostra só o resumo final | — |

Por omissão, cada tarefa produzida e processada é impressa, com o resultado do cálculo (ex.: `[Consumidor-1] Tarefa 4: 7 x 7 = 49`). No fim é apresentado o resumo: tarefas produzidas, processadas, processadas por cada consumidor e tempo total de execução.

**Windows (PowerShell):**
```powershell
.\gradlew run --args="2 2 20 5 10"
```
**Linux / macOS:**
```bash
./gradlew run --args="2 2 20 5 10"
```

#### 2.2 Experiências (sem argumentos)

Sem argumentos, o programa corre os 4 cenários do enunciado (1P×1C, 2P×1C, 1P×2C, 2P×2C), cada um **5 vezes**, sempre com **200 tarefas, capacidade 10 e atraso de 10 ms por tarefa**. Antes das medições faz uma execução de aquecimento, que não é contabilizada, para que o arranque da JVM não penalize o primeiro cenário. As repetições alternam os cenários (1, 2, 3, 4, 1, 2, …) para repartir o ruído do sistema por todos.

Neste modo não se imprime cada tarefa, porque o `System.out` é sincronizado e falsearia os tempos. No fim mostra uma tabela com média, desvio padrão, mínimo e máximo do tempo e a média de tarefas por consumidor, seguida de um bloco CSV pronto a colar numa folha de cálculo. Demora cerca de 35 segundos.

**Windows (PowerShell):**
```powershell
.\gradlew run
```
**Linux / macOS:**
```bash
./gradlew run
```

### 3. Executar a demonstração de Race Condition (RaceConditionDemo)

**Windows (PowerShell):**

```powershell
.\gradlew runRaceCondition
```

**Linux / macOS:**

```bash
./gradlew runRaceCondition
```

### 4. Alternativa sem Gradle (`javac` / `java`)

A partir da diretoria raiz do projeto:

**Windows (PowerShell):**
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem src/main/java/*.java)
java -cp out Main 2 2 20 5 10
java -cp out Main
java -cp out RaceConditionDemo
```
**Linux / macOS:**
```bash
javac -encoding UTF-8 -d out src/main/java/*.java
java -cp out Main 2 2 20 5 10
java -cp out Main
java -cp out RaceConditionDemo
```

