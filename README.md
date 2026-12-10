# Treinos Academia

## Objetivo do aplicativo
Aplicativo Android (Kotlin + Jetpack Compose) para acompanhar treinos de academia.
O aluno vê a lista de treinos (A, B e C), abre os detalhes de um treino, marca os exercícios
concluídos, registra um feedback de dificuldade e consulta o histórico de treinos realizados.

## Telas (Navigation 3, em uma única `Activity`)
1. **Lista de treinos**: `LazyColumn` com busca e estados de carregando, erro, sucesso e lista vazia.
2. **Detalhes do treino**: checklist de exercícios, barra de progresso e botão "Concluir treino".
3. **Resumo e feedback**: carga total levantada, dificuldade, observação opcional e salvamento assíncrono.
4. **Histórico**: `LazyColumn` com os treinos salvos (estados de carregando, erro, sucesso e vazio).

## Como o projeto atende ao que foi pedido
- Interface 100% em **Jetpack Compose** (sem layouts XML de tela).
- **Navigation 3** (`NavDisplay`, `entryProvider`, `rememberNavBackStack`) com uma única `MainActivity`.
- **ViewModel** (`WorkoutsViewModel`) com `StateFlow` para estado e ações do usuário.
- **Coroutines**: carregar treinos, carregar histórico e salvar feedback (`viewModelScope` + `Dispatchers.IO`).
- **Estados da operação assíncrona**: `Loading`, `Success`, `Empty` e `Error` (sealed interfaces em `UiState.kt`).
  Para ver o estado de erro, ligue o switch "Simular erro de carregamento (demonstração)" na tela inicial.
- **kotlinx.serialization**: treinos lidos de `assets/workouts.json` (desserialização) e histórico gravado
  em `history.json` no armazenamento interno do app (serialização).
- **Opcionais** (`String?` e `Int?`): `description`, `notes`, `loadKg` tratados com `?.let`, `?:` e `takeIf`.

## Pré-requisitos
- **Android Studio** recente (com JDK 17 ou superior, que já vem embutido).
- **Android SDK 36** instalado (o Android Studio oferece instalar ao sincronizar o projeto).
- Conexão com a internet na primeira sincronização (download do Gradle e das dependências).
- Emulador com **Android 7.0 (API 24) ou superior**, de preferência API 34 ou 36, ou um celular Android com depuração USB.

## Como compilar e executar
1. Clone o repositório: `git clone https://github.com/phtav/acadtreino`
2. No Android Studio: **File > Open** e selecione a pasta do projeto (a que contém `settings.gradle.kts`).
3. Aguarde o **Gradle Sync** terminar. Se pedir para instalar o SDK 36, aceite.
4. Crie ou selecione um emulador em **Tools > Device Manager**.
5. Selecione o módulo **app** e clique em **Run ▶**.

Versões usadas: Gradle 8.13, Android Gradle Plugin 8.13.0, Kotlin 2.2.21, Compose BOM 2025.12.00,
Navigation 3 1.0.0. Não é necessário instalar o Gradle: o projeto usa o Gradle Wrapper.

## Dados sensíveis
O app **não usa API, chaves, senhas ou credenciais**. Mesmo assim:
- `secrets.properties`, `.env`, `local.properties` e chaves de assinatura estão no `.gitignore`;
- o app **não escreve nada no Logcat** (nenhuma chamada a `Log`).

## Bibliotecas externas
- **Jetpack Compose (BOM, UI, Foundation, Material 3)**: interface declarativa.
- **Activity Compose**: `setContent` e edge-to-edge na `MainActivity`.
- **Lifecycle (ViewModel Compose e Runtime Compose)**: `ViewModel` e `collectAsStateWithLifecycle`.
- **Navigation 3 (runtime e ui)**: navegação entre as telas com back stack serializável.
- **Kotlin Coroutines (Android)**: operações assíncronas.
- **kotlinx.serialization (JSON)**: serialização e desserialização dos dados.
- **AndroidX Core KTX**: extensões Kotlin do Android.

## Estrutura
```
app/src/main/
├── assets/workouts.json                 # dados dos treinos (desserializados)
└── java/com/example/treinos/
    ├── MainActivity.kt                  # única Activity
    ├── model/Models.kt                  # data classes @Serializable
    ├── data/WorkoutRepository.kt        # leitura/escrita JSON com coroutines
    └── ui/
        ├── UiState.kt, WorkoutsViewModel.kt
        ├── navigation/AppNavigation.kt  # Navigation 3
        ├── components/StateViews.kt     # loading, erro, vazio
        ├── screens/                     # as 4 telas em Compose
        └── theme/Theme.kt
```
