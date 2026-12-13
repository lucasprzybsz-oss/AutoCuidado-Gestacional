<p align="center">
  <img src="docs/icon-app.webp" alt="Ícone do Autocuidado Gestacional" width="120">
</p>

# Autocuidado Gestacional

Aplicativo Android em português desenvolvido para apoiar o autocuidado de gestantes com sobrepeso ou obesidade. Reúne acompanhamento do peso e da idade gestacional, conteúdos educativos e um espaço para anotar dúvidas e conversar sobre elas nas consultas de pré-natal.

O projeto foi desenvolvido no Departamento de Ciência da Computação da Universidade Federal de Rondônia (UNIR). A seleção das funcionalidades partiu de necessidades identificadas na literatura sobre autocuidado na gestação. A equipe desenvolveu o aplicativo de forma incremental e refinou a interface com avaliações heurísticas de usabilidade.

## Funcionalidades

| Tela ou fluxo | O que o aplicativo oferece |
| --- | --- |
| **Início** | Idade gestacional e trimestre estimados a partir da data da última menstruação (DUM), consulta ao perfil e acompanhamento do peso. |
| **Acompanhamento de peso** | Registro de peso com data, histórico, IMC pré-gestacional e atual e ganho de peso acumulado em relação ao peso pré-gestacional. O gráfico exibe o peso registrado em kg ou o IMC calculado para cada registro, por semana gestacional, com filtros mensal, trimestral e de histórico completo. |
| **Autocuidado** | Conteúdos sobre saúde mental, alimentação saudável e atividade física, com referências consultáveis nas telas. |
| **Dúvidas** | Registro de dúvidas por categoria, edição e exclusão. Cada dúvida pode ser marcada como conversada após a consulta ou voltar à lista de pendentes. |
| **Conta e perfil** | Cadastro guiado, login por e-mail e senha, recuperação de senha, consulta dos dados do perfil e saída da conta. |

A navegação inferior reúne as abas **Início**, **Autocuidado** e **Dúvidas**.

## Telas do aplicativo

| Início | Evolução gestacional |
| :---: | :---: |
| <img src="docs/telas/inicio.webp" width="260" alt="Painel com idade gestacional, trimestre, peso e IMC"> | <img src="docs/telas/evolucao-gestacional.webp" width="260" alt="Gráfico de peso por semana gestacional com filtros e registros recentes"> |

| Autocuidado | Dúvidas |
| :---: | :---: |
| <img src="docs/telas/autocuidado.webp" width="260" alt="Conteúdo educativo sobre atividade física na gestação"> | <img src="docs/telas/duvidas.webp" width="260" alt="Lista de dúvidas com as abas Pendentes e Conversadas"> |

## Arquitetura e tecnologias

O projeto tem um módulo Android, `:app`. As telas usam Activities, Fragments, layouts XML e Material Components. A `DashboardActivity` organiza a navegação entre as abas com o AndroidX Navigation Component. Durante o cadastro, os Fragments compartilham um `RegisterViewModel`, que coordena o fluxo e comunica seu estado à interface com `LiveData`.

Os serviços de peso concentram os cálculos usados na tela e no gráfico. Os repositórios integram o Firebase Authentication para autenticação e o Cloud Firestore para persistência. O perfil gestacional tem cache local por conta em `SharedPreferences`.

| Item | Configuração |
| --- | --- |
| Linguagem e plataforma | Java 11, Android 8.0 ou superior (`minSdk 26`), `compileSdk 37` e `targetSdk 37` |
| Compilação | Gradle Wrapper 9.5.0 e Android Gradle Plugin 9.3.3 |
| Backend | Firebase Authentication e Cloud Firestore, com Firebase BoM 35.2.0 |
| Gráficos | MPAndroidChart 3.1.0 |
| Testes | JUnit, AndroidX Test e Espresso |

## Como executar

1. Clone o repositório com uma conta que tenha acesso ao projeto.

   ```bash
   git clone https://github.com/lucasprzybsz-oss/AutoCuidado-Gestacional.git
   cd AutoCuidado-Gestacional
   ```

2. Abra a pasta no Android Studio, instale a plataforma Android SDK API 37 pelo SDK Manager e faça a sincronização do Gradle.
3. Confira a configuração do Firebase e selecione o módulo `app`. Execute em um emulador ou dispositivo com Android 8.0 (API 26) ou superior.

### Firebase

Para executar com um projeto Firebase próprio, registre o aplicativo Android com o identificador `com.example.autocuidado` e coloque o `google-services.json` desse projeto no diretório `app/`. No console, habilite o provedor **E-mail/senha** no Authentication e crie o banco Cloud Firestore. [Console do Firebase](https://console.firebase.google.com/)

O aplicativo usa `gestantes/{uid}` para o perfil e as subcoleções `registrosPeso` e `duvidas` para os registros de cada conta. Configure as regras do Firestore para restringir o acesso a esses caminhos à usuária autenticada com o UID correspondente.

## Compilação e testes

| Tarefa | Linux e macOS | Windows (PowerShell) |
| --- | --- | --- |
| Gerar APK de debug | `./gradlew :app:assembleDebug` | `.\gradlew.bat :app:assembleDebug` |
| Executar testes unitários | `./gradlew :app:testDebugUnitTest` | `.\gradlew.bat :app:testDebugUnitTest` |
| Executar testes instrumentados | `./gradlew :app:connectedDebugAndroidTest` | `.\gradlew.bat :app:connectedDebugAndroidTest` |

Os testes instrumentados exigem um emulador em execução ou um dispositivo Android conectado. O artigo relata a aprovação de 21 testes unitários, 9 testes instrumentados e de todos os cenários funcionais avaliados na versão do estudo.

## Artigo e versão avaliada

Gabriel Olímpio de Souza Matos, Rodrigo Marques Cabral, Giseli de Oliveira Alves e Lucas Przybsz Ribeiro. **Autocuidado Gestacional: Integração de Automonitoramento e Educação em Saúde em uma Aplicação Móvel.** Universidade Federal de Rondônia (UNIR), 2026. [Código da versão avaliada (`v1.0-paper`)](https://github.com/lucasprzybsz-oss/AutoCuidado-Gestacional/tree/v1.0-paper)

O artigo aponta como próximos passos a inclusão de curvas de referência para o ganho de peso gestacional e a exportação de registros, além da avaliação de usabilidade com gestantes e da validação clínica do aplicativo.

## Agradecimentos

Agradecemos ao grupo de Interação Humano-Computador (IHC) pela avaliação heurística da interface e pelas sugestões que ajudaram a refinar as telas e a navegação do Autocuidado Gestacional.
