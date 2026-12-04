# Missão Marte Unifor - relatório técnico final

**Data:** 04/12/2026
**Código de referência:** `77371473a8e9c1708df5c6db13673ed7f880e7d9`
**Equipe:** Lucas, Emerson e Paulo

## 1. Evolução e arquitetura

### Escopo e versão

Missão Marte Unifor - Projeto e Arquitetura de Sistemas. Equipe: Lucas, Emerson e Paulo. Grupo no AVA: Grupo09-2026-Interpreter. Relatório atualizado em 04/12/2026. A entrega contém as sete fases de evolução, do console ao cliente libGDX para desktop/Android, e uma API Spring Boot independente. A versão final incorpora os ajustes de 04/12; não corresponde apenas à versão descrita no fechamento histórico de 03/12.

### Organização do código

As fases estão em exercicio10/fases/. A Fase 2 executa o console com Gradle; a Fase 7 é o cliente atual. No core, dominio contém nave, missão, passageiros, perigos e projéteis; aplicacao coordena sessão, ações, tempo e pontuação; ranking define o armazenamento; gdx apresenta telas e controles; infra/online comunica com a API. Desktop e Android inicializam o mesmo core. O servidor da Fase 5 tem build próprio e não depende do cliente.

### Fluxo concreto

DesktopLauncher ou AndroidLauncher inicia MissaoMarteGame. TelaPartida recebe entrada e encaminha ações a SessaoPartida, que altera Missao e expõe o estado para apresentação. No fluxo online, TelaConta usa ContaOnline, o contrato ServicoOnline e ApiHttp. As respostas de rede retornam à thread do libGDX antes de alterar a interface. O modo convidado e o ranking local funcionam sem API.

### Separação e ciclo de vida

As regras ficam em classes Java testáveis sem OpenGL. Telas e adaptadores cuidam de entrada, renderização e recursos libGDX; create, render, resize e dispose organizam a criação, atualização, redimensionamento e liberação. Os recursos visuais/sonoros são locais; a fonte Rajdhani acompanha licença OFL e o hangar foi gerado com IA, conforme documentação de assets.

### Histórico e rastreabilidade

As fases anteriores foram preservadas. O material de origem e as contribuições históricas estão em docs/origem-e-contribuicoes.md. O código e o histórico Git são a referência para autoria e datas; este relatório não reconstitui artificialmente sprints nem comprova apresentação oral ou envio ao AVA.

## 2. Princípios, padrões e melhoria

### SOLID e GRASP no código

A separação entre SessaoPartida, Missao, telas e adaptadores aplica responsabilidade única e alta coesão. SessaoPartida coordena o caso de uso, enquanto Missao conhece o estado do jogo, exemplos de Controller e Information Expert do GRASP. Interfaces como RitmoDosPerigos e ServicoOnline reduzem acoplamento e permitem trocar políticas e transporte em testes, aplicando inversão de dependência.

### Políticas substituíveis e testes

RitmoProgressivo implementa RitmoDosPerigos: passos(turno) cresce a cada oito turnos, limitado a três. Essa política é injetada na sessão, caracterizando Strategy. Relogio e Random controlados tornam os testes determinísticos. ContaOnline depende do contrato de serviço, enquanto ApiHttp faz HTTP/JSON; os testes podem usar implementação simulada.

### Melhoria da Fase 7

O ritmo progressivo foi a evolução livre original. A versão atual também tem menu de hangar, ajuda integrada, orientação de resgate, pausa e visuais distintos para ASTRONAUTA, ENGENHEIRO e PROFESSOR. TipoPassageiro pertence ao domínio, e GeradorSprites/VisualMarte cuidam da representação. A sobrecarga de Passageiro preserva compatibilidade com chamadas anteriores.

### Alteração intencional de comportamento

A partir dos ajustes de 04/12, os perigos também se movem em tempo real por SessaoPartida.atualizar(deltaSegundos), inclusive quando a nave fica parada. A sessão acumula tempo e detecta colisão; a tela limita delta a 0,1 s e congela a simulação na pausa. Portanto a versão atual não deve ser apresentada como exclusivamente por turnos. Na dificuldade DIFICIL há projéteis mirados, com limite de seis ativos e proteção na base.

### Cobertura da evolução

Os testes atuais incluem RitmoProgressivoTest, SessaoPartidaRitmoTest, SessaoPartidaTempoRealTest, ProjetilBulletHellTest e testes de perfis visuais/pausa. O embarque sem passageiro não deve consumir turno. As regras novas continuam no domínio/aplicação; renderização, cores, texturas e feedback ficam na camada gdx. Mudanças posteriores ao prazo original estão identificadas como realizadas em 04/12.

## 3. API, execução e validação

### Contrato e segurança

