# ProjetoSO
## _Trabalho prático de Sistemas Operativos-2026/2027_

### 1. Objetivos e contextualização
O presente trabalho consiste no desenvolvimento de um sistema de processamento ``concorrente`` de tarefas, implementado em uma das duas linguagens de programação recomendadas: C ou Java. As duas implementações deverão resolver exatamente o mesmo problema, possuir funcionalidades equivalentes e permitir comparar os mecanismos de concorrência e sincronização disponibilizados pelas respetivas linguagens.

O sistema simulará a existência de vários ``produtores`` de tarefas e de vários ``consumidores`` responsáveis pelo seu processamento. As tarefas serão colocadas numa fila partilhada de capacidade limitada, obrigando à utilização de mecanismos de ``sincronização`` para garantir o correto funcionamento da aplicação.

Pretende-se consolidar os seguintes conhecimentos:
* Criação, execução e terminação de *threads*;
* Concorrência e sincronização;
* Problema clássico produtor-consumidor;
* Utilização de *mutexes* e semáforos;
* Identificação e resolução de *race conditions*;
* Noções de *deadlock*;
* Análise do desempenho de aplicações concorrentes.

### 2. Descrição do sistema
O sistema deverá permitir a criação de várias ``*threads* produtoras``, responsáveis por gerar tarefas, e várias ``*threads* consumidoras``, responsáveis por retirar tarefas da fila e processá-las.

Cada ``tarefa`` deverá possuir um identificador único e um valor inteiro que será utilizado para simular o seu processamento. O processamento consistirá, por exemplo, no cálculo do quadrado desse valor e na apresentação do resultado.

A ``fila`` partilhada deverá possuir uma capacidade máxima definida pelo utilizador. Quando a fila estiver cheia, os produtores deverão aguardar até existir espaço disponível. Quando a fila estiver vazia, os consumidores deverão aguardar até existir uma tarefa disponível.

O sistema deverá garantir que as tarefas não são perdidas nem processadas mais do que uma vez, assegurando a consistência dos dados partilhados.

O número de produtores, consumidores, tarefas a produzir e capacidade da fila deverão ser definidos antes do início da execução.

## Autores
* [JPCunha](https://https://github.com/JPCunha54)
* [Dinis Ribeiro](https://github.com/dinisribeirovski)
* [Braima Djaguité](https://github.com/braimadjaguite369)
