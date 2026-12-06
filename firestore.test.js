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
const ADMIN_UID = "owner_superadmin_1";
const ADMIN_EMAIL = "burndnerui@gmail.com";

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
    totalXp: 0,
    streakDays: 1,
    completedLessonIds: [],
    bestQuizScore: 0,
    lastStudyDate: "2026-12-04",
    createdAt: ts,
    updatedAt: ts,
  };
}

function makeValidLeaderboard(uid, ts, role = "MEMBER", muted = false) {
  return {
    userId: uid,
    displayName: "Budi Sensei",
    targetTrack: "JFT_BASIC",
    totalXp: 350,
    level: 3,
    bestQuizScore: 1120,
    streakDays: 5,
    completedCount: 4,
    role,
    muted,
    visibility: "PUBLIC",
    updatedAt: ts,
  };
}

function makeValidCommunityMessage(uid, ts, role = "MEMBER", channel = "UMUM") {
  return {
    authorId: uid,
    authorName: "Budi Sensei",
    authorLevel: 3,
    authorRole: role,
    channel,
    text: "おはようございます！Ada tips lulus JFT-Basic A2?",
    status: "ACTIVE",
    createdAt: ts,
  };
}

function makeValidAnnouncement(uid, ts, active = true) {
  return {
    authorId: uid,
    authorName: "Superadmin Dojo",
    title: "Update Kisi-Kisi JLPT & JFT Terbaru",
    body: "Simulasi ujian JFT-Basic A2 & JLPT N5-N1 sudah diperbarui sesuai standar terbaru.",
    active,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user: denied on all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("leaderboard").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauthDb.collection("community_messages").where("status", "==", "ACTIVE").get());
  await assertFails(unauthDb.collection("announcements").where("active", "==", true).get());
  await assertFails(unauthDb.collection("community_messages").doc("m1").set(makeValidCommunityMessage(ALICE_UID, past)));
});

test("UserProfile: owner create/update works; self-escalation & cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, created)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Nihongo",
      totalXp: 300,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Regular user cannot self-escalate role or unmute
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "SUPERADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      muted: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("Leaderboard: public query succeeds; anti-escalation & Superadmin moderation verified", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set(makeValidLeaderboard(ALICE_UID, ts))
  );

  // Reject self-assigned SUPERADMIN role
  await assertFails(
    bobDb.collection("leaderboard").doc(BOB_UID).set(makeValidLeaderboard(BOB_UID, ts, "SUPERADMIN"))
  );

  // Filtered public query matches Kotlin repository
  await assertSucceeds(
    bobDb.collection("leaderboard").where("visibility", "==", "PUBLIC").get()
  );

  // Unfiltered query must fail
  await assertFails(bobDb.collection("leaderboard").get());

  // Superadmin can mute & grant bonus XP
  await assertSucceeds(
    adminDb.collection("leaderboard").doc(ALICE_UID).update({
      muted: true,
      totalXp: 500,
      level: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Muted user cannot unmute themselves on leaderboard update
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      muted: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("CommunityMessage: learners can chat & delete own; Superadmin can moderate any", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("community_messages").doc("msg_1").set(makeValidCommunityMessage(ALICE_UID, ts))
  );

  // Regular user cannot spoof SUPERADMIN role or another authorId
  await assertFails(
    aliceDb.collection("community_messages").doc("msg_spoof").set(makeValidCommunityMessage(ALICE_UID, ts, "SUPERADMIN"))
  );
  await assertFails(
    aliceDb.collection("community_messages").doc("msg_other").set(makeValidCommunityMessage(BOB_UID, ts))
  );

  // Filtered active query succeeds
  await assertSucceeds(
    bobDb.collection("community_messages").where("status", "==", "ACTIVE").where("channel", "==", "UMUM").get()
  );

  // Bob cannot delete Alice's message
  await assertFails(bobDb.collection("community_messages").doc("msg_1").delete());

  // Superadmin CAN delete Alice's message
  await assertSucceeds(adminDb.collection("community_messages").doc("msg_1").delete());
});

test("Announcements & Superadmin Email Spoofing Defense", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false, // Spoof attack: unverified email must be denied!
  }).firestore();
  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 5000);

  // Regular user & unverified spoofed admin cannot create announcement
  await assertFails(
    aliceDb.collection("announcements").doc("ann_1").set(makeValidAnnouncement(ALICE_UID, ts))
  );
  await assertFails(
    spoofedAdminDb.collection("announcements").doc("ann_spoof").set(makeValidAnnouncement("spoof_uid", ts))
  );

  // Verified Superadmin creates & toggles announcement
  await assertSucceeds(
    verifiedAdminDb.collection("announcements").doc("ann_1").set(makeValidAnnouncement(ADMIN_UID, ts, true))
  );
  await assertSucceeds(
    aliceDb.collection("announcements").where("active", "==", true).get()
  );
  await assertSucceeds(
    verifiedAdminDb.collection("announcements").doc("ann_1").update({
      active: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Only verified bootstrapped Superadmin can write /admins
  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      userId: ALICE_UID,
      grantedBy: ALICE_UID,
      createdAt: ts,
    })
  );
  await assertSucceeds(
    verifiedAdminDb.collection("admins").doc(BOB_UID).set({
      userId: BOB_UID,
      grantedBy: ADMIN_UID,
      createdAt: ts,
    })
  );
});

