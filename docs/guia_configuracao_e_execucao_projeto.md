# Guia de configuração e execução do projeto

Este guia reúne todas as etapas necessárias para configurar o ambiente, criar o banco de dados no PostgreSQL, definir as variáveis de conexão de forma segura e executar o sistema de gerenciamento de estúdio de gravação musical.

## 1. Pré-requisitos

Antes de começar, verifique se as seguintes ferramentas estão instaladas na máquina:

* **Java JDK 17 ou superior** (verifique no terminal com `javac -version`).
* **PostgreSQL 15 ou superior** (com o **pgAdmin 4** incluso na instalação; Verifique com `sql --version`).
* **Apache Maven** (opcional se você for executar diretamente pelo VS Code com o pacote de extensões para Java).
* **VS Code** com a extensão `Extension Pack for Java` instalada.
* **Git** (para clonar o repositório e controlar versões).

## 2. Obter o código do projeto

1. Clone o repositório.
2. Evite manter o projeto dentro de pastas sincronizadas em tempo real (como o OneDrive), pois a sincronização pode travar arquivos dentro da pasta `target/` durante a compilação do Maven. Se possível, use uma pasta local curta, como `C:\projetos\Projeto_de_Banco_de_Dados_2026.2-`.
3. Confirme que os arquivos principais estão nos locais corretos:
   * `pom.xml` na raiz do projeto;
   * `Main.java` em `src/main/java/br/unb/estudio/Main.java`;
   * arquivos da interface (`index.html`, `artistas.html`, `equipamentos.html`, `agendamentos.html`, `css/` e `js/`) em `src/main/resources/public/`;
   * scripts SQL em `database/`.

## 3. Configurar o PostgreSQL

### 3.1 Confirmar se o serviço está ativo (Windows)

1. Pressione `Win + R`, digite `services.msc` e pressione Enter.
2. Localize o serviço do PostgreSQL na lista (por exemplo, `postgresql-x64-16` ou a versão instalada).
3. Verifique se o status aparece como em execução. Caso esteja parado, clique com o botão direito sobre o serviço e selecione iniciar.

### 3.2 Criar o banco de dados pelo pgAdmin 4

1. Abra o **pgAdmin 4** pelo menu iniciar.
2. Se for o primeiro acesso, defina uma senha mestra local para o aplicativo.
3. No painel esquerdo, expanda o servidor PostgreSQL instalado e informe a senha do usuário administrativo definida durante a instalação.
4. Clique com o botão direito em `Databases`, escolha criar banco de dados e digite exatamente:

```text
estudio_musical
```

5. Salve a criação do banco.

> **No Linux (alternativa via terminal `psql`):**
>
> ```bash
> psql -h localhost -U postgres -c "CREATE DATABASE estudio_musical;"
> ```

### 3.3 Executar os scripts SQL na ordem correta

1. No painel esquerdo do pgAdmin, clique sobre o banco `estudio_musical`.
2. Abra a ferramenta de consulta (`Query Tool`) vinculada exatamente a esse banco.
3. Abra e execute os três arquivos da pasta `database/`, pressionando `F5` em cada um, rigorosamente nesta ordem:
   1. `database/01_schema.sql` (cria as 14 tabelas, chaves automáticas, restrições e coluna binária).
   2. `database/02_views_procs_triggers.sql` (cria a view `vw_agenda_sessoes`, a procedure `sp_cadastrar_artista` e o trigger `trg_validar_conflito_sessao`).
   3. `database/03_seed.sql` (insere os registros iniciais e sincroniza as sequências automáticas).
4. Confirme na aba de mensagens que cada script retornou sucesso sem erros.

> **Alternativa pelo terminal (`psql`):** na pasta raiz do projeto, execute:
>
> ```powershell
> psql -U SEU_USUARIO -c "CREATE DATABASE estudio_musical;"
> psql -U SEU_USUARIO -d estudio_musical -f database/01_schema.sql
> psql -U SEU_USUARIO -d estudio_musical -f database/02_views_procs_triggers.sql
> psql -U SEU_USUARIO -d estudio_musical -f database/03_seed.sql
> ```

