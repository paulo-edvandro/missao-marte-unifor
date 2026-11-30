Atualizacao em 30/11/2026: o cliente real da Fase 4 foi localizado e evoluido em [cliente/](../cliente/README.md). Consulte o [registro atual de integracao](validacao-integracao-2026-11-30.md). As secoes abaixo preservam o estado historico de 28/11/2026; nao representam a disponibilidade atual das branches. Revisao humana continua pendente.

---

# Integração — dependência externa

## Estado observado

Em 28/11/2026, o inventário local e as branches remotas acessíveis não continham cliente da Fase 4 da equipe. O remoto tinha somente main no commit documental b763e7fc089a5ecaffad183ae1f51cc3fc65300f. MM-09 não está concluída. Chamadas MockMvc ou HTTP direto são testes do servidor, não integração libGDX.

## Material necessário dos colegas

Lucas precisa disponibilizar a Fase 4 executável: build/settings e Wrapper do cliente, módulos domain/application/infrastructure, serviço de jogo, tipos de dificuldade/resultado, evento ou retorno de término com pontuação, duração e movimentos, além dos testes do domínio. Emerson precisa disponibilizar módulo gdx, telas de entrada/jogo/fim/ranking/histórico e launcher com configuração de endereço. Os nomes concretos desses arquivos ainda não existem na base consultada; serão identificados quando o cliente for entregue, sem inventá-los.

## Sequência de conexão

1. Registrar commit da Fase 4 e hashes do domínio; preservar essa fase e evoluir uma cópia para cliente/ na Fase 5.
2. Criar porta de serviço assíncrona em application para cadastrar, entrar, enviar partida, ranking e histórico. Tipos e callbacks sem libGDX. Token somente em memória, oculto em toString.
3. Adaptador em gdx com Gdx.net.sendHttpRequest, timeout e cabeçalhos JSON/Bearer. Conversor separado JsonWriter/JsonReader, sem concatenação manual. Todos os callbacks passam por Gdx.app.postRunnable antes de alterar UI.
4. Ligar telas com estados carregando/pronto/erro, bloqueio de envio simultâneo e retry explícito. POST não é idempotente: falha de rede após gravação pode gerar duplicata ao repetir.
5. Login usa nome da conta; convidado mantém jogo e ranking locais. Enviar VITORIA e DERROTA, nunca abandono. Não enviar usuário/data como autoridade.
6. Em 401 descartar sessão e voltar a convidado. Servidor desligado não derruba o jogo. Erro exibido vem de ProblemDetail ou mensagem segura, nunca corpo bruto.
7. Endereço configurável no launcher; explicar localhost do emulador/aparelho conforme DEPLOY.md.

## Evidências que ainda faltam

Testes do conversor com aspas, barras, números negativos, arrays vazios e token ausente, sem rede/janela/OpenGL; thread dos callbacks; timeout/servidor desligado; 401; login/convidado; vitória/derrota/abandono; telas; domínio com hashes iguais; ausência de com.badlogic em domain/application/infrastructure. Registrar commits e execução real conjunta. Não executar nem atribuir essas verificações à presente entrega.

Contrato pronto: [contrato-api.md](contrato-api.md). Responsabilidade de Paulo: comunicação e pontos de conexão na base real; Emerson apoia telas, Lucas garante arquitetura e regras. Nenhuma mensagem foi enviada ao grupo nesta execução.
