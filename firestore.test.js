const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const ADMIN_EMAIL = "202551211051@student.sust.edu";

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

test("Unauthenticated users cannot read or write protected collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("students").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("hub_public").doc("live_state").get());
  await assertFails(unauthDb.collection("help_submissions").where("userId", "==", ALICE_UID).get());
  await assertFails(
    unauthDb.collection("help_submissions").doc("sub_1").set({
      userId: ALICE_UID,
      kind: "notes",
      title: "Biochem Notes",
      body: "Summary",
      status: "open",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Student workspace: owner can create/update with verified email, cross-user and tampered payloads fail", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@student.sust.edu",
      email_verified: true,
    })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, {
      email: "bob@student.sust.edu",
      email_verified: true,
    })
    .firestore();

  const created = new Date(Date.now() - 5000);
  await assertSucceeds(
    aliceDb.collection("students").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "alice@student.sust.edu",
      displayName: "Alice",
      planner: { exams: [], tasks: [], att: {}, focus: { completed: 2 } },
      gpa: { grades: {}, saved: [], target: { targetCgpa: 3.75 } },
      scheduleNotes: { "GEB 0512 1231": "Room 302" },
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("students").doc(ALICE_UID).update({
      scheduleNotes: { "GEB 0512 1231": "Room 305" },
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt or uid tampering must fail
  await assertFails(
    aliceDb.collection("students").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field must fail
  await assertFails(
    aliceDb.collection("students").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write must fail
  await assertFails(bobDb.collection("students").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("students").doc(ALICE_UID).update({
      displayName: "Hijack",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Help submissions: owner CRUD + filtered list succeed; unfiltered query & cross-user fail", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@student.sust.edu", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@student.sust.edu", email_verified: true })
    .firestore();

  const created = new Date(Date.now() - 5000);
  await assertSucceeds(
    aliceDb.collection("help_submissions").doc("sub_alice_1").set({
      userId: ALICE_UID,
      kind: "notes",
      title: "Cytology Slide Deck",
      body: "Shared Drive link for Week 3 lectures.",
      courseCode: "GEB 0512 1233",
      status: "open",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered query matching Kotlin repository succeeds
  await assertSucceeds(
    aliceDb.collection("help_submissions").where("userId", "==", ALICE_UID).get()
  );

  // Unfiltered query must fail
  await assertFails(aliceDb.collection("help_submissions").get());

  // Cross-user read/update must fail
  await assertFails(bobDb.collection("help_submissions").doc("sub_alice_1").get());
  await assertFails(
    bobDb.collection("help_submissions").doc("sub_alice_1").update({
      title: "Tampered",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // User cannot mark own submission resolved (terminal/admin transition)
  await assertFails(
    aliceDb.collection("help_submissions").doc("sub_alice_1").update({
      status: "resolved",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Hub public snapshot: signed-in student reads, only verified admin writes", async () => {
  const adminDb = testEnv
    .authenticatedContext("admin_uid_01", { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const studentDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@student.sust.edu", email_verified: true })
    .firestore();

  const payload = {
    notices: [{ id: "n1", title: "Lab Quiz", cat: "পরীক্ষা", date: "2026-12-06", pinned: true }],
    updatedByUid: "admin_uid_01",
    updatedAt: new Date(Date.now() - 1000),
  };

  await assertFails(studentDb.collection("hub_public").doc("live_state").set(payload));
  await assertFails(
    spoofedAdminDb.collection("hub_public").doc("live_state").set({
      ...payload,
      updatedByUid: "spoof_uid",
    })
  );

  await assertSucceeds(adminDb.collection("hub_public").doc("live_state").set({
    ...payload,
    appRelease: {
      latestVersionCode: 2,
      latestVersionName: "1.1",
      releaseNotes: "Auto Profile & Update Checker",
      downloadUrl: "https://github.com/sdshantodas1010-spec/app/releases/latest",
      mandatory: false,
    },
  }));
  await assertSucceeds(studentDb.collection("hub_public").doc("live_state").get());
});

test("Member profiles: auto-created by owner, private from peers, listable only by verified admin", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@student.sust.edu", email_verified: true })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, { email: "bob@student.sust.edu", email_verified: true })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext("admin_uid_01", { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  const ts = new Date(Date.now() - 2000);
  await assertSucceeds(
    aliceDb.collection("member_profiles").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "alice@student.sust.edu",
      displayName: "Alice",
      photoUrl: "https://example.com/a.jpg",
      regNo: "2025512001",
      bloodGroup: "O+",
      appVersion: "1.0 (1)",
      createdAt: ts,
      lastSeenAt: ts,
      updatedAt: ts,
    })
  );

  // Peers cannot read or list other student profiles
  await assertFails(bobDb.collection("member_profiles").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("member_profiles").get());

  // Owner can update own profile; uid cannot be spoofed
  await assertSucceeds(
    aliceDb.collection("member_profiles").doc(ALICE_UID).update({
      bloodGroup: "A+",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can list all member profiles for developer dashboard
  await assertSucceeds(adminDb.collection("member_profiles").get());
});
