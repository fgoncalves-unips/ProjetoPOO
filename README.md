# Final Roll: Battle

**Final Roll: Battle** é um jogo de cartas tático por turnos para 2 jogadores (1 contra 1 local no mesmo teclado), desenvolvido em **Java** e **JavaFX**, que combina gestão de campo e modos de combate com o lançamento de um dado de 6 faces (`valor × dado`).

Projeto desenvolvido no âmbito da unidade curricular de **Programação Orientada a Objetos** — Escola Superior de Tecnologia de Setúbal (IPS).

---

## Equipa de Desenvolvimento

* **Daniel Soares**
* **Fernando Gonçalves**
* **Sakala Simão**

---

## Como Funciona o Jogo

* **Objetivo:** Cada jogador começa com **100 pontos de vida (LP)**. Vence quem reduzir a vida do adversário a `0` primeiro.
* **Baralhos Temáticos:** Os jogadores escolhem entre o baralho de **Heróis** (`Theme.HEROES`) ou de **Monstros** (`Theme.MONSTERS`).
* **Estrutura do Turno:**
    1. **Início do turno:** O jogador recebe **+5 pontos** (`Player.POINTS_PER_TURN`).
    2. **Compra de carta:** Pode comprar 1 carta do baralho por turno, pagando o custo definido pela dificuldade (`5`, `10` ou `15` pontos).
    3. **Invocação:** Pode colocar cartas da mão nos **3 slots do campo** (`Player.FIELD_SLOTS`) em modo **Ataque** (`Mode.ATTACK`) ou **Defesa** (`Mode.DEFENSE`).
    4. **Combate:** Apenas cartas em modo **Ataque** podem atacar. Cada lado lança um dado de 6 faces e calcula-se:
       $$\text{Poder} = \text{Valor Atual (ATQ ou DEF)} \times \text{Dado (1 a 6)}$$
* **Resolução dos Duelos:**
    * **Atacante > Defensor:** O defensor é destruído. Se estava em **Ataque**, o dono perde vida igual ao seu valor; se estava em **Defesa**, não perde vida. O atacante ganha **+20 pontos**.
    * **Defensor > Atacante:** A carta atacante é destruída e o dono perde vida igual ao seu valor.
    * **Empate:** Ambas as cartas são destruídas.
    * **Campo adversário vazio:** O ataque causa **dano direto** aos LP do rival igual ao poder do atacante.
* **Reroll:** Com **30 pontos** ou mais, o jogador pode gastar 30 pontos para relançar o dado.
* **Pontuação Final:** Calculada através da soma entre a vida restante e os pontos acumulados (`calculateFinalScore()`).

---

## Níveis de Dificuldade (`Difficulty`)

| Nível | Enum | Custo de Compra | Alteração de Modo (ATQ/DEF) | Permissão de Ataque |
| :--- | :--- | :---: | :--- | :--- |
| **Fácil** | `Difficulty.EASY` | **5 pts** | Livre, em qualquer turno | Todos os turnos (exceto o 1.º) |
| **Normal** | `Difficulty.NORMAL` | **10 pts** | Apenas a cada 2 turnos da carta | Todos os turnos (exceto o 1.º) |
| **Difícil** | `Difficulty.HARD` | **15 pts** | Proibido alterar após jogar | Apenas nos turnos pares do jogador |[cite: 64, 71]


---

## Estrutura Sugerida do Projeto

```text
final-roll-battle/
├── src/
│   └── main/
│       ├── java/
│       │   ├── model/
│       │   │   ├── Card.java
│       │   │   ├── HeroCard.java
│       │   │   ├── MonsterCard.java
│       │   │   ├── Deck.java
│       │   │   ├── Dice.java
│       │   │   ├── Difficulty.java
│       │   │   ├── Mode.java
│       │   │   ├── Player.java
│       │   │   └── Theme.java
│       │   ├── controller/
│       │   │   └── PartidaController.java
│       │   └── view/
│       │       └── ... (ecrãs JavaFX)
│       └── resources/
│           └── final-roll-battle.css
└── README.md