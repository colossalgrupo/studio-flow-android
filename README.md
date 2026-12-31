# Studio Schedule — App Android

Studio Schedule é um marketplace de agendamento com pagamento integrado para
profissionais de beleza e bem-estar: barbearias, personal trainers, estúdios
de pilates, manicures, podólogas, massagistas, trancistas e autônomos do
setor. Este repositório contém o **app Android nativo do cliente final** —
quem busca um estabelecimento, agenda um horário e paga. O dono do
estabelecimento (perfil Empreendedor) usa o painel web, em outro repositório
(`studio-flow-web`), não este app.

> O app conversa com o backend real (`studio-flow-backend`): autenticação em
> `/api/auth/app` e o restante em `/api/app`.

## Stack

- **Kotlin** + **Jetpack Compose** (UI declarativa) + **Material 3**
- **Navigation Compose** para navegação entre telas
- Arquitetura **MVVM**, organizada em `ui/`, `domain/` e `data/`
- **Gradle Kotlin DSL** (`build.gradle.kts`) com **version catalog**
  (`gradle/libs.versions.toml`) centralizando as versões de dependências
- `minSdk 26`, `targetSdk`/`compileSdk 36`

## Estrutura do projeto

```
app/src/main/java/com/colossalgrupo/studioflow/
├── domain/            # Modelos e interfaces de repositório
├── data/
│   ├── remote/        # Retrofit/OkHttp, DTOs e autenticação
│   ├── local/         # Sessão cifrada no aparelho
│   ├── location/      # Posição e distâncias (Geocoder do aparelho)
│   └── repository/
├── di/                # Koin (AppModule)
└── ui/                # theme, components, navigation, onboarding, splash,
                       # auth, home, booking e appointments
```

Cada tela segue o padrão `Screen` (Composable) + `ViewModel` (estado e
regras). As dependências são injetadas com [Koin](https://insert-koin.io):
tudo é declarado em `di/AppModule.kt`, o Koin é iniciado em
`StudioScheduleApplication` e cada tela obtém o seu ViewModel com
`koinViewModel()`.

## Tema visual

Tema claro, verdes da logo (`#0A7A33` e `#064E22`), fonte Plus Jakarta Sans
(licença OFL). Componentes compartilhados em `ui/components/Ds.kt`.

## Fluxos

1. Boas-vindas, login (e-mail ou Google), cadastro com código e recuperação de senha.
2. Localização, busca de estabelecimentos por categoria e distância.
3. Serviço, profissional, dia e horário, revisão.
4. Pagamento (Pix ou cartão na página da Asaas). Só se agenda pagando: enquanto
   o pagamento online estiver desligado no servidor, o app não agenda.
5. Agenda (remarcar, cancelar, como chegar) e perfil.

A sessão usa um access token de 15 minutos, renovado sozinho, e um refresh
token de 24 horas. Depois disso o app pede o login de novo.

## Ambientes

O app tem duas versões (product flavors), que podem ficar instaladas juntas no
mesmo aparelho:

| Versão | Pacote | Nome no aparelho | Backend |
|---|---|---|---|
| `hml` | `com.colossalgrupo.studioflow.hml` | Studio Schedulle HML | `apiBaseUrlHml` |
| `prod` | `com.colossalgrupo.studioflow` | Studio Schedulle | `apiBaseUrlProd` |

No debug (Android Studio) o pacote ganha o final `.dev`
(`com.colossalgrupo.studioflow.dev`, ou `.hml.dev`), então ele fica instalado ao
lado do app que vem do Google Play. O `prodDebug` aparece como
"Studio Schedulle Dev".

> O servidor de homologação ainda não existe. Até ele entrar no ar, a versão
> `hml` abre, mas não conecta. Use `prod`.

## Configuração

Propriedades do Gradle (em `gradle.properties`, `~/.gradle/gradle.properties` ou com `-P`):

| Propriedade | Uso |
|---|---|
| `apiBaseUrlHml` | URL do backend de homologação, com `/` no final. |
| `apiBaseUrlProd` | URL do backend de produção, com `/` no final. |
| `apiBaseUrl` | Opcional, só no debug: substitui a URL das duas versões. Para um backend local, use `http://10.0.2.2:8080/` no emulador ou o IP do computador no celular. |
| `googleClientId` | ID do cliente OAuth "Aplicativo da Web" (o mesmo de `GOOGLE_CLIENT_ID` no backend). Cada pacote também precisa do seu cliente OAuth "Android", com o SHA-1 da assinatura. |

Sem o ID, o botão do Google avisa que o login ainda não está disponível.

## Como rodar

1. Abra a pasta do projeto no **Android Studio** (versão recente, com AGP
   compatível — veja `gradle/libs.versions.toml`).
2. Deixe o Android Studio sincronizar o Gradle e baixar o SDK necessário
   (`compileSdk 36`).
3. Em **Build Variants**, escolha `prodDebug` ou `hmlDebug`.
4. Rode o app em um emulador ou dispositivo físico (`minSdk 26`).

Ou via linha de comando, com o Android SDK configurado:

```bash
./gradlew assembleProdDebug   # ou assembleHmlDebug
```

## Branches e publicação

1. O trabalho acontece na `develop`, instalada no aparelho pelo Android Studio.
2. Um PR da `develop` para a `main` roda os testes (`.github/workflows/ci.yml`).
3. No merge, `.github/workflows/release.yml` gera o `.aab` assinado, numera a
   versão e envia para o **teste interno** do Google Play. A promoção para teste
   fechado e produção é manual, no Play Console.

A publicação usa o ambiente `play-internal` do GitHub, restrito à `main`:

| Nome | Tipo | O que é |
|---|---|---|
| `UPLOAD_KEYSTORE_BASE64` | segredo | arquivo `.jks` da chave de upload, em base64 |
| `UPLOAD_KEYSTORE_PASSWORD` | segredo | senha do arquivo |
| `UPLOAD_KEY_ALIAS` | segredo | alias da chave |
| `UPLOAD_KEY_PASSWORD` | segredo | senha da chave |

O acesso ao Play é por login federado (sem chave): o provedor `github/android` e a
conta `play-publisher` ficam no projeto `studio-schedulle` do Google Cloud, e a
conta só pode liberar este app em faixas de teste.

O primeiro envio é manual: baixe o `.aab` dos artefatos da primeira execução e
suba no Play Console, em Teste interno.

## Pendências

- Avaliações, favoritos, fotos reais e lembretes no aparelho.
- Testar o pagamento no sandbox antes de ligar no servidor.

## App do profissional (`pro/`)

Segundo app do repositório, para o profissional cadastrado pelo dono no painel
(applicationId `com.colossalgrupo.studioflow.pro`). Usa os mesmos ambientes
(`hml`/`prod`) e a mesma URL do app do cliente, com um verde próprio
(`#0B6E66`). O acesso é separado do app do cliente: `/api/auth/pro` e
`/api/pro`.

- Primeiro acesso: e-mail e código do convite, depois a senha.
- Depois: login com e-mail e senha, recuperação por código.
- Abas Agenda, Horários e Ganhos ainda sem conteúdo; Perfil pronto.

Os componentes visuais e a sessão foram copiados do app do cliente e adaptados,
para não mexer no app já publicado.

```
./gradlew :pro:testProdDebugUnitTest :pro:assembleProdDebug
```

Ainda não há publicação no Play: a pipeline de release envia só o `:app`.
