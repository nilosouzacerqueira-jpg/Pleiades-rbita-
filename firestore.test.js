const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_prof_1";
const BOB_UID = "bob_coord_2";
const ADMIN_UID = "admin_pleiades_1";
const ADMIN_EMAIL = "nilosouzacerqueira@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any protected collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("profiles").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("experiences").where("editorialStatus", "==", "publicada").get());
  await assertFails(unauthDb.collection("schools").get());
  await assertFails(unauthDb.collection("schoolResources").get());
  await assertFails(unauthDb.collection("communityPosts").where("status", "==", "ativo").get());
});

test("Profile ownership isolation and shadow-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@escola.br", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@escola.br", email_verified: true }).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Profa. Alice",
      email: "alice@escola.br",
      areaOfPractice: "Ciências e Robótica",
      teachingStages: ["Ensino Fundamental II"],
      subjectsOfInterest: ["Ciências", "Computação"],
      city: "Salvador",
      state: "BA",
      activeRole: "professor",
      status: "ativo",
      notifyInvites: true,
      notifyComments: true,
      notifyProjects: true,
      notifyCuratorship: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("profiles").doc(ALICE_UID).update({
      displayName: "Profa. Alice Silva",
      activeRole: "coordenador",
      updatedAt: pastDate(1000),
    })
  );

  // Shadow update with ghost field fails
  await assertFails(
    aliceDb.collection("profiles").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(1000),
    })
  );

  // Bob cannot read or update Alice's PII profile
  await assertFails(bobDb.collection("profiles").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("profiles").doc(ALICE_UID).update({ displayName: "Hack", updatedAt: pastDate(1000) }));
});

test("Multi-institutional School, Unit, and SchoolResource isolation & filtered queries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("schools").doc("school_1").set({
      name: "Escola Municipal Órbita",
      city: "Curitiba",
      state: "PR",
      planTier: "orbita_escola",
      ownerId: ALICE_UID,
      staffUids: [ALICE_UID],
      managerUids: [ALICE_UID],
      unitsCount: 1,
      status: "ativo",
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("schoolUnits").doc("unit_1").set({
      schoolId: "school_1",
      schoolName: "Escola Municipal Órbita",
      name: "Unidade Sede",
      city: "Curitiba",
      ownerId: ALICE_UID,
      staffUids: [ALICE_UID],
      status: "ativo",
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("schoolResources").doc("res_1").set({
      schoolId: "school_1",
      schoolName: "Escola Municipal Órbita",
      unitId: "unit_1",
      unitName: "Unidade Sede",
      name: "Kit micro:bit v2",
      category: "micro:bit",
      description: "10 placas micro:bit com cabos USB",
      quantity: 10,
      availability: "disponivel",
      conservation: "otimo",
      responsibleName: "Profa. Alice",
      ownerId: ALICE_UID,
      staffUids: [ALICE_UID],
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered Kotlin query succeeds for Alice
  await assertSucceeds(
    aliceDb.collection("schoolResources")
      .where("schoolId", "==", "school_1")
      .where("staffUids", "array-contains", ALICE_UID)
      .get()
  );

  // Unfiltered query fails
  await assertFails(aliceDb.collection("schoolResources").get());

  // Bob (outside school) cannot read or query Alice's school resources
  await assertFails(bobDb.collection("schoolResources").doc("res_1").get());
  await assertFails(bobDb.collection("schoolResources").where("schoolId", "==", "school_1").get());
});

test("Experiences editorial workflow and Email Spoofing protection on Admin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@escola.br", email_verified: true }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_1", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const ts = pastDate(5000);

  const draftPayload = {
    title: "Estação Meteorológica com Materiais Recicláveis",
    description: "Construção de pluviômetro e biruta com garrafas PET para análise de dados locais.",
    mobilizingQuestion: "Como podemos medir as chuvas do nosso bairro sem sensores eletrônicos?",
    challenge: "Construir instrumentos de medição calibrados e registrar leituras por 7 dias.",
    gradeLevel: "5º Ano",
    stage: "Ensino Fundamental I",
    subjects: ["Ciências", "Matemática"],
    interdisciplinaryLinks: ["Geografia", "Arte"],
    bnccCodes: ["EF05CI02", "EF05MA24"],
    bnccComputingCodes: ["EF05CO03"],
    computingAxes: ["Pensamento Computacional"],
    objectives: ["Coletar e representar dados climáticos locais"],
    durationMinutes: 90,
    requiredResources: ["Materiais recicláveis", "Papelaria"],
    alternativeResources: ["Garrafas PET e régua escolar"],
    modality: "Desplugada",
    lowCost: true,
    unplugged: true,
    usesTechnology: false,
    preparation: "Separar garrafas PET limpas e fita métrica.",
    stepByStep: ["Roda de conversa", "Montagem dos instrumentos", "Registro diário"],
    mediationQuestions: ["O que mudou entre os dias com e sem chuva?"],
    accessibilityAdaptations: "Marcações em alto relevo na escala milimetrada.",
    learningEvidences: "Tabela de medições e gráfico comparativo.",
    assessment: "Rubrica de participação e precisão de registro.",
    variations: "Versão com sensores de umidade Arduino.",
    references: "BNCC Ciências 5º Ano.",
    authorId: ALICE_UID,
    authorName: "Profa. Alice",
    editorialStatus: "rascunho",
    createdAt: ts,
    updatedAt: ts,
  };

  // Alice creates a draft
  await assertSucceeds(aliceDb.collection("experiences").doc("exp_1").set(draftPayload));

  // Alice CANNOT self-publish
  await assertFails(
    aliceDb.collection("experiences").doc("exp_1").update({
      editorialStatus: "publicada",
      updatedAt: pastDate(1000),
    })
  );

  // Spoofed admin with email_verified=false CANNOT publish
  await assertFails(
    spoofedAdminDb.collection("experiences").doc("exp_1").update({
      editorialStatus: "publicada",
      updatedAt: pastDate(1000),
    })
  );

  // Real verified Pleiades Admin CAN approve and publish
  await assertSucceeds(
    realAdminDb.collection("experiences").doc("exp_1").update({
      editorialStatus: "publicada",
      reviewerId: ADMIN_UID,
      reviewerName: "Curadoria Pleiades",
      reviewNotes: "Alinhamento BNCC validado.",
      updatedAt: pastDate(1000),
    })
  );

  // Published query succeeds; unfiltered query fails for Alice
  await assertSucceeds(
    aliceDb.collection("experiences").where("editorialStatus", "==", "publicada").get()
  );
  await assertFails(aliceDb.collection("experiences").get());
});

test("Private teacher ApplicationLog isolation (Coordinator/Other cannot read)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("applications").doc("app_1").set({
      userId: ALICE_UID,
      experienceId: "exp_1",
      experienceTitle: "Estação Meteorológica",
      classGroupLabel: "Turma 5º B",
      appliedDateLabel: "01/12/2026",
      adaptationNotes: "Usamos potes reutilizados da cozinha.",
      reflectionNotes: "Turma muito engajada na medição.",
      evidencesSummary: "Gráficos coletivos no mural da sala.",
      sharedWithCommunity: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("applications").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("applications").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("applications").doc("app_1").get());
});

