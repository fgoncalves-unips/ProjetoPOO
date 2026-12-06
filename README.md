# Final Roll: Battle

**Final Roll: Battle** é um jogo de cartas tático por turnos para 2 jogadores (1 contra 1 local no mesmo computador), desenvolvido em **Java** e **JavaFX**, que combina gestão de campo e modos de combate com o lançamento de um dado de 6 faces (`valor × dado`).

Projeto desenvolvido no âmbito da unidade curricular de **Programação Orientada a Objetos** — Escola Superior de Tecnologia de Setúbal (UNIPS).

---

## Equipa de Desenvolvimento

* **Daniel Soares**
* **Fernando Gonçalves**
* **Sakala Simão**

---

## Como Funciona o Jogo

* **Objetivo:** Cada jogador começa com **100 pontos de vida** (`Player.STARTING_LIFE`). Vence quem reduzir a vida do adversário a `0` primeiro. Se, no fim de um turno, já nenhum jogador puder atacar (sem cartas para comprar ou invocar e sem cartas que possam ficar em modo Ataque), o jogo acaba e vence quem tiver a maior pontuação final (em caso de empate, vence quem tiver mais vida).
* **Baralhos Temáticos:** Os jogadores escolhem entre o baralho de **Heróis** (`Theme.HEROES`) ou de **Monstros** (`Theme.MONSTERS`), cada um com 5 cartas baralhadas. Cada jogador começa com **2 cartas na mão** (`GameController.STARTING_HAND`).
* **Estrutura do Turno:**
    1. **Início do turno:** O jogador recebe **+5 pontos** (`Player.POINTS_PER_TURN`).
    2. **Compra de carta:** Pode comprar 1 carta do baralho por turno, pagando o custo definido pela dificuldade (`5`, `10` ou `15` pontos).
    3. **Invocação:** Pode invocar **1 carta por turno** da mão para um dos **3 slots do campo** (`Player.FIELD_SLOTS`), em modo **Ataque** (`Mode.ATTACK`) ou **Defesa** (`Mode.DEFENSE`).
    4. **Mudança de modo:** Pode mudar o modo das suas cartas no campo, se a dificuldade o permitir (`Card.canChangeMode()`).
    5. **Combate:** Apenas cartas em modo **Ataque** podem atacar, cada uma uma vez por turno. Nenhum jogador ataca no seu **1.º turno**. Cada lado lança um dado de 6 faces (`Dice`) e calcula-se:
       $$\text{Poder} = \text{Valor Atual (ATQ ou DEF)} \times \text{Dado (1 a 6)}$$
* **Resolução dos Duelos:**
    * **Carta atacante ganha:** A carta atacada é destruída. Se estava em **Ataque**, o dono perde vida igual à **diferença dos poderes**; se estava em **Defesa**, não perde vida. O atacante ganha **+20 pontos**.
    * **Carta atacada ganha:** O dono da carta atacante perde vida igual à **diferença dos poderes**. Se a carta atacada estava em **Ataque**, a carta atacante é destruída; se estava em **Defesa**, o ataque é bloqueado e a carta atacante sobrevive.
    * **Exemplo:** ATQ 7 × dado 4 = 28 contra uma carta em Ataque com ATQ 5 × dado 3 = 15. A carta atacada é destruída e o dono perde 28 - 15 = **13** de vida.
    * **Empate:** Ambas as cartas são destruídas e ninguém perde vida.
    * **Campo adversário vazio:** O ataque causa **dano direto** à vida do rival igual ao poder do atacante (sem os +20 pontos, que só se ganham ao destruir uma carta).
