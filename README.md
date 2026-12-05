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

* **Objetivo:** Cada jogador começa com **100 pontos de vida** (`Player.STARTING_LIFE`). Vence quem reduzir a vida do adversário a `0` primeiro.
* **Baralhos Temáticos:** Os jogadores escolhem entre o baralho de **Heróis** (`Theme.HEROES`) ou de **Monstros** (`Theme.MONSTERS`), cada um com 5 cartas baralhadas. Cada jogador começa com **2 cartas na mão** (`GameController.STARTING_HAND`).
* **Estrutura do Turno:**
    1. **Início do turno:** O jogador recebe **+5 pontos** (`Player.POINTS_PER_TURN`).
    2. **Compra de carta:** Pode comprar 1 carta do baralho por turno, pagando o custo definido pela dificuldade (`5`, `10` ou `15` pontos).
    3. **Invocação:** Pode invocar **1 carta por turno** da mão para um dos **3 slots do campo** (`Player.FIELD_SLOTS`), em modo **Ataque** (`Mode.ATTACK`) ou **Defesa** (`Mode.DEFENSE`).
    4. **Combate:** Apenas cartas em modo **Ataque** podem atacar, cada uma uma vez por turno. Nenhum jogador ataca no seu **1.º turno**. Cada lado lança um dado de 6 faces (`Dice`) e calcula-se:
       $$\text{Poder} = \text{Valor Atual (ATQ ou DEF)} \times \text{Dado (1 a 6)}$$
* **Resolução dos Duelos:**
    * **Atacante > Defensor:** O defensor é destruído. Se estava em **Ataque**, o dono perde vida igual ao seu valor; se estava em **Defesa**, não perde vida. O atacante ganha **+20 pontos**.
    * **Defensor > Atacante:** A carta atacante é destruída e o dono perde vida igual ao seu valor.
    * **Empate:** Ambas as cartas são destruídas.
    * **Campo adversário vazio:** O ataque causa **dano direto** à vida do rival igual ao poder do atacante (sem os +20 pontos, que só se ganham ao destruir uma carta).
* **Reroll:** Depois de lançados os dados, o atacante pode gastar **30 pontos** para relançar o seu dado.
* **Pontuação Final:** Soma da vida restante com os pontos acumulados (`Player.calculateFinalScore()`).
* **Pontuação Máxima:** No fim de cada partida, a pontuação final do vencedor é guardada no `scoreHistory`. A maior (`GameController.getMaxScore()`) aparece no menu, na configuração do duelo e no ecrã final, com o nome de quem a obteve.

---

## Níveis de Dificuldade (`Difficulty`)

| Nível | Enum | Custo de Compra | Alteração de Modo (ATQ/DEF) | Permissão de Ataque |
| :--- | :--- | :---: | :--- | :--- |
| **Fácil** | `Difficulty.EASY` | **5 pts** | Livre, em qualquer turno | Todos os turnos (exceto o 1.º) |
| **Normal** | `Difficulty.NORMAL` | **10 pts** | Apenas a cada 2 turnos da carta | Todos os turnos (exceto o 1.º) |
| **Difícil** | `Difficulty.HARD` | **15 pts** | Proibido alterar após jogar | Apenas nos turnos pares do jogador |

---

## Cartas

| Heróis (`HeroCard`) | ATQ | DEF | Monstros (`MonsterCard`) | ATQ | DEF |
| :--- | :---: | :---: | :--- | :---: | :---: |
| Sir Daniel | 6 | 4 | Benji The Third | 7 | 3 |
| Abdelram | 5 | 5 | Herrawton | 6 | 4 |
| Fernarwen | 7 | 2 | Demon Lord Mint | 3 | 8 |
| Peritcho | 4 | 7 | Diognell | 5 | 3 |
| Sakalazaringoshe | 5 | 3 | John Skelly | 4 | 4 |

As imagens das cartas estão em `src/images/cards/`. O nome de cada ficheiro é o nome da carta em minúsculas, com `_` no lugar dos espaços (por exemplo, `Benji The Third` → `monsters/benji_the_third.jpg`).

---

## Exceções

O jogo usa exceções próprias, lançadas pela classe `Player` quando uma ação não é permitida:

| Exceção | Quando é lançada |
| :--- | :--- |
| `NotEnoughPointsException` | O jogador não tem pontos suficientes para comprar uma carta ou fazer reroll. |
| `InvalidActionException` | Ação contra as regras: comprar duas cartas no mesmo turno, baralho vazio, slot inválido ou ocupado, carta inexistente na mão. |

---

## Estrutura do Projeto (MVC)

```text
ProjetoPOO/
├── src/
│   ├── Main.java                 (abre a interface JavaFX)
│   ├── ConsoleGame.java          (versão de consola, para testes)
│   ├── model/
│   │   ├── Card.java, HeroCard.java, MonsterCard.java
│   │   ├── Deck.java, Dice.java, Player.java
│   │   ├── Difficulty.java, Mode.java, Theme.java
│   │   └── InvalidActionException.java, NotEnoughPointsException.java
│   ├── controller/
│   │   └── GameController.java
│   ├── view/
│   │   ├── FinalRollApp.java     (Application do JavaFX)
│   │   ├── Navigator.java        (troca de ecrãs)
│   │   ├── MainMenuView.java, DuelSetupView.java, DifficultiesView.java
│   │   ├── HowToPlayView.java, BoardView.java, GameOverView.java
│   │   ├── UIComponents.java     (cartas, dado e animações)
│   │   └── final-roll-battle.css
│   └── images/
│       └── cards/
│           ├── heroes/
│           └── monsters/
└── README.md
```

A `view` só mostra o jogo e envia as ações do jogador ao `GameController`, que valida as regras e altera o `model`.

---

## Estado do Desenvolvimento

- [x] Modelo (`model`) completo, conforme o diagrama UML
- [x] Exceções próprias (`InvalidActionException`, `NotEnoughPointsException`)
- [x] Imagens das cartas
- [x] `GameController` (turnos, combate, reroll e pontuação máxima)
- [x] Versão do jogo na consola para testes (`ConsoleGame`)
- [ ] Interface gráfica em JavaFX (`view`)
- [ ] JavaDoc gerado

---

## Como Executar

### Versão de consola

1. Abrir a pasta `ProjetoPOO` no **IntelliJ IDEA** com o **JDK 21**.
2. Executar a classe `ConsoleGame` (em `src/`).
3. Escrever o nome de cada jogador, escolher o baralho e a dificuldade e jogar pelo menu:
    * `1` comprar carta · `2` jogar carta no campo · `3` mudar o modo de uma carta · `4` reroll · `0` terminar o turno e combater.
4. No fim de cada partida aparecem o vencedor, as pontuações e a pontuação máxima.

### Versão gráfica (JavaFX)

1. Descarregar o **JavaFX SDK 21** (https://gluonhq.com/products/javafx/) e descompactá-lo fora da pasta do projeto.
2. No IntelliJ, adicionar a pasta `lib` do SDK como biblioteca (*File > Project Structure > Libraries > + > Java*).
3. Em *Run > Edit Configurations*, na configuração da `Main`, acrescentar às *VM options*:
   `--module-path "<caminho-do-sdk>/lib" --add-modules javafx.controls`
4. Executar a classe `Main`.
