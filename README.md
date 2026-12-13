# Autocuidado Gestacional

Aplicativo Android para acompanhamento da gestação: registro de peso com gráficos de evolução por semana gestacional, anotação de dúvidas para o profissional de saúde e conteúdos de autocuidado.

> Este app tem finalidade educativa e não substitui as orientações da equipe de pré-natal.

## Tecnologias

| Categoria | Tecnologia | Versão |
|---|---|---|
| Linguagem | Java  | 21 |
| Plataforma | Android | `minSdk 26`, `targetSdk 37`, `compileSdk 37` |
| Build | Android Gradle Plugin | 9.3.3 |
| Build | Gradle (wrapper), Kotlin DSL | 9.5.0 |
| Autenticação | Firebase Authentication | BoM 35.2.0 |
| Banco de dados | Cloud Firestore | BoM 35.2.0 |
| Métricas | Firebase Analytics | BoM 35.2.0 |
| Serviços Google | Google Services Gradle Plugin | 4.6.0 |
| Interface | Material Components | 1.14.0 |
| Interface | AppCompat | 1.8.0 |
| Interface | ConstraintLayout | 2.2.2 |
| Interface | SplashScreen API (`core-splashscreen`) | 1.0.1 |
| Navegação | Navigation Component (fragment e ui) | 2.9.0 |
| Ciclo de vida | ViewModel e LiveData (AndroidX) | — |
| Gráficos | [MPAndroidChart](https://github.com/PhilJay/MPAndroidChart) (via JitPack) | 3.1.0 |
| Armazenamento local | SharedPreferences (cache do perfil) | — |
| Testes | JUnit | 4.13.2 |
| Testes | AndroidX Test (`ext-junit`) | 1.3.0 |
| Testes | Espresso | 3.7.0 |

## Pré-requisitos

- [Android Studio](https://developer.android.com/studio) recente, compatível com AGP 9.x
- JDK 17 ou superior (incluído no Android Studio)
- Emulador ou dispositivo com Android 8.0 (API 26) ou superior
- Conexão com a internet na primeira sincronização do Gradle

## Como executar

1. Clone o repositório:

   ```bash
   git clone https://github.com/lucasprzybsz-oss/AutoCuidado-Gestacional.git
   cd AutoCuidado-Gestacional
   ```

2. Abra a pasta no Android Studio e aguarde o **Gradle Sync** terminar.

3. Selecione o módulo `app`, escolha um emulador ou dispositivo e clique em **Run**.

Pela linha de comando:

```bash
./gradlew assembleDebug    # gera o APK de debug
./gradlew installDebug     # instala em um dispositivo/emulador conectado
```

## Configuração do Firebase

O repositório inclui `app/google-services.json`, então o app já compila e executa. Para usar **o seu próprio projeto Firebase**:

1. Crie um projeto no [Console do Firebase](https://console.firebase.google.com/).
2. Registre um app Android com o pacote `com.example.autocuidado`.
3. Baixe o `google-services.json` e substitua o arquivo em `app/`.
4. Em **Authentication**, ative o provedor **E-mail/senha**.
5. Em **Firestore Database**, crie o banco e defina as regras de segurança:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /gestantes/{uid}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == uid;
    }
  }
}
```

## Testes

Os testes são instrumentados e exigem um emulador ou dispositivo conectado:

```bash
./gradlew connectedAndroidTest
```
