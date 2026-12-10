# Changelog

All notable changes to this project will be documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.2.0] - 2026-12-10
### Added
- **PetCare Fase 1, integrada ao backend do Sition Web** (`/api/v1/pets`): login por e-mail ou usuário com JWT e sessão em DataStore; CRUD de pets por tutor (foto, espécie, raça, sexo, nascimento, peso, observações); registro e histórico de vacinação e de medicação; concessão e revogação de acesso do veterinário por e-mail (aba "Como vet"); utensílios e ração; gastos por categoria, com recorrência e total do mês. Cache offline em Room.
- **Testes e CI**: testes unitários (`LoginViewModel`, `PetListViewModel`, `ExpensesViewModel`, mapeamentos DTO para entidade e `AuthInterceptor`), teste instrumentado de login até a lista de pets com `MockWebServer` e workflow de CI (build debug, lint e testes, JDK 21) além da checagem de duplicação por `jscpd`.
- Arquivo de exemplo para as variáveis locais de cada desenvolvedor (o arquivo real fica fora do git).
### Changed
- O protótipo em memória foi substituído pelo app integrado ao backend (Hilt, Retrofit/OkHttp, kotlinx.serialization, Room e Navigation Compose).
- A base URL de debug aponta para `127.0.0.1:8080` via `adb reverse tcp:8080 tcp:8080`, o que funciona em emulador e em aparelho físico; cleartext liberado para `127.0.0.1` e `localhost` no `network_security_config`.
### Fixed
- Um 401 em chamada autenticada agora faz logout automático (limpa token e cache) e volta ao login, em vez de deixar a sessão expirada travada.

## [0.1.0] - 2026-07-05
### Added
- Core features: JWT Authentication, Pet CRUD, Vaccination & Medication registries, Veterinary Access, Utensils/Petfood manager, Financial entries and Room offline database cache.
