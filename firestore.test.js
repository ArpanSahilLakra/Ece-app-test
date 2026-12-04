const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("lessonProgress").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      preferredLanguage: "Hinglish",
      knowledgeLevel: "Absolute Beginner",
      dailyStudyHours: 2,
      streakDays: 1,
      totalStudyMinutes: 30,
      onboardingCompleted: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("UserProfile: owner can create and partially update; cross-user and ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Arpan",
      preferredLanguage: "Hinglish",
      knowledgeLevel: "Absolute Beginner",
      dailyStudyHours: 2,
      weakSubjects: ["BSC101", "ECE101"],
      examDateMillis: 0,
      streakDays: 1,
      totalStudyMinutes: 45,
      onboardingCompleted: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      streakDays: 2,
      totalStudyMinutes: 90,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field injection fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("LessonProgress, MistakeBook, ExamAttempts, StudyPlans: owner CRUD succeeds, cross-user fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // LessonProgress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").doc("l_ece_u1_1").set({
      userId: ALICE_UID,
      subjectCode: "ECE101",
      unitNumber: 1,
      lessonId: "l_ece_u1_1",
      completed: true,
      masteryScore: 90,
      bookmarked: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("lessonProgress").get()
  );

  // MistakeBook
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mistakeBook").doc("q_m1_1").set({
      userId: ALICE_UID,
      questionId: "q_m1_1",
      subjectCode: "BSC101",
      topic: "Matrices",
      wrongCount: 1,
      reviewIntervalDays: 1,
      nextReviewAtMillis: Date.now() + 86400000,
      resolved: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // ExamAttempt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("examAttempts").doc("attempt_1").set({
      userId: ALICE_UID,
      subjectCode: "ECE101",
      examTitle: "ECE101 JUT Mock Test",
      totalMarks: 70,
      obtainedMarks: 54,
      durationSeconds: 3600,
      weakTopics: ["MOSFET", "Zener Breakdown"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // StudyPlan
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyPlans").doc("plan_30").set({
      userId: ALICE_UID,
      planType: "30_DAY",
      dailyHours: 3,
      prioritySubject: "BSC101",
      completedTasks: ["day1_matrices"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("examAttempts").doc("attempt_bad").set({
      userId: ALICE_UID,
      subjectCode: "ECE101",
      examTitle: "Future Test",
      totalMarks: 70,
      obtainedMarks: 50,
      durationSeconds: 100,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
