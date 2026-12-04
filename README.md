# Missão Marte — projeto final

## Versão final e download

A branch de entrega é **main**, com a evolução de `develop` integrada em 04/12/2026 e histórico preservado.

- [Baixar o jogo desktop e o APK Android](https://github.com/paulo-edvandro/missao-marte-unifor/releases/tag/entrega-2026-12-04). No Windows, extraia o ZIP e abra `bin/desktop.bat`; requer Java 17. O modo convidado funciona sem servidor.
- [Relatório técnico atualizado em PDF](output/pdf/relatorio-final.pdf) e [Markdown](docs/relatorio-final.md).
- [Orientações de envio e validação da versão final](docs/entrega-ava-04-12.md).

A versão atual inclui passageiros por profissão, perigos em tempo real e disparos no modo difícil. Essas mudanças de 04/12 são intencionais e estão documentadas no README da Fase 7. A preparação de Render/PostgreSQL não comprova publicação em nuvem.

Jogo acadêmico em Java da equipe Lucas, Emerson e Paulo. O cliente atual é a [Fase 7](exercicio10/fases/fase-07-evolucao-livre/README.md): libGDX com núcleo compartilhado, executáveis desktop e Android e uma regra de ritmo progressivo dos perigos. A API Spring Boot da [Fase 5](exercicio10/fases/fase-05-servidor-ranking/servidor/README.md) oferece cadastro, login, partidas, histórico e ranking. O jogo pode ser usado como convidado sem a API.

## Começar

É necessário JDK 17 e acesso às dependências Gradle. Para o APK, configure também o Android SDK (plataforma 35). No PowerShell, a partir da raiz deste repositório:

```powershell
cd exercicio10/fases/fase-07-evolucao-livre
.\gradlew.bat :core:test :desktop:build --console=plain
.\gradlew.bat :desktop:run --console=plain
# Com Android SDK configurado:
.\gradlew.bat :android:assembleDebug --console=plain
```

Para usar conta e ranking online, inicie a API em outro terminal:

```powershell
cd exercicio10/fases/fase-05-servidor-ranking/servidor
.\gradlew.bat clean build --console=plain
.\gradlew.bat bootRun --console=plain
```

Confira `http://127.0.0.1:8080/api/saude`. No desktop essa é a URL inicial. No emulador Android use `http://10.0.2.2:8080` em **Conta / Ranking → Servidor**. Em celular físico, configure o IP do computador na mesma rede e consulte as condições de rede em [DEPLOY.md](exercicio10/fases/fase-05-servidor-ranking/servidor/DEPLOY.md). O endereço salvo no aplicativo prevalece sobre `MISSAOMARTE_API_URL`.

## Fases e documentação

| Fase | Entrega preservada |
| --- | --- |
| 1 | [Refatoração](exercicio10/fases/fase-01-refatoracao/README.md) |
| 2 | [Gradle e testes](exercicio10/fases/fase-02-gradle/README.md) |
| 3 | [libGDX](exercicio10/fases/fase-03-libgdx/README.md) |
| 4 | [Interface gráfica](exercicio10/fases/fase-04-interface-grafica/README.md) |
| 5 | [API e cliente integrado](exercicio10/fases/fase-05-servidor-ranking/README.md) |
| 6 | [Android](exercicio10/fases/fase-06-android/README.md) |
| 7 | [Melhoria e cliente atual](exercicio10/fases/fase-07-evolucao-livre/README.md) |

- [Contrato da API](exercicio10/fases/fase-05-servidor-ranking/docs/contrato-api.md), [requisições de exemplo](exercicio10/fases/fase-05-servidor-ranking/servidor/requests.http) e [configuração da API](exercicio10/fases/fase-05-servidor-ranking/servidor/DEPLOY.md).
- [Planejamento](exercicio10/fases/fase-07-evolucao-livre/docs/fase-07-planejamento.md) e [implementação](exercicio10/fases/fase-07-evolucao-livre/docs/fase-07-melhoria.md) da melhoria.
- [Relatório final](docs/relatorio-final.md), [roteiro de demonstração](docs/demonstracao.md) e [validação/retrospectiva](docs/fechamento-mm15.md).
- [Origem e autoria histórica](docs/origem-e-contribuicoes.md), [decisões iniciais](docs/decisoes.md) e [plano original](docs/plano-de-trabalho.md). Esses documentos registram etapas anteriores; o estado executável atual está nesta página e no README da Fase 7.

## Limites

O servidor usa H2 em arquivo e exige segredo JWT externo e persistente para manter sessões entre reinícios. O cliente não garante reenvio de uma partida se a conexão cair depois da gravação no servidor. Testes headless e build Android não substituem inspeção visual em aparelho. A matriz de evidências e as verificações mais recentes estão em [fechamento-mm15.md](docs/fechamento-mm15.md).
