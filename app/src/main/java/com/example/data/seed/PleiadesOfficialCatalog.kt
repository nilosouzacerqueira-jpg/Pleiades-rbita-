package com.example.data.seed

import com.example.data.model.CurriculumSkill
import com.example.data.model.Experience
import com.example.data.model.ResourceMatchResult
import com.example.data.model.ResourceMatchStatus
import com.example.data.model.SchoolResource
import com.example.data.model.SubscriptionPlan
import com.example.data.model.ThematicCollection

object PleiadesOfficialCatalog {

    val resourceCategories: List<String> = listOf(
        "Computadores",
        "Notebooks",
        "Tablets",
        "Kits de robótica",
        "LEGO educacional",
        "Arduino",
        "micro:bit",
        "Sensores",
        "Impressoras 3D",
        "Máquinas de corte",
        "Materiais recicláveis",
        "Papelaria",
        "Laboratórios",
        "Espaços maker",
        "Recursos audiovisuais",
        "Recursos de acessibilidade",
        "Outros"
    )

    val computingAxes: List<String> = listOf(
        "Pensamento Computacional",
        "Mundo Digital",
        "Cultura Digital"
    )

    val thematicPresets: List<String> = listOf(
        "Pensamento Computacional",
        "Cultura Maker",
        "Inclusão",
        "Educação Ambiental",
        "Matemática Aplicada",
        "Cultura Digital",
        "Interdisciplinaridade"
    )

