<h1 align="center">🥬 HortiControle: API</h1>

<p align="center">Backend do sistema de gestão para uma empresa de hortifrúti.</p>

<p align="center">
  <img alt="Java 17" src="https://img.shields.io/badge/Java-17-orange">
  <img alt="Spring Boot 3.3" src="https://img.shields.io/badge/Spring%20Boot-3.3-6DB33F">
  <img alt="PostgreSQL" src="https://img.shields.io/badge/PostgreSQL-banco-336791">
</p>

## 📖 Sobre o projeto

O HortiControle substitui controles manuais de uma empresa de hortifrúti por um sistema web: da compra de insumos à produção de bandejas, às vendas e ao faturamento do mês.

Ele foi o meu estágio obrigatório em Engenharia de Software na UniFil, em 2024. Este repositório é a API. As telas ficam no [horti-angular](https://github.com/el1ziane/horti-angular), e eu conto mais sobre o projeto [no meu blog](https://el1ziane.github.io/blog/hortiControle).

## ✨ Funcionalidades

- 🔐 Login com token JWT e recuperação de senha por e-mail
- 📦 Cadastro de produtos e fornecedores, com validação de CNPJ
- 🏭 Registro de produção, que atualiza o estoque automaticamente
- 📊 Estimativa de quantas bandejas dá para produzir, por peso ou por caixas
- 🛒 Controle de vendas, compras e despesas, com status de pagamento
- 📈 Faturamento mensal por produto

## 🛠️ Tecnologias

| Tecnologia | Para que serve aqui |
| --- | --- |
| Java 17 e Spring Boot 3.3 | Base da API |
| Spring Data JPA | Conversa com o banco sem SQL repetitivo |
| PostgreSQL | Guarda os dados |
| Spring Security e JJWT | Criptografia das senhas e tokens de login |
| Spring Mail | E-mail de recuperação de senha |
| H2 | Banco em memória usado só nos testes |

## 🚀 Como rodar

Você precisa do **Java 17 ou mais novo** e do **PostgreSQL**. O Maven já vem no projeto.

**1. Baixe o código**

```bash
git clone https://github.com/el1ziane/horti-spring.git
cd horti-spring
```

**2. Crie o banco**

```bash
createdb -U postgres horti
```

As tabelas são criadas sozinhas na primeira execução.

**3. Configure as senhas**

```bash
cp .env.example .env
```

Abra o `.env` e preencha os valores. Ele fica só na sua máquina: o Git o ignora.

| Variável | Obrigatória? | O que é |
| --- | --- | --- |
| `DB_PASSWORD` | Sim | Senha do PostgreSQL |
| `JWT_SECRET` | Sim | Chave que assina os tokens. Gere com `openssl rand -base64 32` |
| `ADMIN_EMAIL` e `ADMIN_PASSWORD` | Na primeira vez | Criam o primeiro usuário, se o banco não tiver nenhum |
| `DB_URL` e `DB_USERNAME` | Não | Só se o seu banco não for o `horti` local com o usuário `postgres` |
| `MAIL_USERNAME` e `MAIL_PASSWORD` | Não | Conta do Gmail que envia a recuperação de senha. Use uma [senha de app](https://support.google.com/accounts/answer/185833) |

**4. Inicie a API**

```bash
sh mvnw spring-boot:run
```

No Windows, use `mvnw.cmd spring-boot:run`. A API responde em `http://localhost:8080`.

## 🧪 Testes

```bash
sh mvnw test
```

Os testes conferem se a aplicação inicia e se a API recusa quem não fez login. Eles usam um banco em memória, então não precisam do PostgreSQL nem do `.env`.

## 🔗 Rotas principais

| Rota | O que faz |
| --- | --- |
| `/api/auth` | Login, conta do usuário e senhas |
| `/api/produto` | Produtos |
| `/api/fornecedores` | Fornecedores |
| `/api/producao` | Produção |
| `/api/estoque` | Estoque |
| `/api/estimativa` | Estimativas de produção |
| `/api/vendas` | Vendas |
| `/api/compras` | Compras |
| `/api/despesa` | Despesas |
| `/api/faturamento/mes/{mesAno}` | Faturamento do mês |

Só o login e a recuperação de senha são abertos. As outras rotas exigem o token que o login devolve, no cabeçalho `Authorization: Bearer <token>`. Sem ele, a resposta é `401`.

## 📁 Organização do código

```text
src/main/java/com/projeto
├── controller   # recebe as requisições
├── service      # regras de negócio
├── repository   # acesso ao banco
├── model        # tabelas
├── dto          # dados que entram e saem da API
├── enums        # valores fixos, como os status
└── exception    # erros do sistema
```

## 🗺️ Próximos passos

- [ ] Escrever testes para as regras de negócio

## 👩‍💻 Autora

Feito por **Eliziane** · [GitHub](https://github.com/el1ziane) · [Blog](https://el1ziane.github.io/blog/)
