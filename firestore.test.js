const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_learner_1";
const BOB_UID = "bob_learner_2";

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

function makeValidProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Budi Sensei",
    targetTrack: "JFT_BASIC",
    totalXp: 120,
    streakDays: 3,
    completedLessonIds: ["kana_hira_a", "jft_unit_1"],
    bestQuizScore: 850,
    lastStudyDate: "2026-12-04",
    createdAt: ts,
    updatedAt: ts,
  };
}

function makeValidExamAttempt(uid, ts) {
  return {
    userId: uid,
    examType: "JFT_BASIC",
    examTitle: "Simulasi JFT-Basic A2 Resmi",
    score: 215,
    maxScore: 250,
    correctCount: 17,
    totalQuestions: 20,
    passed: true,
    durationSeconds: 740,
    createdAt: ts,
  };
}

function makeValidStudyCard(uid, ts) {
  return {
    userId: uid,
    japanese: "気をつける",
    reading: "きをつける (ki wo tsukeru)",
    meaning: "Berhati-hati / waspada",
    category: "SSW",
    level: "JFT_A2",
    note: "Sering muncul di keselamatan kerja pabrik & kaigo",
    mastered: false,
    reviewCount: 1,
    createdAt: ts,
    updatedAt: ts,
  };
}

function makeValidGameScore(uid, ts) {
  return {
    userId: uid,
    gameMode: "KANA_SPRINT",
    score: 940,
    accuracyPercent: 92,
    maxCombo: 11,
    xpEarned: 95,
    createdAt: ts,
  };
}

test("Unauthenticated user: denied on all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, past)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("exam_attempts").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("study_cards").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("game_scores").get());
});

test("UserProfile: owner create, partial update, shadow field & immutable guard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, created))
  );

  // Partial update mirroring Kotlin repository
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      targetTrack: "JLPT_N3",
      totalXp: 250,
      streakDays: 4,
      completedLessonIds: ["kana_hira_a", "jft_unit_1", "jlpt_n5_vocab_1"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost/shadow field on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mutating createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid track enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      targetTrack: "HACKED_TRACK",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 300,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user isolation
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ totalXp: 9999, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobDb.collection("users").get());
});

test("ExamAttempt: owner create, list, delete; immutable update denied; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Empty subcollection list must succeed for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("exam_attempts").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("exam_attempts").doc("att_1")
      .set(makeValidExamAttempt(ALICE_UID, ts))
  );

  // Ordered query matching Kotlin repository
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("exam_attempts")
      .orderBy("createdAt", "desc")
      .get()
  );

  // Reject score > maxScore
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("exam_attempts").doc("att_bad")
      .set({ ...makeValidExamAttempt(ALICE_UID, ts), score: 300, maxScore: 250 })
  );

  // Reject @DocumentId "id" key inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("exam_attempts").doc("att_id")
      .set({ ...makeValidExamAttempt(ALICE_UID, ts), id: "att_id" })
  );

  // Reject update (immutable history)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("exam_attempts").doc("att_1")
      .update({ score: 250 })
  );

  // Cross-user denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("exam_attempts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("exam_attempts").doc("att_1").delete());

  // Owner delete succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("exam_attempts").doc("att_1").delete()
  );
});

test("StudyCard: owner CRUD, review update, validation bounds, cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_cards").doc("card_1")
      .set(makeValidStudyCard(ALICE_UID, ts))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_cards").doc("card_1")
      .update({
        mastered: true,
        reviewCount: 2,
        note: "Sudah hafal untuk SSW Kaigo!",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject empty Japanese text
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_cards").doc("card_bad")
      .set({ ...makeValidStudyCard(ALICE_UID, ts), japanese: "" })
  );

  // Cross-user denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("study_cards").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("study_cards").doc("card_1").delete());

  // Owner list & delete succeed
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("study_cards").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_cards").doc("card_1").delete()
  );
});

test("GameScore: owner create, list, delete; bounds & cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_scores").doc("gs_1")
      .set(makeValidGameScore(ALICE_UID, ts))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_scores")
      .orderBy("createdAt", "desc")
      .get()
  );

  // Reject invalid gameMode
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_scores").doc("gs_bad")
      .set({ ...makeValidGameScore(ALICE_UID, ts), gameMode: "INVALID_GAME" })
  );

  // Reject accuracyPercent > 100
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_scores").doc("gs_acc")
      .set({ ...makeValidGameScore(ALICE_UID, ts), accuracyPercent: 120 })
  );

  // Cross-user denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("game_scores").get());
});
