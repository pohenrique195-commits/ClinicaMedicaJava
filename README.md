# Clínica [NOME] — JavaFX puro

Java 17+ e JavaFX, sem FXML, sem `.css` externo e sem bibliotecas de terceiros.
Toda a estilização está em código (`util/UiStyles.java`, via `.setStyle(...)`).

## Executar

**Maven** (baixa o JavaFX sozinho):

    mvn javafx:run

**Sem Maven** (com o SDK do JavaFX em `$PATH_TO_FX`, a pasta `lib` do SDK):

    javac -encoding UTF-8 --module-path $PATH_TO_FX --add-modules javafx.controls -d out $(find src -name "*.java")
    java --module-path $PATH_TO_FX --add-modules javafx.controls -cp out Main

No IDE: rode a classe `Main` com `--module-path <SDK>/lib --add-modules javafx.controls`.

## Usuários de demonstração (senha `123`)

| Perfil   | Usuários                              |
|----------|---------------------------------------|
| Paciente | `ana` (Standard), `paulo`, `lia`, `bruno` |
| Médico   | `helena`, `marcos`, `rita`, `caio`    |

## Como testar os 4 estados de "Meu plano"
Entre como `ana`, abra **Meus dados** e troque o plano (Não tenho plano / Standard / Essencial / Premium),
ou use os botões **Contratar** na tela "Meu plano".

## Testar lista de espera
1. Entre como `bruno`, em **Médicos** escolha Dra. Helena Prado e a data `20/11/2026` (lotada, 3 de 3) → **Entrar na lista de espera**.
2. Saia, entre como `helena` e, na **Agenda do dia** (20/11), selecione Paulo Reis → **Cancelar consulta**.
3. Entre novamente como `bruno`: há uma notificação de promoção e a consulta aparece em **Consultas e contas**.

## Estrutura
- `model/` — entidades e regras (`Clinica` é o repositório em memória com os dados fictícios)
- `view/` — telas (`Navegador`, `Shell` com sidebar de 220px, uma classe por tela)
- `util/` — `UiStyles` (design system), `Formato`, `Dialogos`
- `Main.java` — janela 1180×760, mínimo 1024×680

A data "de hoje" é fixa em 18/11/2026 (`Clinica.HOJE`) para que o mês de referência seja novembro/2026, como no design.
Para trocar o nome da clínica, altere `Clinica.NOME`.