> **No Linux (via terminal `psql` com `-h localhost` para autenticação por senha):** na pasta raiz do projeto, execute:
>
> ```bash
> psql -h localhost -U postgres -d estudio_musical -f database/01_schema.sql
> psql -h localhost -U postgres -d estudio_musical -f database/02_views_procs_triggers.sql
> psql -h localhost -U postgres -d estudio_musical -f database/03_seed.sql
> ```

### 3.4 Validar a criação do banco

Ainda na ferramenta de consulta do banco `estudio_musical`, execute o comando abaixo para confirmar que a view e as tabelas principais estão corretas:

```sql
SELECT * FROM vw_agenda_sessoes LIMIT 5;

SELECT 'PESSOA' AS tabela, COUNT(*) FROM PESSOA
UNION ALL SELECT 'EQUIPAMENTO', COUNT(*) FROM EQUIPAMENTO
UNION ALL SELECT 'AGENDAMENTO', COUNT(*) FROM AGENDAMENTO
UNION ALL SELECT 'SESSAO', COUNT(*) FROM SESSAO
UNION ALL SELECT 'PAGAMENTO', COUNT(*) FROM PAGAMENTO;
```

Verifique se a view retorna as colunas esperadas (incluindo `valor_total`) e se as tabelas principais possuem 10 ou mais registros.

> **No Linux (via terminal `psql`):** abra uma sessão interativa com `psql -h localhost -U postgres -d estudio_musical` e cole os comandos SQL acima.

## 4. Configurar as credenciais sem expor senhas no código

O projeto não armazena usuário, senha ou endereço do banco dentro do código Java. A classe `ConnectionFactory` lê essas informações exclusivamente de variáveis de ambiente do sistema operacional ou de um arquivo `.env` local.

### Opção A: usar um arquivo `.env` local (mais prático)

1. Na pasta raiz do projeto (no mesmo nível do `pom.xml`), faça uma cópia do arquivo `.env.example` e renomeie a cópia para `.env`.
2. Preencha o `.env` com os dados do seu PostgreSQL local:

```env
DB_URL=jdbc:postgresql://localhost:5432/estudio_musical
DB_USER=SEU_USUARIO
DB_PASS=SUA_SENHA
DB_USE_PGPASS=false
```

3. Certifique-se de que o `.gitignore` contém a entrada `.env` e confirme com `git status` que esse arquivo não aparece para commit.

### Opção B: usar variáveis de ambiente no terminal

No PowerShell, antes de iniciar a aplicação, defina as variáveis apenas para a sessão atual:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/estudio_musical"
$env:DB_USER="SEU_USUARIO"
$env:DB_PASS="SUA_SENHA"
```

No Linux (Bash/Zsh), antes de iniciar a aplicação, defina as variáveis apenas para a sessão atual:

```bash
export DB_URL="jdbc:postgresql://localhost:5432/estudio_musical"
export DB_USER="SEU_USUARIO"
export DB_PASS="SUA_SENHA"
```

### Opção C: usar autenticação nativa via `pgpass.conf`

Se preferir não escrever a senha no `.env` nem no terminal:

1. Crie o arquivo `%APPDATA%\postgresql\pgpass.conf` (Windows) ou `~/.pgpass` com permissão `600` (Linux/macOS) contendo:

```text
localhost:5432:estudio_musical:SEU_USUARIO:SUA_SENHA
```

2. Defina `DB_URL`, `DB_USER` e `DB_USE_PGPASS=true` no `.env` ou nas variáveis de ambiente, deixando `DB_PASS` sem preenchimento.

## 5. Instalar o Maven (caso queira rodar pelo terminal)

Se o comando `mvn -version` não for reconhecido no Windows:

1. Instale pelo PowerShell com:

```powershell
winget install Apache.Maven
```

2. Feche e reabra o VS Code para carregar a nova variável `PATH`.
3. Caso prefira instalar manualmente, extraia o arquivo binário do Maven em uma pasta local (como `C:\tools\apache-maven-3.9.9`) e adicione a subpasta `bin` à variável de ambiente `Path` do sistema.

Se o comando `mvn -version` não for reconhecido no Linux:

```bash
#Ubuntu / Debian
sudo apt update && sudo apt install -y maven

#Fedora
sudo dnf install -y maven