    val officialSkills: List<CurriculumSkill> = listOf(
        CurriculumSkill(
            id = "EF01CO01",
            code = "EF01CO01",
            officialText = "Organizar objetos físicos ou digitais considerando diferentes características para esta organização, explicitando semelhanças (padrões) e diferenças.",
            stage = "Ensino Fundamental I",
            gradeRange = "1º Ano",
            area = "Computação",
            subject = "Computação",
            computingAxis = "Pensamento Computacional",
            knowledgeObject = "Organização de objetos",
            sourceDocument = "BNCC Computação — Complemento (Resolução CNE/CEB nº 1/2022)",
            sourceSection = "Ensino Fundamental — Anos Iniciais",
            validationStatus = "validada"
        ),
        CurriculumSkill(
            id = "EF03CO02",
            code = "EF03CO02",
            officialText = "Criar e simular algoritmos representados em linguagem oral, escrita ou pictográfica, que incluam sequências e repetições simples com base em instruções predefinidas ou criadas, analisando como a precisão da instrução impacta na execução do algoritmo.",
            stage = "Ensino Fundamental I",
            gradeRange = "3º Ano",
            area = "Computação",
            subject = "Computação",
            computingAxis = "Pensamento Computacional",
            knowledgeObject = "Algoritmos com repetições simples",
            sourceDocument = "BNCC Computação — Complemento (Resolução CNE/CEB nº 1/2022)",
            sourceSection = "Ensino Fundamental — Anos Iniciais",
            validationStatus = "validada"
        ),
        CurriculumSkill(
            id = "EF05CO03",
            code = "EF05CO03",
            officialText = "Realizar operações de negação, conjunção e disjunção sobre sentenças lógicas e valores 'verdadeiro' e 'falso'.",
            stage = "Ensino Fundamental I",
            gradeRange = "5º Ano",
            area = "Computação",
            subject = "Computação",
            computingAxis = "Pensamento Computacional",
            knowledgeObject = "Lógica computacional",
            sourceDocument = "BNCC Computação — Complemento (Resolução CNE/CEB nº 1/2022)",
            sourceSection = "Ensino Fundamental — Anos Iniciais",
            validationStatus = "validada"
        ),
        CurriculumSkill(
            id = "EF06CO01",
            code = "EF06CO01",
            officialText = "Classificar informações, agrupando-as em coleções (conjuntos) e associando cada coleção a um 'tipo de dado'.",
            stage = "Ensino Fundamental II",
            gradeRange = "6º Ano",
            area = "Computação",
            subject = "Computação",
            computingAxis = "Pensamento Computacional",
            knowledgeObject = "Tipos de dados",
            sourceDocument = "BNCC Computação — Complemento (Resolução CNE/CEB nº 1/2022)",
            sourceSection = "Ensino Fundamental — Anos Finais",
            validationStatus = "validada"
        ),
        CurriculumSkill(
            id = "EF08CO04",
            code = "EF08CO04",
            officialText = "Construir soluções computacionais de problemas de diferentes áreas do conhecimento, de forma individual e colaborativa, selecionando as estruturas de dados adequadas (registros, matrizes listas e grafos), aperfeiçoando e articulando saberes escolares.",
            stage = "Ensino Fundamental II",
            gradeRange = "8º Ano",
            area = "Computação",
            subject = "Computação",
            computingAxis = "Pensamento Computacional",
            knowledgeObject = "Programação e Estruturas de Dados",
            sourceDocument = "BNCC Computação — Complemento (Resolução CNE/CEB nº 1/2022)",
            sourceSection = "Ensino Fundamental — Anos Finais",
            validationStatus = "validada"
        ),
        CurriculumSkill(
            id = "EF07CO07",
            code = "EF07CO07",
            officialText = "Identificar problemas de segurança cibernética e experimentar formas de proteção.",
            stage = "Ensino Fundamental II",
            gradeRange = "7º Ano",
            area = "Computação",
            subject = "Computação",
            computingAxis = "Mundo Digital",
            knowledgeObject = "Segurança em ambientes digitais",
            sourceDocument = "BNCC Computação — Complemento (Resolução CNE/CEB nº 1/2022)",
            sourceSection = "Ensino Fundamental — Anos Finais",
            validationStatus = "validada"
        ),
        CurriculumSkill(
            id = "EM13CO01",
            code = "EM13CO01",
            officialText = "Explorar e construir a realidade virtual, aumentando as possibilidades de interação e percepção sensorial de ambientes reais ou simulados, considerando aspectos éticos e de acessibilidade.",
            stage = "Ensino Médio",
            gradeRange = "1ª a 3ª Série",
            area = "Computação",
            subject = "Computação",
            computingAxis = "Mundo Digital",
            knowledgeObject = "Sistemas computacionais e interação",
            sourceDocument = "BNCC Computação — Complemento (Resolução CNE/CEB nº 1/2022)",
            sourceSection = "Ensino Médio",
            validationStatus = "validada"
        ),
        CurriculumSkill(
            id = "EF05CI02",
            code = "EF05CI02",
            officialText = "Aplicar os conhecimentos sobre as mudanças de estado físico da água para explicar o ciclo hidrológico e analisar suas implicações na agricultura, no clima, na geração de energia elétrica, no provimento de água potável e no equilíbrio dos ecossistemas regionais (ou locais).",
            stage = "Ensino Fundamental I",
            gradeRange = "5º Ano",
            area = "Ciências da Natureza",
            subject = "Ciências",
            computingAxis = "",
            knowledgeObject = "Ciclo hidrológico",
            sourceDocument = "Base Nacional Comum Curricular (BNCC)",
            sourceSection = "Ciências — Ensino Fundamental",
            validationStatus = "validada"
        ),
        CurriculumSkill(
            id = "EF05MA24",
            code = "EF05MA24",
            officialText = "Interpretar dados estatísticos apresentados em textos, tabelas e gráficos (colunas ou linhas), referentes a outras áreas do conhecimento ou a outros contextos, como saúde e trânsito, e produzir textos com o objetivo de sintetizar conclusões.",
            stage = "Ensino Fundamental I",
            gradeRange = "5º Ano",
            area = "Matemática",
            subject = "Matemática",
            computingAxis = "",
            knowledgeObject = "Leitura, coleta, classificação, interpretação e representação de dados",
            sourceDocument = "Base Nacional Comum Curricular (BNCC)",
            sourceSection = "Matemática — Ensino Fundamental",
            validationStatus = "validada"
        ),
        CurriculumSkill(
            id = "EF06MA11",
            code = "EF06MA11",
            officialText = "Resolver e elaborar problemas com números racionais positivos na representação decimal, envolvendo as quatro operações fundamentais e a potenciação, por meio de estratégias diversas, utilizando estimativas e arredondamentos para verificar a razoabilidade de respostas.",
            stage = "Ensino Fundamental II",
            gradeRange = "6º Ano",
            area = "Matemática",
            subject = "Matemática",
            computingAxis = "",
            knowledgeObject = "Operações com números racionais",
            sourceDocument = "Base Nacional Comum Curricular (BNCC)",
            sourceSection = "Matemática — Ensino Fundamental",
            validationStatus = "validada"
        ),
        CurriculumSkill(
            id = "EF07CI06",
            code = "EF07CI06",
            officialText = "Discutir e avaliar mudanças econômicas, culturais e sociais, tanto na vida cotidiana quanto no mundo do trabalho, decorrentes do desenvolvimento de novos materiais e tecnologias (como automação e informatização).",
            stage = "Ensino Fundamental II",
            gradeRange = "7º Ano",
            area = "Ciências da Natureza",
            subject = "Ciências",
            computingAxis = "",
            knowledgeObject = "História dos combustíveis e das máquinas térmicas",
            sourceDocument = "Base Nacional Comum Curricular (BNCC)",
            sourceSection = "Ciências — Ensino Fundamental",
            validationStatus = "validada"
        ),
        CurriculumSkill(
            id = "EM13CNT101",
            code = "EM13CNT101",
            officialText = "Analisar e representar, com ou sem o uso de dispositivos e de aplicativos digitais específicos, as transformações e conservações em sistemas que envolvam quantidade de matéria, de energia e de movimento para realizar previsões sobre seus comportamentos em situações cotidianas e em processos produtivos.",
            stage = "Ensino Médio",
            gradeRange = "1ª a 3ª Série",
            area = "Ciências da Natureza e suas Tecnologias",
            subject = "Física / Química / Biologia",
            computingAxis = "",
            knowledgeObject = "Conservação de energia e sistemas",
            sourceDocument = "Base Nacional Comum Curricular (BNCC)",
            sourceSection = "Ciências da Natureza — Ensino Médio",
            validationStatus = "validada"
        )
    )

