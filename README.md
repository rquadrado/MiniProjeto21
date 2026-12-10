# Pegada — Calculadora de Pegada Ecológica (grupo 21, PDM)

App Android em **Java** com layouts **XML**, arquitetura **MVVM** (ViewModel + LiveData + Repository).
Base de dados **sem custos**:

| O quê | Onde fica | Tecnologia |
|---|---|---|
| Viagens e desafios | no telemóvel | **Room** (SQLite) |
| Meta semanal, data de início | no telemóvel | SharedPreferences |
| Contas (email + palavra-passe) | na nuvem | **Firebase Authentication** (plano Spark, gratuito) |
| Liga: total de CO₂ da semana e desde sempre | na nuvem | **Cloud Firestore** (plano Spark, gratuito) |

As viagens nunca saem do telemóvel: para a liga só se envia o total.

**Grupo 21** · Turno PL3 · Maria Terrinha (54321), Rodrigo Quadrado (54542), Ricardo Jeremias (53881), Afonso Cardoso (54046)

**Relatório:** [`docs/relatorio.pdf`](docs/relatorio.pdf)

## Requisitos e versões

| | Versão |
|---|---|
| Android Studio | Ladybug (2024.2) ou mais recente |
| JDK | 17 ou 21 (não 25: o Gradle 8.14.3 só aceita até ao 24); no Android Studio, Settings → Build Tools → Gradle → Gradle JDK → jbr-21 |
| Gradle (wrapper) | 8.14.3 |
| Android Gradle Plugin | 8.7.3 |
| compileSdk / targetSdk | 35 |
| minSdk | 26 (Android 8.0) |

As dependências e as versões estão em `app/build.gradle.kts` (AndroidX, Material 1.12.0,
Room 2.6.1, Firebase BoM 33.7.0, JUnit 4.13.2). O Gradle descarrega-as no primeiro *sync*.

## Abrir e correr

1. Android Studio → **Open** → pasta `PegadaEcologica` → esperar pelo *Gradle sync*.
2. Correr `app` num emulador ou telemóvel com Android 8.0 (API 26) ou superior.
   Para ver as notificações, aceitar a permissão no ecrã de boas-vindas.
3. Sem Firebase: carregar em **Entrar com a conta de demonstração**. Com Firebase: **Criar conta**
   com qualquer email e uma palavra-passe de 8 caracteres ou mais.

Sem o ficheiro `google-services.json` a app compila e corre na mesma, com contas e liga de
exemplo guardadas só em memória no telemóvel. A conta de demonstração só aparece neste modo:
é local e não dá acesso a nenhum serviço. Para ligar o Firebase, ver a secção seguinte.

**Dados de exemplo:** na primeira utilização, a base de dados local é preenchida com viagens de
exemplo (`RoomTripRepository(…, true)` no `AppContainer`; pôr `false` para começar vazia).
As viagens pertencem ao telemóvel, não à conta: uma conta nova criada neste telemóvel publica
na liga o total destas viagens (cerca de um mês de exemplo).

## Testes

Testes unitários (JUnit 4, sem emulador) em `app/src/test`: cálculo de emissões, classificação,
sugestões, estatísticas, ranking, conquistas, validação de credenciais e repositórios em memória.

- Android Studio: clique direito em `app/src/test` → *Run Tests*.
- Terminal: `./gradlew test` (Windows: `gradlew.bat test`) (relatório em `app/build/reports/tests/`).

## Ligar o Firebase (uma vez, gratuito)

1. Entrar em <https://console.firebase.google.com> → **Adicionar projeto** (pode desligar o
   Google Analytics). Fica no plano **Spark**, que não pede cartão.
2. No projeto: **Adicionar app → Android**, nome do pacote `pt.grupo21.pegada`.
3. Descarregar o **google-services.json** e pô-lo em `PegadaEcologica/app/`.
4. **Authentication → Começar → Email/palavra-passe → Ativar.**
5. **Firestore Database → Criar base de dados** (localização `eur3` ou `europe-west1`,
   modo de produção).
6. Em **Firestore → Regras**, colar o conteúdo de `firestore.rules` e **Publicar**.
7. Em Android Studio, *Sync Gradle* e correr. Cada colega cria a sua conta no ecrã de registo
   e aparece na liga dos outros.

Estrutura no Firestore:

```
league/{segunda-feira, ex. 2026-11-23}/members/{uid} → { name, kg, updatedAt }
totals/{uid}                                          → { name, kg, updatedAt }
```

As regras deixam ler a quem tem sessão iniciada e só deixam cada pessoa escrever o seu documento.
Os totais são publicados 3 s depois de cada viagem nova (várias viagens seguidas dão uma só
escrita), muito abaixo das 20 000 escritas/dia do plano gratuito.

### Acesso do docente ao projeto Firebase do grupo

O `google-services.json` não está no repositório (está no `.gitignore`) e não há palavras-passe
no código. O acesso ao projeto Firebase do grupo é dado ao docente por canal reservado:
o ficheiro `google-services.json` é enviado à parte e o docente é adicionado ao projeto na
consola Firebase com a função **Leitor** (*Viewer*). Com o ficheiro em `app/`, o docente cria
a sua própria conta no ecrã de registo.