* **Reroll:** Depois de lançados os dados, o atacante pode gastar **30 pontos** (`GameController.REROLL_COST`) para relançar o seu dado, e pode repetir enquanto tiver pontos.
* **Pontuação Final:** Soma da vida restante com os pontos acumulados (`Player.calculateFinalScore()`).
* **Pontuação Máxima:** No fim de cada partida, a pontuação final do vencedor é guardada no `scoreHistory` e no ficheiro `scores.csv` (ver [Ficheiro de pontuações](#ficheiro-de-pontuações)). A maior (`GameController.getMaxScore()`) aparece no menu, na configuração do duelo e no ecrã final, com o nome de quem a obteve.
* **Nomes:** Os dois jogadores não podem ter o mesmo nome (não se distinguem maiúsculas de minúsculas).

---

## Níveis de Dificuldade (`Difficulty`)

| Nível | Enum | Custo de Compra | Alteração de Modo (ATQ/DEF) | Permissão de Ataque |
| :--- | :--- | :---: | :--- | :--- |
| **Fácil** | `Difficulty.EASY` | **5 pts** | Livre, em qualquer turno | Todos os turnos (exceto o 1.º) |
| **Normal** | `Difficulty.NORMAL` | **10 pts** | Só depois de a carta passar 2 turnos do dono no campo, desde que entrou ou mudou de modo | Todos os turnos (exceto o 1.º) |
| **Difícil** | `Difficulty.HARD` | **15 pts** | Proibido: a carta fica no modo em que foi invocada | Apenas nos turnos pares do jogador |

---

## Cartas

| Heróis (`HeroCard`) | ATQ | DEF | Monstros (`MonsterCard`) | ATQ | DEF |
| :--- | :---: | :---: | :--- | :---: | :---: |
| Sir Daniel | 6 | 4 | Benji The Third | 7 | 3 |
| Abdelram | 5 | 5 | Herrawton | 6 | 4 |
| Fernarwen | 7 | 2 | Demon Lord Mint | 3 | 8 |
| Peritcho | 4 | 7 | Diognell | 5 | 3 |
| Sakalazaringoshe | 5 | 3 | John Skelly | 4 | 4 |

Cada carta tem uma descrição própria (atributo `description` da `Card`, definido no `Deck`):

| Herói | Descrição | Monstro | Descrição |
| :--- | :--- | :--- | :--- |
| Sir Daniel | Esqueceu a outra espada em casa | Benji The Third | O terceiro príncipe |
| Abdelram | O emissário divino | Herrawton | A espada fantasma |
| Fernarwen | Um tiro, uma morte | Demon Lord Mint | Cospe menta tóxica |
| Peritcho | O dealer real | Diognell | Vai aparecer no teu pesadelo |
| Sakalazaringoshe | O grande mago | John Skelly | Primo do John Pork |

Na interface gráfica, ao passar o rato por cima de uma carta aparece o texto de `getSpecialDescription()` com os valores de ATQ e DEF (e o modo, se a carta estiver no campo). Este método é abstrato na `Card` e cada subclasse implementa-o à sua maneira: `HeroCard` devolve "Herói ..." e `MonsterCard` devolve "Monstro ...".

As imagens das cartas estão em `src/main/resources/images/cards/`. O nome de cada ficheiro é o nome da carta em minúsculas, com `_` no lugar dos espaços, em `.jpg` ou `.png` (por exemplo, `Benji The Third` → `monsters/benji_the_third.jpg`).

---

## Exceções

O jogo usa exceções próprias, lançadas quando uma ação não é permitida:

| Exceção | Quando é lançada |
| :--- | :--- |
| `NotEnoughPointsException` | O jogador não tem pontos suficientes para comprar uma carta ou fazer reroll. |
| `InvalidActionException` | Ação contra as regras: comprar duas cartas ou invocar duas cartas no mesmo turno, baralho vazio, slot inválido ou ocupado, carta inexistente na mão, mudança de modo não permitida, ataque num turno sem ataque, carta que não pode atacar, reroll fora de um combate ou ação depois do fim do jogo. |

As exceções são lançadas pelo `Player` e pelo `GameController`. A interface apanha-as e mostra uma mensagem ao jogador, sem interromper o jogo.

---

## Estrutura do Projeto (MVC)

O projeto usa **Maven** (`pom.xml`), com **Java 21** e **JavaFX 21** (`javafx-controls`).

```text
ProjetoPOO/
├── pom.xml
├── README.md
├── docs/                         (JavaDoc gerado, abrir docs/index.html)
├── scores.csv                    (criado no fim da primeira partida, não vai para o Git)
└── src/main/
    ├── java/
    │   ├── model/
    │   │   ├── Card.java, HeroCard.java, MonsterCard.java
    │   │   ├── Deck.java, Dice.java, Player.java
    │   │   ├── Difficulty.java, Mode.java, Theme.java
    │   │   └── InvalidActionException.java, NotEnoughPointsException.java
    │   ├── controller/
    │   │   ├── GameController.java
    │   │   └── ScoreFileHandler.java (lê e grava o scores.csv)
    │   └── view/
    │       ├── Main.java             (ponto de entrada, abre a interface JavaFX)
    │       ├── ConsoleGame.java      (versão de consola, para testes)
    │       ├── FinalRollApp.java     (Application do JavaFX)
    │       ├── Navigator.java        (troca de ecrãs)
    │       ├── MainMenuView.java, DuelSetupView.java, DifficultiesView.java
    │       ├── HowToPlayView.java, BoardView.java, GameOverView.java
    │       └── UIComponents.java     (cartas, dado e animações)
    └── resources/
        ├── final-roll-battle.css     (estilos da interface)
        ├── fonts/                    (letra Cinzel, livre, licença OFL em Cinzel-OFL.txt)
        └── images/
            ├── backgrounds/          (fundos: menu, masmorra e mesa do tabuleiro)
            ├── ui/                   (molduras de pedra e metal dos botões e painéis)
            └── cards/
                ├── heroes/
                └── monsters/
```

A `view` só mostra o jogo e envia as ações do jogador ao `GameController`, que valida as regras e altera o `model`.

---

## Ficheiro de pontuações

As pontuações ficam guardadas no ficheiro **`scores.csv`**, na pasta do projeto (ao lado do `pom.xml`). O nome do ficheiro está na constante `GameController.SCORES_FILE`.

* É criado automaticamente no fim da primeira partida.
* Cada linha tem o nome do vencedor e a sua pontuação final, separados por vírgula (por exemplo `Fernando,142`).
* Ao abrir o jogo, o `GameController` lê o ficheiro através do `ScoreFileHandler` para saber a pontuação máxima.
* Para recomeçar a pontuação máxima basta apagar o ficheiro.
* Está no `.gitignore`, por isso não é enviado para o GitHub.

---

## Como Executar

### Requisitos

* **JDK 21**
* **Maven** (já vem incluído no IntelliJ IDEA). As bibliotecas do JavaFX são descarregadas pelo Maven, não é preciso instalar o JavaFX à parte.

### Interface gráfica (JavaFX)

1. Abrir a pasta `ProjetoPOO` no **IntelliJ IDEA** como projeto Maven e esperar que o Maven carregue as dependências do `pom.xml`.
2. Executar a classe `view.Main` (em `src/main/java/view/Main.java`), com o botão ▶ ao lado do método `main`.
3. No menu, carregar em **INICIAR**, escrever o nome de cada jogador, escolher o baralho e carregar em **ESCOLHER DIFICULDADE**.
4. Escolher a dificuldade (cada cartão mostra o que muda) e carregar em **COMEÇAR DUELO**.

Em alternativa, pelo Maven: no IntelliJ, abrir o painel **Maven** (View › Tool Windows › Maven) e executar **Plugins › javafx › javafx:run**. Num terminal com o Maven instalado, na pasta do projeto:

```bash
mvn javafx:run
```

### Versão de consola

1. Executar a classe `view.ConsoleGame` (em `src/main/java/view/ConsoleGame.java`).
2. Escrever o nome de cada jogador, escolher o baralho e a dificuldade e jogar pelo menu:
    * `1` comprar carta - `2` invocar carta no campo - `3` mudar o modo de uma carta - `4` atacar - `5` desistir - `0` terminar o turno.
3. Depois de lançados os dados de um ataque, o jogo pergunta se queres fazer reroll (se tiveres pontos suficientes).
4. No fim de cada partida aparecem o vencedor, a sua pontuação e a pontuação máxima.