test("Community posts reactions, comments, and immutable auditLogs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("communityPosts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Profa. Alice",
      authorRole: "Professora",
      schoolName: "Escola Municipal Órbita",
      postType: "relato_pratica",
      title: "Pluviômetro com materiais da escola",
      content: "Relato sem exposição de estudantes: a turma do 5º ano construiu medidores com garrafas reutilizadas.",
      tags: ["Desplugada", "Sustentabilidade"],
      reactionCount: 0,
      commentCount: 0,
      status: "ativo",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob can react (+1) and comment, but cannot edit title or jump reactionCount
  await assertSucceeds(
    bobDb.collection("communityPosts").doc("post_1").update({
      reactionCount: 1,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("communityPosts").doc("post_1").update({
      reactionCount: 99,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("communityPosts").doc("post_1").update({
      title: "Alterado por outro",
      updatedAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    bobDb.collection("communityPosts").doc("post_1").collection("comments").doc("c_1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorName: "Coord. Bob",
      authorRole: "Coordenador",
      content: "Excelente adaptação com materiais locais!",
      status: "ativo",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Audit log creation and immutability
  await assertSucceeds(
    aliceDb.collection("auditLogs").doc("log_1").set({
      actorId: ALICE_UID,
      actorEmail: "alice@escola.br",
      action: "CREATE_SCHOOL",
      targetType: "school",
      targetId: "school_1",
      summary: "Cadastro de escola no Radar de Recursos.",
      createdAt: ts,
    })
  );
  await assertFails(aliceDb.collection("auditLogs").get());
  await assertSucceeds(realAdminDb.collection("auditLogs").get());
  await assertFails(realAdminDb.collection("auditLogs").doc("log_1").delete());
});
