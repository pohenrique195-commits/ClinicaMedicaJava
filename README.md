# Policlínica - JavaFX + ORMLite + SQLite

Java 17+ e JavaFX, sem FXML e sem `.css` externo.
Toda a estilização está em código (`util/UiStyles.java`, via `.setStyle(...)`).
Os dados ficam no SQLite (`clinica.db`, criado na pasta onde o app roda) por meio do ORMLite.

## Executar

**Maven** (baixa o JavaFX sozinho):

    mvn javafx:run

A classe de entrada é `br.uece.clinica.Main`. Testes: `mvn test`.

## Primeiro acesso

O banco começa vazio. Na tela de login:

- **Paciente**: "Primeiro acesso? Cadastrar paciente" (nome, nascimento, CPF, senha e plano). Entra com CPF e senha.
- **Médico**: aba "Médico" e "Cadastrar médico" (nome, CRM no formato `CRM/CE 00000`, especialidade, valor-base, planos e senha). Entra com CRM e senha.

## Estrutura

Tudo fica em `br.uece.clinica`:

- `Main` - ponto de entrada; abre `ui.ClinicaApp`, que abre o banco (`Clinica.comBanco()`) e a janela 1180x760 (mínimo 1024x680).
- `ui` - telas (`Navegador`, `Shell` com sidebar de 220px, uma classe por tela). Todas usam `Navegador.clinica()`.
- `util` - `UiStyles` (design system), `Formato`, `Dialogos`, `Catalogo` (planos, especialidades e textos) e `Marca` (nome da clínica).
- `model` / `repository` / `service` - entidades ORMLite, acesso ao banco e regras de negócio.