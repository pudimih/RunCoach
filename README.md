# RunCoach

Aplicativo Android de assistência e acompanhamento de treinos de corrida.

**Estado atual:** etapa 04, execução de treinos. O treino roda em um serviço em primeiro plano, com voz, vibração e notificação. Ainda não há criação de planos nem conexão com IA.

## Requisitos

- JDK 17 ou superior
- Android SDK Platform 37.2 e Build Tools (o Android Studio instala ambos)
- Aparelho ou emulador com Android 8.0 (API 26) ou superior

Pela linha de comando, defina `JAVA_HOME` e `ANDROID_HOME`, ou crie `local.properties` com `sdk.dir=/caminho/do/sdk`.

## Comandos

```bash
./gradlew assembleDebug        # gera app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug         # instala no aparelho conectado
./gradlew testDebugUnitTest    # testes unitários
./gradlew lintDebug            # análise estática
```

## Organização

Módulo único `:app`, pacote `com.runcoach.app`:

- `presentation`: telas, componentes, tema, navegação e ViewModels
- `domain`: modelos e contratos de repositório, sem dependência do Android
- `data`: Room, DataStore e implementações dos repositórios
- `services`: execução do treino em segundo plano, voz, vibração e notificação
- `ai`: contrato para provedores de IA
- `di`: criação manual das dependências

O design system fica em `presentation/theme` (cores, tipografia, formas e espaçamentos) e `presentation/components`. Cada componente tem um `@Preview`. Componentes usam os papéis de `MaterialTheme`, nunca cores fixas.

Os esquemas do banco ficam em `app/schemas` e devem ser versionados.

Chaves de API nunca devem entrar no aplicativo.

## Licenças de terceiros

- Fonte Manrope: SIL Open Font License 1.1 (`licenses/Manrope-OFL.txt`)
- Ícones Material Symbols: Apache License 2.0
