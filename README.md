# Controle de empréstimos de laboratório

Aplicação Java para cadastrar equipamentos, registrar empréstimos e calcular multas por atraso. O acervo de demonstração inclui quatro notebooks, dois projetores e três kits de componentes.

Projeto individual de Programação Orientada a Objetos do IFPB, Campus Monteiro, desenvolvido com apoio de inteligência artificial.

## Prazos e multas

| Equipamento | Prazo | Regra por atraso | Multa por 3 dias |
| --- | ---: | --- | ---: |
| Notebook | 7 dias | R$ 5 por dia | R$ 15,00 |
| Projetor | 2 dias | R$ 10 no primeiro dia, com acréscimo de R$ 5 a cada diária seguinte | R$ 45,00 |
| Kit de componentes | 15 dias | Isento | R$ 0,00 |

No caso do projetor, três dias de atraso somam R$ 10 + R$ 15 + R$ 20. O sistema bloqueia um segundo empréstimo do mesmo equipamento enquanto a primeira retirada estiver em aberto.

## Ciclo do equipamento

```mermaid
flowchart TD
    A[Disponível] -->|Retirada| B[Emprestado]
    B -->|Nova tentativa de retirada| C[Empréstimo recusado]
    C --> B
    B -->|Devolução| D[Calcular multa conforme tipo e atraso]
    D --> A
```

## Como executar

Use JDK 21 e Maven 3.9.x. O projeto define Java 17 como alvo de compilação e usa JavaFX 21.0.5. Execute os comandos na pasta que contém o `pom.xml` e o diretório `dados/`.

### Demonstração no terminal

```sh
mvn compile exec:java
```

O roteiro empresta o notebook `PAT-1001`, tenta emprestá-lo novamente e registra sua devolução no prazo. Depois simula as três políticas de multa e devolve o projetor `PAT-2001` com três dias de atraso. Com os arquivos originais, o resultado final é de **9 itens disponíveis e R$ 45,00 em multas**.

### Verificação das regras

Com os dados de exemplo, execute os dois comandos na raiz do projeto.

```sh
mvn compile
java -cp target/classes scripts/Verificar.java
```

O teste cobre a devolução no prazo e atrasos de um, dois e três dias para cada tipo de equipamento. Em cada cenário, verifica também o bloqueio de retirada e devolução duplicadas. Ao final, confere se há empréstimos pendentes.

### Interface gráfica

No Windows, com o JDK e o Maven disponíveis no terminal, extraia o projeto e dê dois cliques em `Abrir.cmd`. O atalho executa o Maven na pasta do projeto.

Em um computador com ambiente gráfico, execute:

```sh
mvn javafx:run
```

Use **Novo emprestimo** para associar uma pessoa a um equipamento disponível. Ao receber o equipamento de volta, selecione o empréstimo em aberto e use **Registrar devolucao**. A opção **Cadastrar item** permite ampliar o acervo.

## Dados e limitações

- `dados/acervo.csv` contém o tipo, o patrimônio e a descrição de cada item. O cadastro de novos itens altera esse arquivo.
- `dados/pessoas.csv` contém cadastros fictícios usados na demonstração.
- Os empréstimos e as multas ficam em memória durante a sessão. Ao reiniciar, o sistema recarrega o acervo e as pessoas, sem recuperar o histórico de movimentações.

## Organização do código

| Componente | Responsabilidade |
| --- | --- |
| `modelo` | A classe abstrata `Item` reúne o controle de disponibilidade. As subclasses definem os prazos e cada item delega a multa a uma implementação de `RegraMulta`. |
| `servico` | `ServicoEmprestimo` coordena cadastros, retiradas, devoluções e consultas. |
| `persistencia` | `RepositorioArquivoTexto` implementa a interface `Repositorio` para acesso aos CSVs. |
| `ui` | Telas JavaFX e avisos ao usuário. |
| `MontadorSistema` | Associa cada tipo à regra de multa e fornece as dependências ao serviço. |
