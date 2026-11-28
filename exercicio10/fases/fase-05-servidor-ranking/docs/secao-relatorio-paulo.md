# Seção proposta para o relatório da equipe — Paulo

Paulo responde pelo servidor Spring Boot e pela futura integração cliente–API. A implementação desta branch foi desenvolvida com assistência do Codex, com decisões e verificações registradas; não deve ser apresentada como código escrito ou dominado integralmente pelo aluno sem revisão e estudo. Autoria histórica da entrega anterior permanece em docs/origem-e-contribuicoes.md na raiz. Nenhuma contribuição de Lucas ou Emerson foi substituída ou atribuída a Paulo.

O servidor é um build independente em Java 17, Spring Boot 4.1.2 e Gradle Wrapper 9.8.2. Expõe cadastro, autenticação JWT, registro de partidas, histórico individual e ranking Top 10. DTOs separam o contrato HTTP das entidades JPA; BCrypt protege senhas; a constraint do banco garante unicidade normalizada; H2 usa arquivo em desenvolvimento e memória nos testes. O ranking seleciona uma vitória positiva por jogador, com os desempates exigidos.

As evidências de testes, processo real e limitações estão em validacao-servidor.md e matriz-evidencias.md. Existe uma incompatibilidade observada entre o pedido de JUnit 5 e a versão Spring exigida; Jupiter gerenciado pelo Boot foi mantido, com registro explícito. Não houve aprovação do professor para essa divergência.

A base cliente da Fase 4 não estava disponível. Assim, MM-09 e a demonstração visual permanecem dependentes dos colegas. Foram preparados contrato, exemplos e roteiro de ligação, sem fabricar cliente nem atribuir testes HTTP à integração libGDX. Configuração de rede, Dockerfile e DEPLOY preparam a parte do servidor para a Fase 6, sem execução Android ou publicação em nuvem.

Limitações: pontuação declarada pelo cliente não constitui prova antifraude; faltam rate limiting, revogação/renovação de token, idempotência e infraestrutura HTTPS. ddl-auto=update é configuração acadêmica, não estratégia de migração de produção. Revisão por integrante, execução em outra máquina e compreensão oral de Paulo ainda precisam ser demonstradas. Esta seção deve ser integrada ao relatório de 2–4 páginas da equipe, sem concluir sobre fases dos colegas não verificadas.
