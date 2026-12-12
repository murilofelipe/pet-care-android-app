# ADR 003 — Lembretes de saúde locais (WorkManager), sem FCM

- Status: aceita
- Data: 2026-12-12
- Issue: #6

## Contexto

O tutor precisa ser avisado de vacina ou retorno vencido ou prestes a vencer sem abrir
o app. O backend já expõe `GET /api/v1/pets/health/upcoming`; push por FCM exigiria
projeto Firebase, tokens de dispositivo no sition-web e um disparador no servidor.

## Decisão

Lembrete **local**: um `PeriodicWorkRequest` diário (`enqueueUniquePeriodicWork`, `KEEP`,
rede conectada) consulta o `upcoming` e notifica o que venceu ou vence em até 3 dias.

- Agenda com sessão ativa e cancela sem sessão (login, logout e 401 passam pelo
  `SessionViewModel`). Sem token, o worker termina com sucesso sem notificar.
- Cada aviso é emitido uma vez por `recordId` + `nextDueDate` (SharedPreferences);
  remarcar a próxima dose gera um aviso novo, e chaves que saíram da lista são apagadas.
- `POST_NOTIFICATIONS` é pedida em contexto, na tela Próximas doses. Se negada, o app
  segue normal, a tela diz em texto que os lembretes estão desligados e os avisos não
  são consumidos (aparecem quando o usuário religar).
- O worker é injetado pelo Hilt (`hilt-work`); o inicializador padrão do WorkManager é
  removido no manifesto e o `Application` fornece o `HiltWorkerFactory`.

## Consequências

- Sem backend novo e sem infraestrutura de push; funciona offline até o próximo ciclo.
- O Android escolhe a hora exata (janela de ~24 h) e pode adiar em modo de economia.
- Só avisa neste aparelho e depende de o app ter sido aberto logado ao menos uma vez.

## Alternativa descartada por ora

FCM com disparo pelo servidor: resolve hora exata e vários aparelhos, mas é mudança de
contrato nos dois repositórios. Segue no backlog (Fase 3).