    val officialExperiences: List<Experience> = listOf(
        Experience(
            id = "exp_estacao_pluviometro",
            title = "Estação Meteorológica Escolar com Materiais Reaproveitados",
            description = "Os estudantes projetam e calibram pluviômetros e birutas utilizando garrafas reutilizadas para monitorar microclimas do pátio escolar durante uma semana.",
            mobilizingQuestion = "Como podemos medir a chuva e a direção do vento da nossa escola usando apenas materiais do cotidiano?",
            challenge = "Construir um instrumento graduado confiável, coletar medições diárias e comparar padrões em tabela coletiva.",
            gradeLevel = "5º Ano",
            stage = "Ensino Fundamental I",
            subjects = listOf("Ciências", "Matemática"),
            interdisciplinaryLinks = listOf("Geografia", "Arte"),
            bnccCodes = listOf("EF05CI02", "EF05MA24"),
            bnccComputingCodes = listOf("EF05CO03"),
            computingAxes = listOf("Pensamento Computacional"),
            objectives = listOf(
                "Relacionar precipitação local ao ciclo hidrológico",
                "Calibrar escalas lineares em milímetros e tabular séries de dados",
                "Aplicar regras lógicas de verificação na leitura diária"
            ),
            durationMinutes = 90,
            requiredResources = listOf("Materiais recicláveis", "Papelaria"),
            alternativeResources = listOf("Garrafas PET, régua escolar e fita adesiva"),
            modality = "Desplugada",
            lowCost = true,
            unplugged = true,
            usesTechnology = false,
            preparation = "Solicitar garrafas transparentes limpas previamente e definir dois pontos de observação no pátio (área aberta e área próxima a árvores).",
            stepByStep = listOf(
                "1. Roda investigativa com a pergunta mobilizadora e levantamento de hipóteses.",
                "2. Corte orientado e nivelamento do fundo da garrafa para precisão da escala.",
                "3. Marcação da escala milimetrada com régua e fita impermeável.",
                "4. Instalação no pátio e definição da escala de leitura em duplas.",
                "5. Consolidação dos dados em gráfico de colunas na sala."
            ),
            mediationQuestions = listOf(
                "Por que o diâmetro do funil precisa ser igual ao da base do recipiente?",
                "Se choveu 12 mm hoje e 0 mm ontem, quais condições lógicas explicam essa variação?"
            ),
            accessibilityAdaptations = "Criar marcações táteis com barbante colado a cada 5 mm e fichas de registro com ícones de alto contraste.",
            learningEvidences = "Pluviômetro calibrado, tabela semanal preenchida e síntese oral ou escrita das comparações.",
            assessment = "Observação formativa da precisão na calibração, trabalho em equipe e coerência na interpretação do gráfico.",
            variations = "Escolas com micro:bit ou Arduino podem acoplar sensor de umidade do solo para comparar umidade antes e depois da chuva.",
            references = "BNCC Ciências (EF05CI02), Matemática (EF05MA24) e BNCC Computação (EF05CO03).",
            authorId = "pleiades_curadoria",
            authorName = "Equipe Curatorial Pleiades",
            editorialStatus = "publicada"
        ),
        Experience(
            id = "exp_microbit_semaforo",
            title = "Semáforo Acessível com Sinalização Sonora no micro:bit",
            description = "Prototipagem de um cruzamento escolar seguro programando tempos de travessia, alertas visuais e sinalização sonora para pessoas com deficiência visual.",
            mobilizingQuestion = "Como a programação e a eletrônica tornam a travessia perto da nossa escola mais segura para todos?",
            challenge = "Programar uma sequência lógica com estados verde, amarelo, vermelho e botão de travessia acessível.",
            gradeLevel = "7º e 8º Anos",
            stage = "Ensino Fundamental II",
            subjects = listOf("Computação", "Ciências"),
            interdisciplinaryLinks = listOf("Matemática", "Geografia"),
            bnccCodes = listOf("EF07CI06"),
            bnccComputingCodes = listOf("EF08CO04", "EF03CO02"),
            computingAxes = listOf("Pensamento Computacional", "Mundo Digital"),
            objectives = listOf(
                "Modelar máquina de estados para tempos de semáforo",
                "Integrar feedback visual e sonoro para acessibilidade urbana",
                "Depurar sequências condicionais em equipe"
            ),
            durationMinutes = 100,
            requiredResources = listOf("micro:bit", "Notebooks", "Papelaria"),
            alternativeResources = listOf("Cartões coloridos e apito em simulação desplugada caso não haja placas"),
            modality = "Híbrida",
            lowCost = false,
            unplugged = false,
            usesTechnology = true,
            preparation = "Verificar cabos USB, pilhas dos kits micro:bit e separar papelão para a maquete da faixa de pedestres.",
            stepByStep = listOf(
                "1. Diagnóstico rápido sobre acessibilidade no entorno da escola.",
                "2. Fluxograma em papel definindo os estados e o acionamento do botão A.",
                "3. Programação em blocos no editor MakeCode e teste na placa micro:bit.",
                "4. Montagem da maquete de cruzamento e validação com colegas."
            ),
            mediationQuestions = listOf(
                "Quanto tempo é suficiente para alguém com mobilidade reduzida atravessar a rua?",
                "O que acontece no algoritmo se o botão for pressionado duas vezes seguidas?"
            ),
            accessibilityAdaptations = "Utilizar matriz de LED com alto contraste, sinal sonoro ritmado e legendas táteis na maquete.",
            learningEvidences = "Fluxograma desenhado, código funcional na placa e apresentação dos testes de tempo.",
            assessment = "Análise da lógica de estados, clareza da justificativa de acessibilidade e colaboração.",
            variations = "Pode ser executado com Arduino e LEDs externos ou totalmente desplugado com cartões de comando.",
            references = "BNCC Computação (EF08CO04) e BNCC Ciências (EF07CI06).",
            authorId = "pleiades_curadoria",
            authorName = "Equipe Curatorial Pleiades",
            editorialStatus = "publicada"
        ),
        Experience(
            id = "exp_labirinto_algoritmos",
            title = "Labirinto Espacial Desplugado: Sequências e Depuração",
            description = "Atividade corporal em malha quadriculada no chão onde duplas assumem os papéis de 'nave' e 'computador de bordo' usando cartas de comando.",
            mobilizingQuestion = "Como dar instruções tão precisas que nenhuma nave espacial se perca na órbita?",
            challenge = "Guiar um colega por um trajeto com obstáculos usando apenas blocos de direção e repetição.",
            gradeLevel = "1º ao 3º Ano",
            stage = "Ensino Fundamental I",
            subjects = listOf("Computação", "Matemática"),
            interdisciplinaryLinks = listOf("Educação Física", "Língua Portuguesa"),
            bnccCodes = listOf(),
            bnccComputingCodes = listOf("EF01CO01", "EF03CO02"),
            computingAxes = listOf("Pensamento Computacional"),
            objectives = listOf(
                "Representar algoritmos em linguagem pictográfica",
                "Identificar e corrigir erros de percurso (depuração)",
                "Reconhecer padrões de repetição em deslocamentos"
            ),
            durationMinutes = 50,
            requiredResources = listOf("Papelaria", "Materiais recicláveis"),
            alternativeResources = listOf("Fita crepe no piso e cartões desenhados à mão"),
            modality = "Desplugada",
            lowCost = true,
            unplugged = true,
            usesTechnology = false,
            preparation = "Demarcar uma grade 5x5 no chão com fita adesiva ou giz e posicionar cones/caixas como asteroides.",
            stepByStep = listOf(
                "1. Apresentar as 4 cartas básicas: Avançar, Girar à Direita, Girar à Esquerda e Repetir.",
                "2. Em grupos, planejar a sequência completa antes de testar no tabuleiro.",
                "3. Executar exatamente o que está nas cartas (sem corrigir de voz).",
                "4. Pausar quando houver colisão, encontrar o erro na carta e depurar."
            ),
            mediationQuestions = listOf(
                "Em qual passo o algoritmo divergiu do caminho planejado?",
                "Como podemos encurtar 4 cartas 'Avançar' seguidas usando um bloco de repetição?"
            ),
            accessibilityAdaptations = "Cartas com setas em relevo (EVA ou barbante) e comando sonoro simultâneo para orientação espacial.",
            learningEvidences = "Sequência de cartas registrada em folha e relato da correção realizada.",
            assessment = "Participação na troca de papéis e capacidade de localizar falhas na sequência.",
            variations = "Versão de mesa com tampinhas de garrafa em folha quadriculada.",
            references = "BNCC Computação Anos Iniciais (EF01CO01, EF03CO02).",
            authorId = "pleiades_curadoria",
            authorName = "Equipe Curatorial Pleiades",
            editorialStatus = "publicada"
        ),
        Experience(
            id = "exp_arduino_irrigacao",
            title = "Monitor de Umidade para Horta Escolar com Arduino e Sensores",
            description = "Montagem de circuito com sensor de umidade de solo para sinalizar quando os canteiros da escola precisam de irrigação consciente.",
            mobilizingQuestion = "Como evitar o desperdício de água na horta escolar medindo a umidade real do solo?",
            challenge = "Calibrar faixas de solo seco, ideal e encharcado conectando sensor, LEDs e leitura serial.",
            gradeLevel = "8º e 9º Anos",
            stage = "Ensino Fundamental II",
            subjects = listOf("Ciências", "Computação", "Matemática"),
            interdisciplinaryLinks = listOf("Geografia"),
            bnccCodes = listOf("EF07CI06"),
            bnccComputingCodes = listOf("EF08CO04"),
            computingAxes = listOf("Pensamento Computacional", "Mundo Digital"),
            objectives = listOf(
                "Analisar dados analógicos convertidos em faixas digitais",
                "Relacionar manejo hídrico à sustentabilidade local",
                "Documentar calibração e margem de erro"
            ),
            durationMinutes = 120,
            requiredResources = listOf("Arduino", "Sensores", "Notebooks"),
            alternativeResources = listOf("Palito de madeira e tabela manual de absorção do solo"),
            modality = "Maker",
            lowCost = false,
            unplugged = false,
            usesTechnology = true,
            preparation = "Separar três amostras de solo (seco, úmido e encharcado) em potes reutilizados para calibração em bancada.",
            stepByStep = listOf(
                "1. Observação tátil das três amostras e definição de critérios de umidade.",
                "2. Conexão do sensor higrométrico ao Arduino com supervisão de pinagem.",
                "3. Leitura dos valores no monitor serial e definição dos limiares.",
                "4. Teste em canteiro real da escola e registro de economia de água."
            ),
            mediationQuestions = listOf(
                "Por que o valor bruto do sensor varia de acordo com o tipo de terra?",
                "Que decisões a escola pode tomar a partir dessa medição contínua?"
            ),
            accessibilityAdaptations = "Organizar fichas de ligação com código de cores e letras grandes nos pinos.",
            learningEvidences = "Tabela de valores calibrados, circuito funcional e protocolo de rega da horta.",
            assessment = "Precisão da calibração, cuidados com o equipamento e interpretação ambiental.",
            variations = "Sem Arduino, os grupos podem pesar amostras úmidas e secas em balança simples.",
            references = "BNCC Computação (EF08CO04) e Ciências (EF07CI06).",
            authorId = "pleiades_curadoria",
            authorName = "Equipe Curatorial Pleiades",
            editorialStatus = "publicada"
        ),
        Experience(
            id = "exp_lego_engrenagens",
            title = "Multiplicadores de Força: Engrenagens e Razão Matemática com LEGO",
            description = "Investigação prática de sistemas de engrenagens para compreender razões, proporções e transmissão de movimento em mecanismos.",
            mobilizingQuestion = "Como um motor pequeno consegue mover uma carga pesada apenas combinando engrenagens?",
            challenge = "Construir duas transmissões — uma para velocidade e outra para força — e calcular a razão de giro.",
            gradeLevel = "6º e 7º Anos",
            stage = "Ensino Fundamental II",
            subjects = listOf("Matemática", "Ciências"),
            interdisciplinaryLinks = listOf("Arte", "Computação"),
            bnccCodes = listOf("EF06MA11"),
            bnccComputingCodes = listOf("EF06CO01"),
            computingAxes = listOf("Pensamento Computacional"),
            objectives = listOf(
                "Calcular razões decimais e fracionárias entre dentes de engrenagens",
                "Testar hipóteses físicas de torque versus velocidade"
            ),
            durationMinutes = 90,
            requiredResources = listOf("LEGO educacional", "Papelaria"),
            alternativeResources = listOf("Engrenagens recortadas em papelão grosso com tachinhas"),
            modality = "Maker",
            lowCost = false,
            unplugged = false,
            usesTechnology = true,
            preparation = "Separar eixos, polias e engrenagens de 8, 24 e 40 dentes nos kits.",
            stepByStep = listOf(
                "1. Contagem dos dentes de cada engrenagem disponível.",
                "2. Montagem de par motor-movida e marcação de ponto de referência com fita.",
                "3. Medição de quantas voltas a engrenagem menor dá para 1 volta da maior.",
                "4. Desafio final: içar um pequeno peso usando redução."
            ),
            mediationQuestions = listOf(
                "O que acontece com o sentido de rotação quando conectamos duas ou três engrenagens?",
                "Como a razão entre dentes aparece no número de voltas?"
            ),
            accessibilityAdaptations = "Fixar bases em tabuleiros antiderrapantes e marcar um dente com textura tátil para facilitar a contagem de giros.",
            learningEvidences = "Protótipo montado e folha de cálculo das razões de transmissão.",
            assessment = "Coerência entre experimento físico e cálculo matemático.",
            variations = "Pode ser adaptado integralmente com papelão e tampinhas dentadas.",
            references = "BNCC Matemática (EF06MA11) e Computação (EF06CO01).",
            authorId = "pleiades_curadoria",
            authorName = "Equipe Curatorial Pleiades",
            editorialStatus = "publicada"
        ),
        Experience(
            id = "exp_impressao3d_braille",
            title = "Mapas Táteis e Legendas Acessíveis para a Escola em Impressão 3D",
            description = "Mapeamento de espaços escolares para modelagem e produção de placas táteis de orientação com símbolos em relevo.",
            mobilizingQuestion = "Qual espaço da nossa escola ainda não é acessível para alguém que chega pela primeira vez sem enxergar?",
            challenge = "Levantar necessidades reais da escola, prototipar em papelão e produzir uma placa tátil funcional.",
            gradeLevel = "1ª a 3ª Série EM",
            stage = "Ensino Médio",
            subjects = listOf("Computação", "Arte", "Geografia"),
            interdisciplinaryLinks = listOf("Matemática", "Sociologia"),
            bnccCodes = listOf("EM13CNT101"),
            bnccComputingCodes = listOf("EM13CO01"),
            computingAxes = listOf("Mundo Digital", "Cultura Digital"),
            objectives = listOf(
                "Aplicar princípios de desenho universal e acessibilidade",
                "Modelar objetos 3D em escala milimetrada",
                "Avaliar impacto social de artefatos digitais"
            ),
            durationMinutes = 150,
            requiredResources = listOf("Impressoras 3D", "Computadores", "Recursos de acessibilidade"),
            alternativeResources = listOf("Cartolina, cola relevo, miçangas e barbante para mapas táteis manuais"),
            modality = "Maker",
            lowCost = false,
            unplugged = false,
            usesTechnology = true,
            preparation = "Realizar caminhada diagnóstica pela escola com venda opcional para percepção sensorial.",
            stepByStep = listOf(
                "1. Auditoria empática de sinalização nos corredores da escola.",
                "2. Esboço em escala e validação de altura de relevo e legibilidade.",
                "3. Modelagem CAD simples e fatiamento para impressão 3D.",
                "4. Instalação colaborativa e teste de usabilidade."
            ),
            mediationQuestions = listOf(
                "Qual a altura mínima de relevo para leitura confortável ao tato?",
                "Como garantir contraste visual e tátil na mesma peça?"
            ),
            accessibilityAdaptations = "A própria experiência produz tecnologia assistiva escolar; garantir leitores de tela nos computadores.",
            learningEvidences = "Arquivo modelado, protótipo físico instalado e relatório de diagnóstico.",
            assessment = "Pertinência da solução, precisão dimensional e escuta da comunidade escolar.",
            variations = "Sem impressora 3D, produzir painéis táteis com papelão, massa de modelar seca e cola relevo.",
            references = "BNCC Computação Ensino Médio (EM13CO01).",
            authorId = "pleiades_curadoria",
            authorName = "Equipe Curatorial Pleiades",
            editorialStatus = "publicada"
        ),
        Experience(
            id = "exp_criptografia_cultura",
            title = "Detetives da Privacidade: Criptografia de César e Segurança Digital",
            description = "Oficina prática sobre proteção de dados pessoais e senhas fortes utilizando discos cifradores de papel e análise de casos do cotidiano.",
            mobilizingQuestion = "Por que mensagens sem proteção podem ser lidas no caminho e como a matemática protege nossa privacidade?",
            challenge = "Construir um disco de César em papel, cifrar mensagens sem expor dados reais e analisar riscos digitais.",
            gradeLevel = "7º Ano",
            stage = "Ensino Fundamental II",
            subjects = listOf("Computação", "Matemática"),
            interdisciplinaryLinks = listOf("Língua Portuguesa", "História"),
            bnccCodes = listOf(),
            bnccComputingCodes = listOf("EF07CO07"),
            computingAxes = listOf("Mundo Digital", "Cultura Digital"),
            objectives = listOf(
                "Compreender o papel de chaves e cifras na segurança da informação",
                "Adotar práticas seguras para senhas e proteção de dados pessoais (LGPD)"
            ),
            durationMinutes = 50,
            requiredResources = listOf("Papelaria"),
            alternativeResources = listOf("Folha sulfite e clipe/colchete escolar"),
            modality = "Desplugada",
            lowCost = true,
            unplugged = true,
            usesTechnology = false,
            preparation = "Imprimir ou desenhar dois círculos concêntricos com o alfabeto para cada dupla.",
            stepByStep = listOf(
                "1. Dinâmica de 'bilhete aberto' demonstrando vulnerabilidade de dados sem proteção.",
                "2. Montagem do disco cifrador com deslocamento de chave.",
                "3. Troca de mensagens fictícias entre grupos e tentativa de decifração por frequência.",
                "4. Construção de guia coletivo de boas práticas digitais da turma."
            ),
            mediationQuestions = listOf(
                "Por que não devemos usar datas de nascimento ou nomes próprios em senhas?",
                "Qual a diferença entre esconder uma mensagem e usar uma chave compartilhada?"
            ),
            accessibilityAdaptations = "Alfabeto ampliado no disco cifrador e apoio de dupla colaborativa.",
            learningEvidences = "Disco funcional montado e checklist de segurança digital produzido pela turma.",
            assessment = "Compreensão dos conceitos de chave, vulnerabilidade e privacidade.",
            variations = "Pode ser expandida em laboratório com planilhas ou simuladores de força de senha.",
            references = "BNCC Computação (EF07CO07).",
            authorId = "pleiades_curadoria",
            authorName = "Equipe Curatorial Pleiades",
            editorialStatus = "publicada"
        ),
        Experience(
            id = "exp_radio_audiovisual",
            title = "Podcast de Memórias do Território e Ciência Local",
            description = "Produção de episódios curtos de áudio investigando saberes locais, biodiversidade do bairro ou histórias da comunidade escolar.",
            mobilizingQuestion = "Que histórias e saberes da nossa comunidade merecem ser ouvidos e preservados em áudio?",
            challenge = "Roteirizar, gravar e editar um episódio de 3 minutos com entrevistas éticas e trilha livre.",
            gradeLevel = "6º ao 9º Ano",
            stage = "Ensino Fundamental II",
            subjects = listOf("Língua Portuguesa", "História", "Ciências"),
            interdisciplinaryLinks = listOf("Arte", "Computação"),
            bnccCodes = listOf("EF07CI06"),
            bnccComputingCodes = listOf("EF07CO07"),
            computingAxes = listOf("Cultura Digital"),
            objectives = listOf(
                "Planejar pauta, roteiro e edição ética de áudio",
                "Praticar direitos autorais e consentimento na cultura digital"
            ),
            durationMinutes = 100,
            requiredResources = listOf("Recursos audiovisuais", "Tablets"),
            alternativeResources = listOf("Gravador simples ou apresentação oral estilo radionovela ao vivo"),
            modality = "Híbrida",
            lowCost = true,
            unplugged = false,
            usesTechnology = true,
            preparation = "Definir temas locais e revisar protocolo de respeito e não exposição de menores ou dados privados.",
            stepByStep = listOf(
                "1. Escuta analítica de um trecho curto de podcast educativo.",
                "2. Definição de pauta e roteiro em 3 blocos (abertura, entrevista/investigação, síntese).",
                "3. Gravação em ambiente silencioso da escola.",
                "4. Audição coletiva e feedback construtivo."
            ),
            mediationQuestions = listOf(
                "Como transformar dados escritos em uma narrativa sonora envolvente?",
                "Por que precisamos pedir autorização antes de gravar a voz de alguém?"
            ),
            accessibilityAdaptations = "Incluir transcrição completa do episódio para estudantes surdos ou com deficiência auditiva.",
            learningEvidences = "Roteiro escrito, áudio gravado e transcrição acessível.",
            assessment = "Clareza narrativa, veracidade da pesquisa e respeito às diretrizes éticas.",
            variations = "Rádio escolar ao vivo no recreio usando caixa de som ou microfone.",
            references = "BNCC Linguagens e BNCC Computação — Cultura Digital.",
            authorId = "pleiades_curadoria",
            authorName = "Equipe Curatorial Pleiades",
            editorialStatus = "publicada"
        )
    )

