# Studio Schedule — App Android

Studio Schedule é um marketplace de agendamento com pagamento integrado para
profissionais de beleza e bem-estar: barbearias, personal trainers, estúdios
de pilates, manicures, podólogas, massagistas, trancistas e autônomos do
setor. Este repositório contém o **app Android nativo do cliente final** —
quem busca um estabelecimento, agenda um horário e paga. O dono do
estabelecimento (perfil Empreendedor) usa o painel web, em outro repositório
(`studio-flow-web`), não este app.

> Cadastro, login e recuperação de senha conversam com o backend real
> (`studio-flow-backend`, rotas `/api/auth/app`). O restante do fluxo (busca de estabelecimento, agendamento e pagamento) ainda
> usa dados mockados — ver o roadmap abaixo.

## Stack

- **Kotlin** + **Jetpack Compose** (UI declarativa) + **Material 3**
- **Navigation Compose** para navegação entre telas
- Arquitetura **MVVM**, organizada em `ui/`, `domain/` e `data/`
- **Gradle Kotlin DSL** (`build.gradle.kts`) com **version catalog**
  (`gradle/libs.versions.toml`) centralizando as versões de dependências
- `minSdk 26`, `targetSdk`/`compileSdk 35`

## Estrutura do projeto

```
app/src/main/java/com/colossalgrupo/studioflow/
├── domain/
│   ├── model/        # Establishment, AuthSession, etc.
│   └── repository/   # Interfaces de repositório
├── data/
│   ├── remote/        # Retrofit/OkHttp, DTOs, interceptor de autenticação
│   ├── local/          # Sessão autenticada (token) cifrada no device
│   ├── mock/           # Dados mock (estabelecimentos, horários) — só o que
│   │                    ainda não tem endpoint real
│   └── repository/     # Implementações (RemoteAuthRepository já é real;
│                          o resto ainda é em memória)
├── di/                # Injeção de dependências com Koin (AppModule)
└── ui/
    ├── theme/         # Cores, tipografia e ColorScheme (light/dark)
    ├── navigation/    # Grafo de navegação (NavHost) e rotas
    ├── splash/        # Splash screen
    ├── auth/          # Login (autenticação real via backend)
    ├── client/         # Home do cliente (lista de estabelecimentos + agendar)
    └── components/     # Composables reutilizáveis
```

Cada tela segue o padrão `Screen` (Composable) + `ViewModel` (estado e
regras). As dependências são injetadas com [Koin](https://insert-koin.io):
tudo é declarado em `di/AppModule.kt`, o Koin é iniciado em
`StudioScheduleApplication` e cada tela obtém o seu ViewModel com
`koinViewModel()`.

## Tema visual

Paleta baseada no plano de produto do Studio Schedule (Material 3 `ColorScheme`,
com suporte a light e dark):

| Papel                        | Light     | Dark      |
|-------------------------------|-----------|-----------|
| Accent ("salon green")        | `#0F6B5C` | `#48C7A6` |
| Gold (destaque plano Diamond)  | `#B8863A` | `#D9A857` |
| Rose (tag de categoria)        | `#B15A46` | `#D98A73` |
| Fundo                          | `#F5F6F3` | `#101513` |
| Superfície                     | `#FFFFFF` | `#161D1A` |

Tipografia usa a escala padrão do Material 3 com a fonte do sistema
(Roboto).

## Telas iniciais

1. **Splash** — logo/nome do app.
2. **Entrar** — e-mail e senha, Google ou Apple. Contas de Empreendedor são
   recusadas (esse perfil usa o painel web).
3. **Criar conta** — ativada com um código de 6 dígitos enviado por e-mail.
4. **Recuperar senha** — código por e-mail e nova senha.
5. **Home do Cliente** — lista mock de estabelecimentos (agendamento e
   pagamento ainda por vir).

A sessão usa um access token de 15 minutos, renovado sozinho, e um refresh
token de 24 horas. Depois disso o app pede o login de novo.

## Configuração

Propriedades do Gradle (em `~/.gradle/gradle.properties` ou com `-P`):

| Propriedade | Uso |
|---|---|
| `apiBaseUrl` | URL do backend no build de debug, com `/` no final. Padrão: `http://10.0.2.2:8080/` (emulador). Em celular físico, use o IP do computador. |
| `googleClientId` | ID do cliente OAuth "Aplicativo da Web" (o mesmo de `GOOGLE_CLIENT_ID` no backend). Também é preciso um cliente OAuth "Android" com o pacote `com.colossalgrupo.studioflow` e o SHA-1 da assinatura. |
| `appleClientId` | Services ID da Apple (o mesmo de `APPLE_CLIENT_ID` no backend), com `https://api.studioschedulle.com.br/api/auth/app/apple/callback` como URL de retorno. |

Sem os IDs, os botões do Google e da Apple avisam que o login ainda não está
disponível.

## Como rodar

1. Abra a pasta do projeto no **Android Studio** (versão recente, com AGP
   compatível — veja `gradle/libs.versions.toml`).
2. Deixe o Android Studio sincronizar o Gradle e baixar o SDK necessário
   (`compileSdk 35`).
3. Rode o app em um emulador ou dispositivo físico (`minSdk 26`).

Ou via linha de comando, com o Android SDK configurado:

```bash
./gradlew assembleDebug
```

## Roadmap (fora do escopo desta etapa)

- Repositório de estabelecimentos via API real (`GET /api/estabelecimentos`),
  no lugar do mock.
- Fluxo de agendamento: seleção de serviço/horário e criação do agendamento
  via API.
- Checkout: tela de pagamento (Pix/cartão), campo de CPF (exigido pelo
  gateway Asaas) e exibição do QR code Pix quando o pagamento ficar pendente.
- Busca por localização e avaliações reais de clientes.
- Split de pagamento entre plataforma/estabelecimento/profissional e planos
  de assinatura (Standard/Black/Diamond) são regras do backend e do painel
  web do Empreendedor — não deste app.