test("Superadmin rifalos.id@gmail.com (verified vs unverified) & SSW_HOTEL ExamAttempt", async () => {
  const RIFALOS_UID = "rifalos_superadmin_uid";
  const RIFALOS_EMAIL = "rifalos.id@gmail.com";
  const ts = new Date(Date.now() - 5000);

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofedRifalosDb = testEnv.authenticatedContext("spoof_rifalos_uid", {
    email: RIFALOS_EMAIL,
    email_verified: false,
  }).firestore();
  const verifiedRifalosDb = testEnv.authenticatedContext(RIFALOS_UID, {
    email: RIFALOS_EMAIL,
    email_verified: true,
  }).firestore();

  // Seed a community message & leaderboard entry by Alice
  await assertSucceeds(
    aliceDb.collection("community_messages").doc("msg_rifalos_test").set(makeValidCommunityMessage(ALICE_UID, ts))
  );
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set(makeValidLeaderboard(ALICE_UID, ts))
  );

  // Unverified spoof of rifalos.id@gmail.com MUST be denied on all Superadmin ops
  await assertFails(
    spoofedRifalosDb.collection("announcements").doc("ann_rifalos_spoof").set(makeValidAnnouncement("spoof_rifalos_uid", ts))
  );
  await assertFails(
    spoofedRifalosDb.collection("community_messages").doc("msg_rifalos_test").delete()
  );
  await assertFails(
    spoofedRifalosDb.collection("admins").doc(BOB_UID).set({
      userId: BOB_UID,
      grantedBy: "spoof_rifalos_uid",
      createdAt: ts,
    })
  );

  // Verified rifalos.id@gmail.com succeeds on all Superadmin ops
  await assertSucceeds(
    verifiedRifalosDb.collection("announcements").doc("ann_rifalos").set(makeValidAnnouncement(RIFALOS_UID, ts, true))
  );
  await assertSucceeds(
    verifiedRifalosDb.collection("leaderboard").doc(ALICE_UID).update({
      muted: true,
      totalXp: 600,
      level: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    verifiedRifalosDb.collection("community_messages").doc("msg_rifalos_test").delete()
  );
  await assertSucceeds(
    verifiedRifalosDb.collection("admins").doc(BOB_UID).set({
      userId: BOB_UID,
      grantedBy: RIFALOS_UID,
      createdAt: ts,
    })
  );

  // SSW_HOTEL exam attempt is accepted by validation rules
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("exam_attempts").doc("att_hotel_1").set({
      userId: ALICE_UID,
      examType: "SSW_HOTEL",
      examTitle: "Simulasi SSW Perhotelan (宿泊業)",
      score: 80,
      maxScore: 100,
      correctCount: 8,
      totalQuestions: 10,
      passed: true,
      durationSeconds: 320,
      createdAt: ts,
    })
  );
});