    val officialCollections: List<ThematicCollection> = listOf(
        ThematicCollection(
            id = "col_pensamento_comp",
            title = "Trilha Pensamento Computacional",
            theme = "Pensamento Computacional",
            description = "Experiências progressivas de algoritmos, lógica e decomposição com e sem computadores.",
            experienceIds = listOf("exp_labirinto_algoritmos", "exp_estacao_pluviometro", "exp_microbit_semaforo"),
            visibility = "publica",
            createdBy = "pleiades_curadoria",
            creatorName = "Curadoria Pleiades"
        ),
        ThematicCollection(
            id = "col_cultura_maker",
            title = "Cultura Maker com Recursos Reais",
            theme = "Cultura Maker",
            description = "Prototipagem mão na massa adaptável de sucatas criativas a kits eletrônicos.",
            experienceIds = listOf("exp_estacao_pluviometro", "exp_arduino_irrigacao", "exp_lego_engrenagens"),
            visibility = "publica",
            createdBy = "pleiades_curadoria",
            creatorName = "Curadoria Pleiades"
        ),
        ThematicCollection(
            id = "col_inclusao",
            title = "Inclusão e Acessibilidade Escolar",
            theme = "Inclusão",
            description = "Soluções pedagógicas voltadas para desenho universal e participação plena.",
            experienceIds = listOf("exp_impressao3d_braille", "exp_microbit_semaforo", "exp_radio_audiovisual"),
            visibility = "publica",
            createdBy = "pleiades_curadoria",
            creatorName = "Curadoria Pleiades"
        ),
        ThematicCollection(
            id = "col_ambiental",
            title = "Educação Ambiental & Território",
            theme = "Educação Ambiental",
            description = "Investigação climática e manejo consciente de água na escola.",
            experienceIds = listOf("exp_estacao_pluviometro", "exp_arduino_irrigacao"),
            visibility = "publica",
            createdBy = "pleiades_curadoria",
            creatorName = "Curadoria Pleiades"
        )
    )