#Arch Linux
sudo pacman -S maven
```

> Se não quiser instalar o Maven no sistema, basta abrir a pasta raiz do projeto no VS Code com o `Extension Pack for Java` instalado; a extensão baixa as dependências do `pom.xml` automaticamente.

## 6. Compilar e executar o projeto

### Pelo terminal com Maven

Na pasta raiz `estudio-musical-bd`, execute:

```powershell
mvn clean compile
mvn exec:java "-Dexec.mainClass=br.unb.estudio.Main"
```

### Pelo VS Code

1. Abra a pasta raiz `estudio-musical-bd` no VS Code (importante para que o arquivo `.env` seja localizado na raiz).
2. Aguarde a sincronização inicial do projeto Java terminar na barra inferior.
3. Abra `src/main/java/br/unb/estudio/Main.java` e clique em executar acima do método `main`.

Quando o console exibir a mensagem indicando que o servidor está em execução na porta configurada (`http://localhost:8080`, ou `8081` caso tenha alterado a porta), a aplicação estará pronta para uso.

## 7. Testar a aplicação no navegador

Acesse `http://localhost:8080` (ou a porta definida no `Main.java`) e confira cada área do sistema:

1. **Agenda (`index.html`):** verifique se os cartões de resumo e a tabela principal carregam os dados consolidados da view `vw_agenda_sessoes`.
2. **Artistas (`artistas.html`):** cadastre um novo artista anexando uma foto em PNG ou JPG (testando a procedure `sp_cadastrar_artista` e o dado binário `BYTEA`), atualize os dados e tente excluir um artista que já possua agendamentos para confirmar o bloqueio de integridade referencial.
3. **Equipamentos (`equipamentos.html`):** teste o cadastro, a alteração de status e a exclusão de um equipamento vinculado a um estúdio.
4. **Agendamentos e sessões (`agendamentos.html`):** crie um agendamento completo selecionando artista, secretário, sala, slot, data e hora, engenheiros e pagamento inicial. Em seguida, tente criar outro agendamento com exatamente a mesma sala, o mesmo slot e a mesma data para verificar o disparo do trigger de conflito e o rollback automático da transação.

## 8. Solução de problemas comuns

| Problema ou código | Causa provável | Como resolver |
| :--- | :--- | :--- |
| Termo `mvn` não reconhecido | Maven não instalado ou ausente no `PATH`. | Instale o Maven e reinicie o VS Code, ou execute `Main.java` pelo botão de execução do VS Code. |
| `Variável de configuração obrigatória ausente` | Arquivo `.env` fora da raiz do projeto ou chave com nome incorreto. | Confirme que o `.env` está junto ao `pom.xml` e revise os nomes `DB_URL`, `DB_USER` e `DB_PASS`. |
| `Port already in use` | Outro processo (ou execução anterior) já ocupa a porta `8080`. | Encerre o terminal anterior com `Ctrl + C`, finalize o processo via `netstat -ano \| findstr :8080` e `taskkill /PID <numero> /F`, ou troque a porta em `app.start(...)` no `Main.java`. |
| Erro SQL `42703` | Alguma coluna esperada pelo código não existe na tabela ou na view (por exemplo, `valor_total` ausente na view). | Recrie a view executando `DROP VIEW IF EXISTS vw_agenda_sessoes;` seguido do comando completo de `02_views_procs_triggers.sql`. |
| Erro SQL `42P01` | Tabela ou view inexistente no banco conectado. | Confirme se os scripts SQL foram executados exatamente no banco `estudio_musical` e não no banco padrão `postgres`. |
| Erro SQL `28P01` ou `3D000` | Usuário/senha incorretos ou nome do banco inexistente. | Revise as credenciais e o nome do banco no `.env` e reinicie o servidor Java. |
| Erro SQL `08001` ou `08006` | Serviço do PostgreSQL parado ou rodando em outra porta (como `5433`). | Inicie o serviço em `services.msc` ou ajuste a porta na `DB_URL` do `.env`. |
| `404 Not Found` no navegador | Arquivos HTML fora de `src/main/resources/public/`. | Mova os arquivos do frontend para `src/main/resources/public/` e recompile o projeto. |