A API disponibiliza POST /api/usuarios, POST /api/auth/login, POST /api/partidas, GET /api/partidas/minhas, GET /api/ranking e GET /api/saude. Cadastro, login e saúde são públicos; partidas, histórico e ranking exigem JWT. BCryptPasswordEncoder gera hash das senhas, e SegurancaConfig valida JWT. DTOs como Credenciais, NovaPartida e PartidaResposta evitam expor entidades JPA. Bean Validation e ErrosApi tratam entradas inválidas e erros.

### Persistência e configuração

O padrão local é H2 em arquivo. MISSAOMARTE_DADOS define o diretório persistente; PORT define a porta e MISSAOMARTE_JWT_SEGREDO deve receber um segredo externo estável de pelo menos 32 bytes UTF-8 para manter tokens após reinício. Sem segredo externo, é usada chave temporária. render.yaml, Dockerfile e driver PostgreSQL preparam hospedagem; isso não comprova deploy real nem validação PostgreSQL.

### Como reproduzir

Requisito: JDK 17. Na pasta fase-07-evolucao-livre, executar gradlew.bat :core:test :desktop:build e gradlew.bat :desktop:run. Na pasta fase-05-servidor-ranking/servidor, executar gradlew.bat build e gradlew.bat bootRun. Conferir /api/saude na porta 8080. Android requer SDK 35 e :android:assembleDebug. Instruções completas acompanham o código e este pacote.

### Evidência verificada nesta preparação

A execução GitHub Actions 47276840171 foi consultada em 04/12 e terminou com sucesso: testes/build desktop e Android, testes/build da API, instalação e abertura no emulador API 35. O commit e53b659 tem a mesma árvore de código do merge 7737147 trazido para main. O APK deste pacote foi baixado desse workflow; capturas e log do CI acompanham a entrega. Contagens documentadas no PR #31: 134 testes do cliente (133 aprovados e um opt-in ignorado) e 69 testes do servidor; esses números são registros do PR, não uma nova contagem local.

### Limite da comprovação

Abertura em emulador, teste headless, compilação e integração HTTP são evidências diferentes. O CI citado comprova os passos executados pelo workflow; não comprova partida Android completa, celular físico, demonstração oral, carga, deploy ou upload. O teste ServidorRealTest é opt-in; ignorá-lo na suíte padrão não demonstra comunicação real com servidor. Os logs locais anexos registram separadamente o resultado desta preparação.

## 4. Dificuldades, participação e entrega

### Limitações técnicas

O servidor aceita a pontuação informada pelo cliente e não executa a lógica da partida para verificar legitimidade. Não há antifraude nem idempotência global: uma resposta perdida após um POST pode deixar o resultado gravado sem confirmação. H2 em arquivo não é solução para múltiplas réplicas. PostgreSQL e Render foram preparados em código, sem comprovação de publicação. Retrato no desktop não substitui teste em aparelho Android.

### Dificuldades e melhorias futuras

A execução independente de cliente/API exige configurar duas aplicações e o endereço correto: 127.0.0.1 no desktop, 10.0.2.2 no emulador e IP da rede em celular físico. O endereço pode ser alterado na tela Conta / Ranking. Próximos passos: validar uma partida completa em celular, testar integração Android-API na versão atual, adicionar idempotência, migrações e backup, medir carga e validar HTTPS/PostgreSQL em hospedagem.

### Participação registrada

Lucas: arquitetura/regras, Gradle e melhoria progressiva (MM-01 a MM-03 e MM-13/MM-14). Emerson: libGDX, interface, Android (MM-04 a MM-06, MM-10/MM-11) e ajustes pós-banca apresentados no PR #31. Paulo: API e integração (MM-07 a MM-09), validação Android (MM-12), coordenação documental e fechamento (MM-15). A atribuição refere-se às issues/PRs e não presume autoria exclusiva de cada linha. Houve assistência de IA; a equipe deve explicar e revisar o trabalho.

### Gestão e datas reais

O fechamento histórico registra funcionalidades concluídas após a meta de 29/11. O PR #31 acrescenta ajustes em 04/12. O Project contém issues com responsáveis e marcos; na consulta atual está privado, e a issue #15 continua aberta. O professor precisa de acesso ao quadro ou de visibilidade pública definida pelo proprietário. A exportação do Kanban incluída é um retrato, não substitui o histórico vivo. O prazo informado no AVA já está vencido; esta preparação não confirma aceitação de envio tardio.

### Referências e ações externas

Repositório final: https://github.com/paulo-edvandro/missao-marte-unifor. Project: https://github.com/users/paulo-edvandro/projects/4. CI atual: https://github.com/paulo-edvandro/missao-marte-unifor/actions/runs/47276840171. Histórico anterior: https://github.com/paulo-edvandro/projeto_marte_missao. A entrega requer links e relatório PDF ou Markdown; o ZIP de código e executáveis é complemento. Ainda é necessário efetivar o envio no AVA, garantir acesso do professor ao Project e registrar a demonstração conforme orientação docente.