    val officialPlans: List<SubscriptionPlan> = listOf(
        SubscriptionPlan(
            id = "plan_orbita_livre",
            code = "orbita_livre",
            name = "Órbita Livre",
            priceLabel = "Gratuito (Modo Demonstração)",
            billingPeriod = "Mensal",
            maxUsers = 1,
            maxUnits = 1,
            features = listOf(
                "Exploração completa do catálogo oficial BNCC",
                "Experiências desplugadas e de baixo custo",
                "Favoritos e registros privados do professor",
                "Participação na Comunidade Pleiades"
            ),
            status = "ativo"
        ),
        SubscriptionPlan(
            id = "plan_orbita_professor",
            code = "orbita_professor",
            name = "Órbita Professor",
            priceLabel = "Sob consulta / Demonstração",
            billingPeriod = "Anual ou Mensal",
            maxUsers = 1,
            maxUnits = 3,
            features = listOf(
                "Tudo do plano Órbita Livre",
                "Projetos interdisciplinares ilimitados",
                "Gestão pessoal de materiais e adaptações",
                "Exportação de portfólio pedagógico (LGPD)"
            ),
            status = "ativo"
        ),
        SubscriptionPlan(
            id = "plan_orbita_escola",
            code = "orbita_escola",
            name = "Órbita Escola",
            priceLabel = "Sob proposta institucional",
            billingPeriod = "Anual",
            maxUsers = 80,
            maxUnits = 5,
            features = listOf(
                "Radar de Recursos completo por unidade escolar",
                "Painéis dedicados para Coordenação e Gestão Escolar",
                "Coleções e trilhas temáticas institucionais",
                "Convites e vínculos multi-papel com segurança"
            ),
            status = "ativo"
        ),
        SubscriptionPlan(
            id = "plan_orbita_rede",
            code = "orbita_rede",
            name = "Órbita Rede",
            priceLabel = "Sob projeto para Secretarias e Grupos",
            billingPeriod = "Anual",
            maxUsers = 2000,
            maxUnits = 200,
            features = listOf(
                "Painel consolidado multiunidade para Gestores de Rede",
                "Campanhas, desafios e projetos em rede",
                "Governança multi-institucional e logs de auditoria",
                "Implantação assistida e conformidade LGPD"
            ),
            status = "ativo"
        )
    )

