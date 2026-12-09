# Sistema Web de Gestão Financeira Pessoal

Projeto acadêmico da disciplina de Desenvolvimento de Aplicações Web I (DAW I) do IFTM, desenvolvido em dupla por Lucas Emmanuel e Rafaella Nunes.

O sistema permite que cada usuário registre receitas e despesas em suas contas, classifique os lançamentos por categoria, defina orçamentos de gasto e gere um relatório mensal em PDF.

## Situação atual

- **Etapa 1** (tema e diagrama de classes simplificado): apresentada ao professor.
- **Etapa 2** (classes do modelo): entregue.
- **Etapa 3** (mapeamento objeto-relacional com JPA): entregue.
- **Etapa 4** (CRUD de `Category` e migrações com Flyway): entregue.
- **Etapa 5** (lógica de negócio: contas, lançamentos, orçamentos e painel): entregue.
- **Etapa 6** (segurança, cadastro de usuários e HTTPS): entregue.
- **Etapa 7** (relatório PDF com sub-relatório): entregue.
- **Etapa 8** (apresentação do sistema funcionando): 11/12/2026.

## Modelo de domínio

![Diagrama de classes simplificado](docs/diagrama-classes/diagrama-classes-final.png)

O código é escrito em inglês. Os nomes do diagrama correspondem às classes assim: Usuário = `User`, Conta = `Account`, Lançamento = `Transaction`, Categoria = `Category` e Orçamento = `Budget`.

É um diagrama de classes: cada seta indica que a classe de origem tem um atributo do tipo da classe de destino.

- `Account` tem um `User`
- `Budget` tem um `User` e uma `Category`
- `Transaction` tem uma `Account` e uma `Category`

O `User` tem o papel `USER` ou `ADMIN`. As categorias são cadastradas pelo ADMIN, e esse é o CRUD independente que o enunciado pede.

## Tecnologias

Java, Spring Boot, JPA/Hibernate, Spring Data, Flyway, Thymeleaf, htmx, Tailwind CSS e Spring Security com HTTPS.

## Como rodar localmente

Requisitos: JDK 25 e Docker.

### 1. Banco de dados

O PostgreSQL roda em um container Docker montado com o Dockerfile da apostila "Docker, PostgreSQL e pgAdmin" do professor. Com o container rodando, crie o usuário e o banco da aplicação:

```bash
docker exec -it <nome-do-container> psql -U postgres -d postgres
```

```sql
CREATE USER appspring WITH PASSWORD '12345';  -- só se ainda não existir
CREATE DATABASE financialdb OWNER appspring;
\q
```

A conexão fica em `financialmanagement/src/main/resources/application-dev.properties`.

### 2. Aplicação

Rode pela IDE (Run no IntelliJ ou Spring Boot Dashboard no VS Code) ou pelo terminal:

```bash
cd financialmanagement
./mvnw spring-boot:run
```

Acesse https://localhost:8443. O certificado HTTPS é autoassinado, então o navegador mostra um aviso de conexão não segura: clique em "Avançado" e continue. As tabelas são criadas pelas migrações do Flyway (`financialmanagement/src/main/resources/db/migration`) quando a aplicação sobe.

Se o banco `financialdb` já tinha tabelas criadas pelo Hibernate (até a Etapa 3), o Flyway não roda as migrações. Nesse caso, recrie o banco pelo usuário `postgres`:

```sql
DROP DATABASE financialdb WITH (FORCE);
CREATE DATABASE financialdb OWNER appspring;
```

### 3. Login

A migração `V07` cria dois usuários. O login é pelo e-mail:

| E-mail | Senha | Papel |
|---|---|---|
| `admin@teste.com` | `Admin123@` | ADMIN |
| `usuario@teste.com` | `Usuario123@` | USER |

As senhas ficam no banco como hash Argon2. Cada usuário só vê as próprias contas, lançamentos e orçamentos.

| Ação | USER | ADMIN |
|---|:---:|:---:|
| Painel, contas, lançamentos e orçamentos | Sim | Sim |
| Relatório mensal em PDF (só dos próprios dados) | Sim | Sim |
| CRUD de categorias | Não | Sim |
| Cadastrar, pesquisar, desativar e reativar usuários | Não | Sim |

A página inicial é o **Painel**, com as receitas, as despesas e o resultado do mês, o saldo das contas e a situação dos orçamentos. O menu lateral tem:

- **Conta**: cadastro, pesquisa, alteração e remoção de contas, com o saldo atual (saldo inicial + receitas − despesas).
- **Lançamento**: receitas e despesas, com pesquisa por mês, ano e conta.
- **Orçamento**: limite de gasto por categoria, mês e ano, com o gasto e a situação (dentro do limite, perto do limite a partir de 80% ou estourado acima de 100%).
- **Categoria** (só ADMIN): cadastro, pesquisa, alteração e remoção de categorias.
- **Usuário** (só ADMIN): cadastro com nome, e-mail, senha e papel; pesquisa por nome, e-mail e papel; desativar e reativar. Um usuário desativado não consegue entrar, e o ADMIN não pode desativar a si mesmo.
- **Relatório → Mensal**: relatório em PDF das receitas e despesas do mês por categoria, com os lançamentos de cada categoria em um sub-relatório. Cada usuário gera só o próprio relatório.

Os relatórios foram feitos no Jaspersoft Studio 7.0.8. Os arquivos de desenho (`.jrxml`) e os compilados (`.jasper`) ficam em `financialmanagement/src/main/resources/reports`.

### 4. Consultar o banco (opcional)

No DBeaver ou no pgAdmin, crie uma conexão PostgreSQL com host `localhost`, porta `5432`, banco `financialdb`, usuário `appspring` e senha `12345`.

## Documentação

| Documento | Descrição |
|---|---|
| [Enunciado do trabalho](docs/enunciado-trabalho-final-daw1.pdf) | PDF enviado pelo professor com os requisitos e as etapas |
| [Proposta do projeto](docs/proposta-do-projeto.md) | Tema, diagrama, como vamos atender cada requisito, tipos de usuário e lógica de negócio |
| [Diagrama de classes](docs/diagrama-classes/diagrama-classes.excalidraw) | Diagrama simplificado da Etapa 1: rascunho no papel, Versão 01 e Versão 02 (final) |
| [Diagrama de implementação](docs/diagrama-classes/diagrama-classes-implementacao.excalidraw) | Classes em inglês com atributos e tipos, usado na Etapa 2 |

Os arquivos `.excalidraw` podem ser abertos em [excalidraw.com](https://excalidraw.com/), pela opção **Abrir**.

## Etapas do trabalho

1. Tema, dupla e diagrama de classes simplificado.
2. Implementação das classes do modelo.
3. Mapeamento objeto-relacional (JPA).
4. CRUD completo de `Category`.
5. Lógica de negócio: lançamentos, saldo e orçamento.
6. Segurança, cadastro de usuários e HTTPS.
7. Relatório PDF com sub-relatório.
8. Apresentação do sistema funcionando.

## Estrutura do repositório

```text
.
├── docs/
│   ├── enunciado-trabalho-final-daw1.pdf
│   ├── proposta-do-projeto.md
│   └── diagrama-classes/
│       ├── diagrama-classes.excalidraw
│       ├── diagrama-classes-implementacao.excalidraw
│       ├── diagrama-classes-final.png
│       └── diagrama-classes-evolucao.png
├── financialmanagement/        # aplicação Spring Boot (Maven)
├── LICENSE
└── README.md
```

Nos arquivos de documentação, os nomes usam letras minúsculas, palavras separadas por hífen e nenhum espaço ou acento.
