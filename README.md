# 📦 batchstudy

Projeto de estudo com **Spring Batch** para importação de dados via arquivo CSV para um banco PostgreSQL.

---

## 🚀 Tecnologias

- Java 21
- Spring Boot 4.x
- Spring Batch 5.x
- Spring Data JPA
- PostgreSQL
- Maven

---

## 📋 O que o projeto faz

Ao ser executado, o job realiza as seguintes etapas em sequência:

```
importacaoJob
  ├── Step 1: lerTransacoesStep    → lê o arquivo dados.csv e persiste os registros no banco
  └── Step 2: moverArquivosStep   → move os CSVs processados para a pasta imported-files/
                                    renomeando com data e hora (ex: dados_20250501_143022.csv)
```

---

## 🗂️ Estrutura esperada de pastas

```
batchstudy/
├── files/                  ← coloque os arquivos .csv aqui antes de rodar
├── imported-files/         ← criada automaticamente após a execução
├── src/
└── pom.xml
```

---

## 📄 Formato do CSV

O arquivo `dados.csv` deve seguir o formato abaixo, com `;` como delimitador:

```
cpf;cliente;nascimento;evento;data;tipoIngresso;valor
123.456.789-00;João Silva;1990-05-01;Show de Rock;2025-04-15;INTEIRA;150.00
```

Linhas iniciadas com `--` são ignoradas (comentários).

---

## ⚙️ Configuração


### Banco de dados

Certifique-se de ter o PostgreSQL rodando e o banco criado:

```sql
CREATE DATABASE codetickets_db;
```

As tabelas de metadados do Spring Batch são criadas automaticamente pelo `initialize-schema: always`.

---

## ▶️ Como executar

### Via endpoint REST

Suba a aplicação e dispare o job com uma requisição POST:

```bash
curl -X POST http://localhost:8080/batch/importar
```

### Via linha de comando

```bash
./mvnw spring-boot:run
```

---
