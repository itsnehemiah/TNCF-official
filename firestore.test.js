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

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    username: "Alice",
    email: "alice@example.com",
    themeMode: "LIGHT",
    largeReadingText: false,
    songScriptMode: "BOTH",
    lastBibleBookId: "1cor",
    lastBibleChapter: 1,
    bookmarkedBibleChapters: ["1cor:1"],
    favoriteSongIds: [12, 42],
    hasCompletedSetup: true,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validCustomTheme() {
  return {
    id: "peaceful_sage",
    name: "Peaceful Sage",
    description: "Soft olive calm",
    primaryHex: 0xff2f5d50,
    secondaryHex: 0xffc59b5f,
    tertiaryHex: 0xff7b5e57,
    lightBackgroundHex: 0xfff7faf8,
    lightSurfaceVariantHex: 0xffeaf1ed,
    darkBackgroundHex: 0xff101b17,
    darkSurfaceHex: 0xff182923,
    prefersDark: false,
  };
}

function validPrayer(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    authorName: "Alice",
    message: "Please pray for our fellowship gathering.",
    dateLabel: "19 Dec 2026",
    answered: false,
    prayingCount: 0,
    createdAt: past,
    updatedAt: past,
    ...overrides,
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

test("Unauthenticated user cannot read or write user profiles or prayer requests", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("prayerRequests").get()
  );
});

test("Owner can create, read, and partially update profile including customTheme", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfile(ALICE_UID)));
  await assertSucceeds(profileRef.get());

  // Partial update with customTheme map
  await assertSucceeds(
    profileRef.update({
      customTheme: validCustomTheme(),
      themeMode: "DARK",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Clear customTheme explicitly to null
  await assertSucceeds(
    profileRef.update({
      customTheme: null,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // List on /users collection is denied to protect PII
  await assertFails(aliceDb.collection("users").get());
});

test("Owner cannot spoof userId, mutate createdAt, add ghost fields, or use future timestamp", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertFails(profileRef.set(validProfile(BOB_UID)));
  await assertFails(
    profileRef.set(validProfile(ALICE_UID, { role: "admin" }))
  );
  await assertFails(
    profileRef.set(
      validProfile(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  await assertSucceeds(profileRef.set(validProfile(ALICE_UID)));
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user access to profiles and prayer requests is denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfile(BOB_UID));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("prayerRequests")
      .doc("pr_bob")
      .set(validPrayer(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      username: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("prayerRequests").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("prayerRequests")
      .doc("pr_bob")
      .delete()
  );
});

test("Owner can CRUD personal prayer requests with action-based updates and strict bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const prayersCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("prayerRequests");
  const docRef = prayersCol.doc("prayer_1");

  await assertSucceeds(docRef.set(validPrayer(ALICE_UID)));
  await assertSucceeds(prayersCol.get());

  // Action: toggle answered
  await assertSucceeds(
    docRef.update({
      answered: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action: increment prayingCount
  await assertSucceeds(
    docRef.update({
      prayingCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field `id` (@DocumentId trap)
  await assertFails(
    prayersCol.doc("prayer_2").set(validPrayer(ALICE_UID, { id: "prayer_2" }))
  );

  // Reject oversized message (>1000 chars)
  await assertFails(
    prayersCol
      .doc("prayer_3")
      .set(validPrayer(ALICE_UID, { message: "a".repeat(1001) }))
  );

  // Delete succeeds
  await assertSucceeds(docRef.delete());
});

function validSharedPhoto(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    uploaderName: "Alice",
    title: "Sunday Fellowship Meal",
    caption: "Warm fellowship after worship service",
    category: "FELLOWSHIP",
    visibility: "PUBLIC",
    mimeType: "image/jpeg",
    imageBase64: "A".repeat(256),
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

test("Unauthenticated users cannot read, list, or upload shared photos", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb
      .collection("sharedPhotos")
      .where("visibility", "==", "PUBLIC")
      .get()
  );
  await assertFails(
    unauthDb
      .collection("sharedPhotos")
      .doc("photo_1")
      .set(validSharedPhoto(ALICE_UID))
  );
});

test("Signed-in members can upload, list PUBLIC photos, and see each other's shared photos", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const photoRef = aliceDb.collection("sharedPhotos").doc("photo_1");

  await assertSucceeds(photoRef.set(validSharedPhoto(ALICE_UID)));

  // Matches Kotlin repository query: whereEqualTo("visibility", "PUBLIC").limit(50)
  await assertSucceeds(
    bobDb
      .collection("sharedPhotos")
      .where("visibility", "==", "PUBLIC")
      .limit(50)
      .get()
  );
  await assertSucceeds(bobDb.collection("sharedPhotos").doc("photo_1").get());

  // Unfiltered list query without visibility == 'PUBLIC' must fail
  await assertFails(bobDb.collection("sharedPhotos").get());

  // Bob cannot edit or delete Alice's photo
  await assertFails(
    bobDb.collection("sharedPhotos").doc("photo_1").update({
      title: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("sharedPhotos").doc("photo_1").delete());

  // Alice can update metadata only (not imageBase64 or userId) and delete
  await assertSucceeds(
    photoRef.update({
      title: "Sunday Lunch Together",
      caption: "Updated caption",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    photoRef.update({
      imageBase64: "B".repeat(300),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(photoRef.delete());
});

test("Shared photo validation blocks spoofing, ghost fields, bad mime, and oversized payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("sharedPhotos");

  // Spoofed userId
  await assertFails(col.doc("p_spoof").set(validSharedPhoto(BOB_UID)));
  // Unexpected @DocumentId `id` field
  await assertFails(
    col.doc("p_id").set(validSharedPhoto(ALICE_UID, { id: "p_id" }))
  );
  // Invalid visibility
  await assertFails(
    col.doc("p_priv").set(validSharedPhoto(ALICE_UID, { visibility: "PRIVATE" }))
  );
  // Invalid MIME type
  await assertFails(
    col.doc("p_mime").set(validSharedPhoto(ALICE_UID, { mimeType: "image/svg+xml" }))
  );
  // Invalid category
  await assertFails(
    col.doc("p_cat").set(validSharedPhoto(ALICE_UID, { category: "RANDOM" }))
  );
  // Oversized imageBase64 (> 500000 chars)
  await assertFails(
    col
      .doc("p_big")
      .set(validSharedPhoto(ALICE_UID, { imageBase64: "A".repeat(500001) }))
  );
  // Future timestamp
  await assertFails(
    col
      .doc("p_future")
      .set(validSharedPhoto(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );
});