    fun matchExperienceWithSchoolResources(
        experience: Experience,
        schoolResources: List<SchoolResource>
    ): ResourceMatchResult {
        val availableResources = schoolResources.filter {
            it.availability == "disponivel" && it.quantity > 0
        }
        val availableCategoriesNormalized = availableResources.map { it.category.trim().lowercase() }.toSet()
        val availableNamesNormalized = availableResources.map { it.name.trim().lowercase() }

        val matched = mutableListOf<SchoolResource>()
        val missing = mutableListOf<String>()

        for (req in experience.requiredResources) {
            val reqNorm = req.trim().lowercase()
            val hits = availableResources.filter { res ->
                res.category.trim().lowercase() == reqNorm ||
                    res.name.trim().lowercase().contains(reqNorm) ||
                    reqNorm.contains(res.category.trim().lowercase())
            }
            if (hits.isNotEmpty() || reqNorm in availableCategoriesNormalized ||
                availableNamesNormalized.any { it.contains(reqNorm) }
            ) {
                matched.addAll(hits)
            } else {
                missing.add(req)
            }
        }

        val status = when {
            availableResources.isNotEmpty() && missing.isEmpty() ->
                ResourceMatchStatus.READY_WITH_SCHOOL_RESOURCES
            experience.unplugged || experience.lowCost || experience.alternativeResources.isNotEmpty() ->
                ResourceMatchStatus.READY_WITH_ALTERNATIVES
            else ->
                ResourceMatchStatus.MISSING_RESOURCES
        }

        return ResourceMatchResult(
            experience = experience,
            status = status,
            matchedSchoolResources = matched.distinctBy { it.id },
            missingRequiredLabels = missing
        )
    }
}
