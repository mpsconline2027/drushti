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

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function validProfile(uid, ts = pastDate(10000)) {
  return {
    userId: uid,
    displayName: "Aarav Deshmukh",
    email: "aarav@example.com",
    targetExam: "MPSC",
    medium: "BILINGUAL",
    activePlan: "FREE",
    studyStreak: 1,
    totalCorrect: 0,
    totalAttempted: 0,
    testsCompleted: 0,
    bookmarkedQuestionIds: [],
    remindedLiveIds: [],
    enrolledCourseIds: [],
    createdAt: ts,
    updatedAt: ts,
  };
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

test("Unauthenticated users cannot read or write any user collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("testAttempts").get());
});

test("Owner can create and partially update profile; cross-user and tampered writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(15000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );

  // Valid partial updates matching DrishtiRepository
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      targetExam: "UPSC",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activePlan: "YEARLY",
      remindedLiveIds: ["live_today_current"],
      updatedAt: pastDate(500),
    })
  );

  // Listing /users is denied
  await assertFails(aliceDb.collection("users").get());

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      activePlan: "YEARLY",
      updatedAt: pastDate(500),
    })
  );

  // Reject ghost field / immutable createdAt mutation / future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      targetExam: "POLICE",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cart items and Book orders enforce owner isolation, schema, and status rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("bk_mpsc_polity").set({
      bookId: "bk_mpsc_polity",
      title: "Bharatachi Rajyaghatna & Prashasan",
      author: "Prof. Vivek Deshmukh",
      examCategory: "MPSC",
      format: "COMBO",
      unitPrice: 485,
      quantity: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("bk_mpsc_polity").update({
      quantity: 2,
      updatedAt: pastDate(1000),
    })
  );

  // Reject invalid quantity > 20 and extra `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("bk_mpsc_polity").update({
      quantity: 25,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("bk_extra").set({
      id: "bk_extra",
      bookId: "bk_extra",
      title: "Extra ID",
      author: "Author",
      examCategory: "UPSC",
      format: "PAPERBACK",
      unitPrice: 300,
      quantity: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Order creation with PLACED status succeeds; DELIVERED status on create fails
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1001").set({
      orderNumber: "DR-123456",
      itemsSummary: "Bharatachi Rajyaghatna x2",
      itemCount: 2,
      totalAmount: 970,
      shippingAddress: "FC Road, Shivajinagar, Pune 411004",
      phone: "9876543210",
      status: "PLACED",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1002").set({
      orderNumber: "DR-999999",
      itemsSummary: "Fake",
      itemCount: 1,
      totalAmount: 100,
      shippingAddress: "Pune 411004",
      phone: "9876543210",
      status: "DELIVERED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Orders cannot be deleted and cannot be read by another user
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1001").delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("orders").get());
});

test("Course progress, live notes, and mock test attempts enforce schema and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(10000);

  // Course progress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("courseProgress").doc("crs_rajyaseva_2026").set({
      courseId: "crs_rajyaseva_2026",
      courseTitle: "MPSC Rajyaseva Integrated Batch",
      completedLessonIds: ["l_rs_1"],
      totalLessons: 5,
      lastLessonTitle: "Syllabus Roadmap",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("courseProgress").doc("crs_rajyaseva_2026").update({
      completedLessonIds: ["l_rs_1", "l_rs_2"],
      lastLessonTitle: "Historical Underpinnings",
      updatedAt: pastDate(1000),
    })
  );

  // Live notes
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("liveNotes").doc("nt_abc123").set({
      liveClassId: "live_now_polity",
      classTitle: "Fundamental Rights vs DPSP",
      text: "Revise Minerva Mills doctrine before prelims.",
      noteType: "NOTE",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("liveNotes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("liveNotes").get());

  // Mock test attempt create succeeds, update denied (immutable historical record)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("testAttempts").doc("att_001").set({
      testId: "tst_mpsc_mini",
      testTitle: "MPSC Rajyaseva Prelims Mini Mock #1",
      examCategory: "MPSC",
      score: 11.5,
      maxScore: 16.0,
      correctCount: 6,
      wrongCount: 1,
      skippedCount: 1,
      totalQuestions: 8,
      durationSeconds: 320,
      accuracyPercent: 85,
      subjectStats: { Polity: "2/2", History: "2/2", Geography: "1/2", Economy: "1/1", "Current Affairs": "0/1" },
      answersMap: { q_rs_1: 1, q_rs_2: 2 },
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("testAttempts").doc("att_001").update({
      accuracyPercent: 100,
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("testAttempts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("testAttempts").get());
});

test("drustiai/data path allows signed-in reads and restricts writes to verified admin", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const studentDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "student@example.com",
    email_verified: true,
  }).firestore();
  const unverifiedAdminDb = testEnv.authenticatedContext("fake_admin", {
    email: "mpsconline2027@gmail.com",
    email_verified: false,
  }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: "mpsconline2027@gmail.com",
    email_verified: true,
  }).firestore();
  const ts = pastDate(5000);

  // Unauthenticated reads/writes denied
  await assertFails(unauthDb.collection("drustiai").doc("data").get());
  await assertFails(unauthDb.collection("drustiai").doc("data").collection("books").get());

  // Non-admin and unverified admin writes denied
  await assertFails(
    studentDb.collection("drustiai").doc("data").set({
      bannerTitle: "Hack",
      bannerSubtitle: "No",
      versionLabel: "1.0",
      updatedAt: ts,
    })
  );
  await assertFails(
    unverifiedAdminDb.collection("drustiai").doc("data").set({
      bannerTitle: "Unverified",
      bannerSubtitle: "No",
      versionLabel: "1.0",
      updatedAt: ts,
    })
  );

  // Verified admin writes succeed and student can read
  await assertSucceeds(
    adminDb.collection("drustiai").doc("data").set({
      bannerTitle: "दृष्टी AI",
      bannerSubtitle: "नवीन २०२६ बॅच व पुस्तके उपलब्ध!",
      versionLabel: "2026.1",
      updatedAt: ts,
    })
  );
  await assertSucceeds(studentDb.collection("drustiai").doc("data").get());

  // Remote book upsert + read
  await assertSucceeds(
    adminDb.collection("drustiai").doc("data").collection("books").doc("bk_new_2026").set({
      bookId: "bk_new_2026",
      title: "नवीन सामान्य ज्ञान ठोकळा",
      subtitle: "MPSC व पोलीस भरती",
      examTrack: "POLICE",
      format: "PAPERBACK",
      price: 299,
      mrp: 450,
      pages: 420,
      edition: "२०२६ आवृत्ती",
      language: "मराठी",
      badge: "नवीन",
      description: "संपूर्ण महाराष्ट्र GK व चालू घडामोडी संकलन.",
      highlights: ["१,०००+ सराव प्रश्न"],
      updatedAt: ts,
    })
  );
  await assertSucceeds(studentDb.collection("drustiai").doc("data").collection("books").get());

  // Student cannot write or delete books
  await assertFails(
    studentDb.collection("drustiai").doc("data").collection("books").doc("bk_new_2026").delete()
  );

  // Ghost field rejected for admin too
  await assertFails(
    adminDb.collection("drustiai").doc("data").collection("books").doc("bk_bad").set({
      bookId: "bk_bad",
      title: "Bad",
      subtitle: "Bad",
      author: "Teacher Name",
      examTrack: "MPSC",
      format: "PAPERBACK",
      price: 100,
      mrp: 200,
      pages: 100,
      edition: "1",
      language: "मराठी",
      badge: "",
      description: "",
      highlights: [],
      updatedAt: ts,
    })
  );
});