Se o Android Studio se queixar da versão do Android Gradle Plugin, usar a versão que ele sugerir
em `build.gradle.kts` (raiz).

## O que torna a app diferente

- **Uma cor com significado.** Fundo claro de "papel de mapa", tinta azul-marinho de mapa de transportes, e a única cor é a escala de emissões
  (verde → lima → âmbar → vermelho). A cor nunca é decoração: diz sempre quanto se emitiu.
- **Meta de CO₂ e anel do dia.** Cada pessoa define uma meta semanal (perfil, no canto do ecrã Hoje).
  No topo do ecrã Hoje, uma placa de estação mostra o CO₂ do dia e um medidor marca a meta.
- **Linha do dia.** As viagens aparecem como uma linha de metro: estações (origem/destino) e troços
  na cor das emissões de cada viagem.
- **Trocas → desafios → conquistas.** Cada sugestão ("troca") pode ser aceite como desafio. Quando a
  deteção reconhece a viagem feita da forma mais limpa, chega a notificação *Desafio cumprido* e
  desbloqueiam-se conquistas. É o ciclo do pitch: dados diários → hábitos sustentáveis.
- **CO₂ evitado.** Além do que foi emitido, a app mostra o que se evitou face a fazer tudo de carro.
- **Liga semanal** com pódio, sequência de dias dentro da meta, conquistas e convite para
  grupos (turma ou empresa).
- **Notificações** quando é detetada uma viagem de carro com alternativa mais limpa.

## Guião de demonstração (cerca de 2 minutos)

1. **Boas-vindas:** o problema ("Quanto CO₂ geraram hoje as tuas viagens?") e a escala de cores.
2. **Login:** "Entrar com a conta de demonstração".
3. **Hoje:** a placa do dia, o medidor, a semana, a sequência e a linha do dia. Tocar numa viagem → detalhe com
   o mapa ilustrativo e as alternativas lado a lado.
4. **Troca do dia → Aceitar desafio.**
5. **Ligar a deteção automática** e esperar alguns segundos: chegam viagens novas e, pouco depois,
   a notificação **Desafio cumprido**.
6. **Liga:** a conquista "Primeira troca" desbloqueada e a posição na liga.
7. **Evolução:** emitido vs. evitado e o gráfico com a linha da meta.

## Ecrãs

| Ecrã | Ficheiros |
|---|---|
| Boas-vindas (2 passos) | `ui/welcome/WelcomeActivity` |
| Entrar / criar conta | `ui/auth/LoginActivity`, `AuthViewModel` |
| Hoje | `ui/today/TodayFragment`, `TodayViewModel`, `LegAdapter` (linha do dia) |
| Detalhe da viagem | `ui/trip/TripDetailActivity`, `TripDetailViewModel` |
| Evolução | `ui/evolution/EvolutionFragment`, `EvolutionViewModel` |
| Trocas | `ui/suggestions/SuggestionsFragment`, `SuggestionsViewModel` |
| Liga | `ui/friends/FriendsFragment`, `FriendsViewModel` |
| Vistas próprias | `ui/common/LegLineView`, `RouteMapView`, `BarChartView`, `GradientBarView` |

## Arquitetura

```
ui/       Activities, Fragments, Adapters, vistas próprias  ← desenham o estado e enviam eventos
  │ eventos ↓   ↑ estado (LiveData)
ViewModels (um por ecrã)                                     ← guardam o estado, sobrevivem a rotações
  │
data/     TripRepository, AuthRepository, ChallengeRepository,
          SettingsRepository, FriendsRepository              (interfaces)
          RoomTripRepository, RoomChallengeRepository          (Room, no telemóvel)
          PrefsSettingsRepository                             (SharedPreferences)
          FirebaseAuthRepository, FirestoreFriendsRepository  (Firebase, gratuito)
          LeagueSync                                          (publica os totais na liga)
          InMemory…Repository                                 (testes e modo sem Firebase)
          TripDetector                                        (deteção SIMULADA)
  │
domain/   Java puro, sem Android: EmissionCalculator, TripClassifier, Severity, SuggestionEngine,
          Challenge, Stats (CO₂ evitado, sequência…), Ranking, Achievements
```

As dependências são criadas num só sítio: `AppContainer`.

## O que ainda é provisório

- **Deteção automática:** simulada (`data/detection/TripDetector`): uma viagem a cada 8 s,
  classificada pelo `TripClassifier`. Na versão final: localização + Activity Recognition API.
- **Mapa:** ilustrativo (`RouteMapView`). Na versão final: mapa real com o percurso gravado.
- **Amigos:** a liga mostra todas as pessoas registadas no projeto Firebase (para a turma chega).
  Pedidos de amizade ficam para uma versão seguinte.
- **Fatores de emissão** (g CO₂/km): a pé e bicicleta 0, transportes públicos 60, carro 170 —
  valores médios aproximados, em `domain/TransportMode`.
