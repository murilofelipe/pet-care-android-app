# ADR 002 — Foto do pet guardada só no aparelho

- Status: aceita
- Data: 2026-12-11
- Issue: #4 (fatia 2)

## Contexto

O backend (sition-web) não tem upload de foto de pet: o DTO só carrega `photoUri`,
uma string livre (na prática uma URL externa digitada à mão). O app precisa de uma foto
de verdade no formulário, na lista e no detalhe, sem esperar mudança de contrato.

## Decisão

A foto é **local**, sem sincronizar:

- Escolhida com o photo picker (`ActivityResultContracts.PickVisualMedia`), sem permissão
  de armazenamento.
- Copiada para `filesDir/pets/<petId>.jpg`, com o lado maior reduzido a 1024 px e JPEG
  qualidade 85. Não guardamos a URI do picker (é de terceiro e expira).
- Exibida com Coil: arquivo local > `photoUri` antigo do backend > ícone de pata.
- O arquivo é apagado ao excluir o pet. O campo `photoUri` do DTO não é alterado.

## Consequências

- Trocar de aparelho, reinstalar o app ou limpar os dados **perde a foto**; o backend
  não sabe dela.
- O vet com acesso compartilhado não vê a foto do tutor (ela não sai do aparelho).
- Sem custo de armazenamento ou de banda no servidor; sem mudança nos dois repos.

## Alternativa descartada por ora

Upload ao sition-web (endpoint multipart + storage + campo de foto no pet). Resolve
troca de aparelho e visão do vet, mas é mudança de contrato nos dois repos. Fica para
uma issue futura; ao implementá-la, a foto local vira cache.
