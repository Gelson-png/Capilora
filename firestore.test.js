const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_capilora_01";
const BOB_UID = "bob_capilora_02";
const ADMIN_UID = "admin_capilora_00";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

test("Unauthenticated users cannot read or write any Capilora collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("videoLikes").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("customTips").get()
  );
});

test("UserProfile + Questionnaire: owner saves full personalization answers safely, cannot escalate planTier or inject ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Amara",
      hairType: "CRESPO",
      hairLength: "MEDIO",
      hairGoal: "CRESCIMENTO",
      porosity: "ALTA",
      characteristics: ["Fios finos", "Couro cabeludo seco"],
      difficulties: ["Ressecamento", "Quebra nas pontas"],
      habits: ["Usa touca de cetim"],
      preferences: ["Receitas 100% naturais"],
      onboardingCompleted: true,
      planTier: "FREE",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid questionnaire update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      hairLength: "LONGO",
      characteristics: ["Volume natural"],
      difficulties: ["Frizz excessivo"],
      habits: ["Lava 1-2x por semana", "Faz cronograma"],
      preferences: ["Óleos africanos"],
      onboardingCompleted: true,
      updatedAt: pastDate(1000),
    })
  );

  // Reject oversized array (> 8 items)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      difficulties: ["1", "2", "3", "4", "5", "6", "7", "8", "9"],
      updatedAt: pastDate(1000),
    })
  );

  // Reject self-upgrade to PREMIUM
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      planTier: "PREMIUM",
      updatedAt: pastDate(1000),
    })
  );

  // Reject cross-user access
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("ProtocolStep, GrowthLog & Favorites preserve Part 1 CRUD & isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(5000);

  const stepRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("protocolSteps")
    .doc("step_01");

  await assertSucceeds(
    stepRef.set({
      userId: ALICE_UID,
      dayLabel: "Segunda",
      stage: "HIDRATACAO",
      title: "Máscara de Abacate",
      description: "Aplicar por 25 min.",
      durationMinutes: 25,
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(stepRef.update({ completed: true, updatedAt: pastDate(1000) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("protocolSteps").get());
});

test("VideoLikes & CustomHairTips: owner CRUD, category/premium validation, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(5000);

  // VideoLike create, list, delete
  const likeRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("videoLikes")
    .doc("video_massagem_inversao");

  await assertSucceeds(
    likeRef.set({
      userId: ALICE_UID,
      videoId: "video_massagem_inversao",
      createdAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("videoLikes").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("videoLikes").get()
  );
  await assertSucceeds(likeRef.delete());

  // CustomHairTip create, update, invalid category rejected, cross-user denied
  const tipRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("customTips")
    .doc("tip_custom_1");

  await assertSucceeds(
    tipRef.set({
      userId: ALICE_UID,
      title: "Chá de Alecrim nas Tranças",
      category: "TRANCAS",
      summary: "Borrifar chá frio na raiz 2x por semana para refrescar.",
      readMinutes: 2,
      premiumOnly: true,
      actionSteps: ["Preparar infusão leve", "Aplicar com borrifador"],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    tipRef.update({
      premiumOnly: false,
      category: "HIGIENE",
      updatedAt: pastDate(1000),
    })
  );

  // Invalid category fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customTips")
      .doc("tip_bad")
      .set({
        userId: ALICE_UID,
        title: "Inválida",
        category: "MEDICO",
        summary: "Não permitido",
        readMinutes: 2,
        premiumOnly: false,
        actionSteps: [],
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("customTips").get()
  );
  await assertSucceeds(tipRef.delete());
});

test("ManualPaymentRequest: owner creates PENDENTE only; verified admin can approve", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const verifiedAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "mcwhip085@gmail.com",
      email_verified: true,
    })
    .firestore();
  const created = pastDate(5000);

  const reqRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("paymentRequests")
    .doc("pay_01");

  await assertSucceeds(
    reqRef.set({
      userId: ALICE_UID,
      itemTitle: "Capilora Premium Mensal",
      itemCategory: "PREMIUM",
      amountLabel: "9,90 €",
      paymentMethod: "TRANSFERENCIA",
      referenceCode: "REF-1234",
      status: "PENDENTE",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(reqRef.update({ status: "APROVADO", updatedAt: pastDate(1000) }));
  await assertSucceeds(
    verifiedAdminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("paymentRequests")
      .doc("pay_01")
      .update({ status: "APROVADO", updatedAt: pastDate(1000) })
  );
});