test("Security: Muted user blocked server-side from chat & secondary admin cannot moderate Superadmin", async () => {
  const OWNER_UID = "owner_uid_1";
  const OWNER_EMAIL = "burndnerui@gmail.com";
  const SEC_ADMIN_UID = "secondary_admin_uid";
  const ts = new Date(Date.now() - 5000);

  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const secAdminDb = testEnv.authenticatedContext(SEC_ADMIN_UID).firestore();

  await assertSucceeds(
    ownerDb.collection("leaderboard").doc(OWNER_UID).set(makeValidLeaderboard(OWNER_UID, ts, "SUPERADMIN", false))
  );
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set(makeValidLeaderboard(ALICE_UID, ts, "MEMBER", false))
  );
  await assertSucceeds(
    secAdminDb.collection("leaderboard").doc(SEC_ADMIN_UID).set(makeValidLeaderboard(SEC_ADMIN_UID, ts, "MEMBER", false))
  );

  // Owner promotes SEC_ADMIN_UID to Superadmin
  await assertSucceeds(
    ownerDb.collection("admins").doc(SEC_ADMIN_UID).set({
      userId: SEC_ADMIN_UID,
      grantedBy: OWNER_UID,
      createdAt: ts,
    })
  );

  // Secondary admin CAN mute regular member Alice
  await assertSucceeds(
    secAdminDb.collection("leaderboard").doc(ALICE_UID).update({
      muted: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Muted Alice MUST be rejected server-side when trying to post a community message
  await assertFails(
    aliceDb.collection("community_messages").doc("msg_muted_alice").set(makeValidCommunityMessage(ALICE_UID, ts))
  );

  // Secondary admin MUST NOT be able to mute or alter XP of Owner
  await assertFails(
    secAdminDb.collection("leaderboard").doc(OWNER_UID).update({
      muted: true,
      totalXp: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Owner CAN unmute Alice, after which Alice can post again
  await assertSucceeds(
    ownerDb.collection("leaderboard").doc(ALICE_UID).update({
      muted: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("community_messages").doc("msg_unmuted_alice").set(makeValidCommunityMessage(ALICE_UID, ts))
  );
});

test("Security: Top Player anti-inflation & secondary admin delete/get protection", async () => {
  const OWNER_UID = "owner_uid_2";
  const OWNER_EMAIL = "burndnerui@gmail.com";
  const SEC_ADMIN_UID = "sec_admin_uid_2";
  const ts = new Date(Date.now() - 5000);

  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const secAdminDb = testEnv.authenticatedContext(SEC_ADMIN_UID).firestore();

  await assertSucceeds(ownerDb.collection("users").doc(OWNER_UID).set(makeValidProfile(OWNER_UID, ts)));
  await assertSucceeds(ownerDb.collection("leaderboard").doc(OWNER_UID).set(makeValidLeaderboard(OWNER_UID, ts, "SUPERADMIN", false)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeValidProfile(ALICE_UID, ts)));
  await assertSucceeds(
    ownerDb.collection("admins").doc(SEC_ADMIN_UID).set({
      userId: SEC_ADMIN_UID,
      grantedBy: OWNER_UID,
      createdAt: ts,
    })
  );

  // Reject creating profile with pre-inflated XP
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      ...makeValidProfile(BOB_UID, ts),
      totalXp: 99999,
    })
  );

  // Reject creating leaderboard entry with fake XP or mismatched level (0 XP vs Lv.200)
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      ...makeValidLeaderboard(ALICE_UID, ts),
      totalXp: 50000,
      level: 200,
      bestQuizScore: 0,
      completedCount: 0,
    })
  );
  await assertFails(
    bobDb.collection("leaderboard").doc(BOB_UID).set({
      ...makeValidLeaderboard(BOB_UID, ts),
      totalXp: 0,
      level: 50,
    })
  );

  // Valid leaderboard creation matching Alice's user profile (0 XP, Lv.1)
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      ...makeValidLeaderboard(ALICE_UID, ts),
      totalXp: 0,
      level: 1,
      bestQuizScore: 0,
      completedCount: 0,
    })
  );

  // Reject jumping user XP by +10000 in a single write
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 10000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Secondary admin CANNOT delete Owner's leaderboard entry or read Owner's private user profile
  await assertFails(secAdminDb.collection("leaderboard").doc(OWNER_UID).delete());
  await assertFails(secAdminDb.collection("users").doc(OWNER_UID).get());
});



