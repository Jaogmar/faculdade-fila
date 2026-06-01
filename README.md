# Sistema de Fila de Chamados — Departamento de TI

Sistema de fila para chamados de um departamento de Tecnologia da Informação.
Os chamados são atendidos por **prioridade**, com desempate por **ordem de
criação** (FIFO dentro da mesma prioridade).

## Convenção de prioridade

> **Quanto menor o valor inteiro da prioridade, maior a urgência.**

Ou seja, um chamado de prioridade `0` é atendido antes de um de prioridade `1`;
valores negativos são permitidos e indicam urgência ainda maior.

Quando dois chamados têm a **mesma** prioridade, é atendido primeiro aquele que
foi adicionado primeiro (FIFO).

## Tecnologia

- **Java 21**
- **Maven** (layout padrão)
- **JUnit 5** para os testes

## Estrutura

```
.
├── pom.xml
├── .gitignore
├── README.md
└── src/
    ├── main/java/faculdade/fila/
    │   ├── dto/Chamado.java
    │   └── service/SistemaDeChamado.java
    └── test/java/faculdade/fila/service/SistemaDeChamadoTest.java
```

## API (`SistemaDeChamado`)

| Método                  | Descrição                                                              |
|-------------------------|------------------------------------------------------------------------|
| `adicionar(Chamado)`    | Insere um chamado na fila.                                             |
| `proximo()`             | Remove e retorna o chamado de maior prioridade.                       |
| `consultarOProximo()`   | Retorna o próximo chamado **sem** removê-lo.                          |
| `tamanho()`             | Retorna a quantidade de chamados na fila (`long`).                    |
| `estaVazia()`           | Auxiliar: indica se a fila está vazia.                                |
| `listar()`              | Auxiliar: cópia imutável da fila, na ordem de atendimento.            |

### Comportamento em fila vazia

`proximo()` e `consultarOProximo()` lançam `java.util.NoSuchElementException`
quando a fila está vazia.

## Implementação da ordenação (manual)

Não é usada `PriorityQueue` nem qualquer fila por prioridade pronta. A estrutura
mantém uma `LinkedList` **sempre ordenada**: a cada inserção, o novo chamado é
colocado imediatamente antes do primeiro elemento cuja prioridade seja
*estritamente* maior (menos urgente). Como os elementos de prioridade igual já
presentes ficam à frente do novo, o desempate FIFO é garantido naturalmente, e
o início da lista é sempre o próximo a ser atendido.

## Como executar

Compilar e rodar os testes:

```bash
mvn test
```

Empacotar o projeto (gera o `.jar` em `target/`):

```bash
mvn clean package
```

Compilar apenas:

```bash
mvn clean compile
```
