**Português** · [English](README.en.md)

# 🐾 PetCare — Gestão de pets para casas e apartamentos

O **PetCare** é um aplicativo Android (Kotlin + Jetpack Compose) para tutores
de pets, complementar ao **Sition Web** (SaaS de gestão rural). O app **não tem
backend próprio**: consome a mesma API REST do Sition Web, reaproveitando a
entidade `Animal` com vínculo direto ao usuário — sem propriedade rural.

## 🚀 Funcionalidades (Fase 1 — Core)

- **Autenticação**: login com e-mail/usuário + senha (JWT do Sition Web). O
  cadastro de conta continua no Sition Web (exige código de ativação).
- **Pets**: cadastro, edição, listagem e exclusão (nome, espécie, raça, sexo,
  nascimento, peso, foto, observações).
- **Vacinação**: tipo, data de aplicação, próxima dose, lote, local/vet
  responsável, custo.
- **Medicação**: nome, dosagem, frequência, início/fim do tratamento.
- **Utensílios/Ração**: itens com categoria, marca, quantidade e data prevista
  de reposição (alerta visual quando próxima).
- **Financeiro**: gastos por categoria com total do mês e marcação de
  recorrência.
- **Acesso do veterinário**: o tutor concede acesso por e-mail
  (`VetAnimalAccess`); o veterinário vê os pets compartilhados na aba
  "Como vet" e registra vacinas/medicações.
- **Cache offline**: Room espelha os dados da API; o último estado sincronizado
  fica disponível sem rede.

## 🛠️ Stack

Kotlin 2.3 · Jetpack Compose (Material 3) · MVVM (ViewModel + StateFlow) ·
Hilt · Retrofit + OkHttp + kotlinx.serialization · Room · DataStore · Coil.
Build: Gradle 9.4.1 + AGP 8.13.2 + KSP.

Documentação detalhada: [`docs/architecture/current.md`](docs/architecture/current.md) ·
[`docs/adr/001-pet-sem-propriedade.md`](docs/adr/001-pet-sem-propriedade.md) ·
[`docs/sition-web-changes.md`](docs/sition-web-changes.md) (mudanças no backend) ·
[`docs/backlog.md`](docs/backlog.md) (backlog priorizado).

## ⚙️ Como rodar

1. **Backend** (repo `sition-web`): suba o docker-compose e o backend Spring —
   a migration `V12__petcare_core.sql` cria as tabelas do PetCare.
2. **App**: abra no Android Studio e rode no emulador, ou:

   ```bash
   ./gradlew installDebug
   ```

   O build **debug** aponta para `http://127.0.0.1:8080/` através do túnel do
   adb — antes de testar (emulador **ou** aparelho físico via USB/adb Wi-Fi),
   rode:

   ```bash
   adb reverse tcp:8080 tcp:8080
   ```

   > O túnel se desfaz quando o aparelho desconecta do adb ou reinicia —
   > basta rodar o comando de novo. O **release** aponta para
   > `https://sition.murilofelipe.com/`. Ajuste em `app/build.gradle.kts`
   > (`API_BASE_URL`) se necessário.
3. Faça login com um usuário existente do Sition Web.

## 🧪 Testes e CI

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug   # o mesmo que o CI roda
./gradlew connectedDebugAndroidTest                   # instrumentado (precisa de emulador/aparelho)
```

- Unitários (`app/src/test`): ViewModels de login, pets e gastos (MockK +
  coroutines-test), mapeamentos DTO → entity e `AuthInterceptor`.
- Instrumentado (`app/src/androidTest`): login → lista de pets contra um
  `MockWebServer`, com Room em memória.
- CI (`.github/workflows/quality.yml`): `assembleDebug`, lint e testes
  unitários em PR e push para `develop`, `beta` e `main`.
- **Sessão expirada:** um 401 em chamada autenticada faz o `AuthInterceptor`
  avisar o `SessionViewModel`, que limpa token e cache local e volta ao login.

## 📂 Estrutura

```text
app/src/main/kotlin/com/murilo/petcare/
├── di/            # Hilt (Retrofit, OkHttp, Room)
├── data/
│   ├── auth/      # TokenStore (DataStore) + AuthInterceptor (JWT)
│   ├── remote/    # PetCareApi + DTOs (contratos do Sition Web)
│   ├── local/     # Room (cache offline)
│   └── repository/
├── ui/
│   ├── login/ · home/ · pets/ · supplies/ · expenses/ · vet/
│   ├── navigation/ · session/ · common/ · theme/
└── MainActivity.kt
```

## 📍 Roadmap

1. **Fase 2 — Conexões externas**: pet shops, adestramento, praças, comunidade.
2. **Notificações/alarmes** (via Sition Web) para próximas doses e reposição.
3. **Receita médica estruturada** sincronizada do Sition Web.
4. Upload real de foto (câmera/galeria) e cadastro dentro do app.

## 🌿 Fluxo de branches

Branches a partir de `develop`; PR de volta para `develop`, com Conventional Commits em
pt-BR. A `main` só recebe merge da `develop`. O CI (GitHub Actions) roda qualidade,
cobertura e duplicação em cada PR.

---
Desenvolvido por Murilo Silva Felipe 🌿
