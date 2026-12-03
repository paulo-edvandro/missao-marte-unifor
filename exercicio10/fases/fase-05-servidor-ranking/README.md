# Fase 5 — API e integração do cliente

A API Spring Boot de Paulo é independente do cliente libGDX. Ela oferece cadastro, autenticação JWT, registro de partidas, histórico e ranking em H2. O [cliente da Fase 5](cliente/README.md) integrou conta, envio de resultado e consultas; as Fases 6 e 7 reutilizam essa integração. A versão executável mais recente é a [Fase 7](../fase-07-evolucao-livre/README.md).

## Guias

- [Executar e testar o servidor](servidor/README.md), [configurar dados/rede/segredo](servidor/DEPLOY.md) e [requisições de exemplo](servidor/requests.http).
- [Contrato HTTP](docs/contrato-api.md) e [tutorial da Fase 5](docs/fase-05-tutorial.md).
- [Cliente desktop integrado](cliente/README.md) e [evidências da integração](docs/validacao-integracao-2026-11-30.md).
- [Guia de estudo](docs/guia-estudo-paulo.md), [validação histórica do servidor](docs/validacao-servidor.md), [matriz histórica](docs/matriz-evidencias.md) e [progresso](docs/progresso-paulo.md).

Os registros datados preservam o estado observado em cada etapa. Para resultados atuais da entrega, consulte o [fechamento da MM-15](../../../docs/fechamento-mm15.md).
