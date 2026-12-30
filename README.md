# Leitor ZIP (v2.0)

Aplicativo Android nativo em **Kotlin + Jetpack Compose (Material 3)** para leitura de mangás, quadrinhos e webtoons armazenados em arquivos `.zip` (incluindo arquivos criptografados com ZipCrypto ou AES via Zip4j).

## Recursos Principais

### 1. Formatos de Imagem Suportados
- `.webp`, `.jpg`, `.jpeg`, `.png` e `.avif` (no Android 12 / API 31+ via `ImageDecoder`).
- Filtro automático que ignora diretórios, `__MACOSX`, `.thumbnails`, arquivos ocultos (`.*`, `._*`), `thumbs.db`, `desktop.ini`, `.DS_Store`, `folder.jpg/png` e miniaturas/arquivos auxiliares minúsculos.
- Ordenação numérica natural preservando subpastas (`1, 2, 10`).
- Contagem de páginas, capa e leitor compartilham exatamente a mesma lista filtrada.
- Quando um aparelho não consegue decodificar uma página específica (ex.: AVIF em Android < 12), é exibido um erro claro apenas naquela página sem bloquear o restante da leitura.

### 2. Modos de Leitura e Ajuste
Configuráveis nas preferências (`DataStore`) e alternáveis **dentro do próprio leitor** preservando a página atual:
- **Página única** (`HorizontalPager`, compatível com LTR e RTL para mangá).
- **Rolagem contínua vertical** (`LazyColumn`, ideal para webtoons; nunca inverte a ordem em RTL).
- **Página dupla** (exibe duas páginas lado a lado na horizontal/paisagem e recua suavemente para página única em retrato; trata contagem ímpar e ZIPs de 1 página).
- **Modos de ajuste**: Ajustar à tela, Ajustar à largura e Ajustar à altura.
- **Ir para página**: toque no contador `3 / 20` para saltar diretamente para qualquer página válida.
- **Modo imersivo** (toque no centro ou botão de ecrã inteiro), zoom por pinça/duplo toque e toque nas bordas para virar páginas.

### 3. Otimização, Cache e Estabilidade
- Abertura **sem cópia (zero-copy)** para arquivos locais `file://`.
- Cache reutilizável baseado em assinatura (`URI + tamanho + data de modificação`) para URIs `content://` (SAF), com invalidação automática se o arquivo mudar.
- Proteção de arquivos ativos (`activeCachePaths`): a limpeza de temporários órfãos não apaga o ZIP aberto na sessão atual.
- Cache em memória limitado (`LruCache`), semáforo global de decodificação (`Semaphore(2)`), pré-carregamento cancelável das páginas vizinhas e `trimMemory()` sob pressão de memória.
- Varredura de dispositivo com progresso visível, opção **Cancelar** e salto de ZIPs inalterados.
- Deduplicação na biblioteca para o mesmo arquivo acessado por URIs diferentes.

### 4. Armazenamento de Senhas (Modo Protegido e Ficheiro Público)
- **Modo protegido (padrão recomendado)**: senhas cifradas em repouso com **Android Keystore (AES-256-GCM)** em `files/senhas_protegidas.dat` (excluído do backup automático). Se a chave for invalidada/corrompida, o app avisa sem corromper dados silenciosamente e permite recriar o cofre.
- **Ficheiro público em texto simples (opcional)**: exige confirmação consciente explícita em diálogo com aviso claro. Utiliza **Storage Access Framework (`ACTION_OPEN_DOCUMENT_TREE` + `DocumentFile`)** com nome configurável (padrão `senhas.txt`), sem usar caminhos físicos nem pedir permissões extras.
  > **Nota de segurança:** Este modo grava senhas em **texto simples (UTF-8 legível)** e **não usa criptografia de chave pública**.
- **Compatibilidade legada**: se existir um `files/senhas.txt` antigo, ele continua sendo lido em modo somente leitura para desbloquear livros existentes e pode ser migrado explicitamente (com opção de apagar o antigo somente após a cópia).
- **Importar / Exportar `.txt`**:
  - Importação via seletor SAF com pré-visualização (novas, duplicadas e inválidas), UTF-8 estrito, limite de 1 MB e senhas ocultas por padrão (com opção de revelar).
  - Formatos aceitos: legado (`hash|nome|senha`), nomeado (`nome|senha`) e simples (uma senha por linha).
  - Exportação via `ACTION_CREATE_DOCUMENT` com aviso de texto simples.

### 5. Biblioteca e Permissões
- Cartão **"Continuar lendo"** para o último livro em andamento.
- Informações do livro exibem páginas, formatos detectados, progresso, tamanho e status de criptografia.
- Aviso discreto de acesso limitado quando a permissão de todos os arquivos não está concedida (o app continua funcionando manualmente via seletor SAF).

## Versão e Empacotamento
- `applicationId`: `com.light.manga`
- `versionName`: `2.0` (`versionCode`: `2`)
- `minSdk`: `24` | `targetSdk`: `37`

## Limitações Conhecidas
- Suporte a `.avif` depende da API 31+ (`ImageDecoder`). Em versões anteriores do Android, páginas AVIF exibem um erro amigável sem fechar o livro.
- A permissão `MANAGE_EXTERNAL_STORAGE` é usada para varredura automática de pastas no dispositivo; para distribuição na Google Play, essa permissão exige justificativa específica de caso de uso. Caso prefira operar apenas via SAF, o usuário pode recusar e abrir arquivos manualmente.
