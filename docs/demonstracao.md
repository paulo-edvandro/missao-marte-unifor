# Roteiro de demonstração — 10 a 15 minutos

**Versão:** Fase 7. Use dados fictícios. Prepare JDK 17, cliente desktop, API e conexão local antes da apresentação. Não exiba segredo JWT nem token. Se o servidor não estiver disponível, mostre primeiro o modo convidado e depois os registros de teste da API.

| Tempo | Ação ao vivo | Explicação |
| --- | --- | --- |
| 0:00–1:30 | Abrir README e as pastas das Fases 1–7. | Evolução preservada; Java, Gradle, libGDX, Spring Boot e Android. |
| 1:30–4:30 | Abrir Fase 7 no desktop, iniciar partida como convidado, mover e embarcar. | Núcleo compartilhado, regras sem servidor, controle de nave/passagem/perigos. |
| 4:30–6:30 | Mostrar contador de turnos e ritmo no HUD; prosseguir até turno 8 se a partida permitir. | A regra passa de 1 para 2 passos no turno 8 e até 3 no 16. Mostrar `RitmoDosPerigos`, `RitmoProgressivo` e teste de regressão do embarque sem passageiro. |
| 6:30–9:30 | Abrir Conta / Ranking, escolher servidor local, cadastrar/entrar com usuário fictício; consultar ranking ou histórico. | Cliente e API separados; JWT; HTTP assíncrono; resultado só é enviado para partida iniciada autenticada. |
| 9:30–11:30 | Mostrar `/api/saude`, contrato HTTP e teste smoke. | Servidor Spring Boot, H2, persistência após reinício e limites do modo online. |
| 11:30–13:00 | Mostrar APK/execução no emulador e testes do GitHub Actions, se a execução da MM-15 tiver passado. | `core` compartilhado entre desktop e Android; distinguir build, emulador e celular físico. |
| 13:00–15:00 | Concluir com relatório, limitações e perguntas. | Fases preservadas, próximos passos e participação registrada. |

## Preparação técnica

Em um terminal, a partir de `exercicio10/fases/fase-05-servidor-ranking/servidor/`:

```powershell
.\gradlew.bat bootRun --console=plain
```

Em outro, a partir de `exercicio10/fases/fase-07-evolucao-livre/`:

```powershell
$env:MISSAOMARTE_API_URL = 'http://127.0.0.1:8080'
.\gradlew.bat :desktop:run --console=plain
```

Confirme `http://127.0.0.1:8080/api/saude` no navegador. No menu desktop, selecione dificuldade com `1`, `2` ou `3`, inicie com `Enter`, mova com setas/`WASD`, embarque com `C`/espaço/`Enter`, abra Conta / Ranking com `F1`. Use uma conta de teste nova. A API precisa estar acessível para o trecho online; o jogo offline não precisa dela.

## Reserva se a demonstração ao vivo falhar

Mostre o [relatório](relatorio-final.md), o [fechamento com links de CI](fechamento-mm15.md), o contrato HTTP e a documentação da MM-12. Declare qual operação falhou e não apresente uma captura ou teste anterior como execução ao vivo. A regra progressiva pode ser demonstrada também pelo teste `RitmoProgressivoTest` e pelo resultado da suíte.
