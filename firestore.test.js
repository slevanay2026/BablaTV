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

test("Unauthenticated user cannot read or write user profile or sources", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sources").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sources").doc("src_1").set({
      userId: ALICE_UID,
      type: "m3u",
      name: "Kurdish TV",
      url: "https://example.com/kur.m3u",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Authenticated owner can create and update UserProfile, rejects ghost keys and bad timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      preferredLang: "ku",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLang: "ckb",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      preferredLang: "en",
      isAdmin: true,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Authenticated owner can create, list, update, and delete M3U and Xtream sources", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Empty collection list succeeds
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("sources").get());

  // M3U create (without @DocumentId 'id' key)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sources").doc("src_m3u").set({
      userId: ALICE_UID,
      type: "m3u",
      name: "My M3U",
      url: "https://example.com/list.m3u8",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Xtream create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sources").doc("src_xtream").set({
      userId: ALICE_UID,
      type: "xtream",
      name: "My Xtream",
      server: "http://188.72.5.30:8080",
      username: "ALSARD",
      password: "555666",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject payload containing redundant @DocumentId 'id' key
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sources").doc("src_bad").set({
      id: "src_bad",
      userId: ALICE_UID,
      type: "m3u",
      name: "Bad",
      url: "https://example.com/list.m3u8",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sources").doc("src_future").set({
      userId: ALICE_UID,
      type: "m3u",
      name: "Future",
      url: "https://example.com/list.m3u8",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sources").doc("src_m3u").update({
      name: "Updated M3U",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sources").doc("src_m3u").delete()
  );
});

test("Cross-user isolation: Bob cannot read or mutate Alice sources", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).collection("sources").doc("alice_src").set({
      userId: ALICE_UID,
      type: "m3u",
      name: "Alice List",
      url: "https://example.com/alice.m3u",
      createdAt: past,
      updatedAt: past,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sources").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sources").doc("alice_src").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sources").doc("alice_src").delete());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("sources").doc("bob_spoof").set({
      userId: ALICE_UID,
      type: "m3u",
      name: "Spoof",
      url: "https://example.com/spoof.m3u",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("App stats & installs: atomic single increment allowed, tampering and listing rejected", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const install1 = "inst-1111-2222-3333";
  const install2 = "inst-4444-5555-6666";
  const past = new Date(Date.now() - 2000);

  // Reading app_stats/global is allowed; listing collections is forbidden
  await assertSucceeds(unauthDb.collection("app_stats").doc("global").get());
  await assertFails(unauthDb.collection("app_stats").get());
  await assertFails(unauthDb.collection("installs").get());
  await assertFails(unauthDb.collection("installs").doc(install1).get());

  // Standalone write to app_stats without atomic install doc fails
  await assertFails(
    unauthDb.collection("app_stats").doc("global").set({
      installCount: 1,
      lastInstallId: install1,
      updatedAt: past,
    })
  );

  // Atomic batch creating first install + app_stats/global (count = 1) succeeds
  const batch1 = unauthDb.batch();
  batch1.set(unauthDb.collection("installs").doc(install1), {
    installId: install1,
    createdAt: past,
  });
  batch1.set(unauthDb.collection("app_stats").doc("global"), {
    installCount: 1,
    lastInstallId: install1,
    updatedAt: past,
  });
  await assertSucceeds(batch1.commit());

  // Re-using same installId to increment again fails
  const replayBatch = unauthDb.batch();
  replayBatch.set(unauthDb.collection("installs").doc(install1), {
    installId: install1,
    createdAt: new Date(Date.now() - 1000),
  });
  replayBatch.update(unauthDb.collection("app_stats").doc("global"), {
    installCount: 2,
    lastInstallId: install1,
    updatedAt: new Date(Date.now() - 1000),
  });
  await assertFails(replayBatch.commit());

  // Jumping installCount by +5 fails
  const jumpBatch = unauthDb.batch();
  jumpBatch.set(unauthDb.collection("installs").doc(install2), {
    installId: install2,
    createdAt: new Date(Date.now() - 1000),
  });
  jumpBatch.update(unauthDb.collection("app_stats").doc("global"), {
    installCount: 6,
    lastInstallId: install2,
    updatedAt: new Date(Date.now() - 1000),
  });
  await assertFails(jumpBatch.commit());

  // Legitimate second device atomic increment (+1) succeeds
  const batch2 = unauthDb.batch();
  batch2.set(unauthDb.collection("installs").doc(install2), {
    installId: install2,
    createdAt: new Date(Date.now() - 500),
  });
  batch2.update(unauthDb.collection("app_stats").doc("global"), {
    installCount: 2,
    lastInstallId: install2,
    updatedAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(batch2.commit());
});

test("App releases: public get allowed, list/delete/non-admin/unverified email denied, verified admin create & update allowed", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "akm4312064@gmail.com",
    email_verified: false,
  }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid_1", {
    email: "akm4312064@gmail.com",
    email_verified: true,
  }).firestore();

  const past = new Date(Date.now() - 2000);
  const validPayload = {
    latestVersionCode: 2,
    latestVersionName: "1.1",
    downloadUrl: "https://t.me/slvytv",
    releaseNotes: "Yeni kanallar ve düzeltmeler",
    forceUpdate: false,
    updatedByUid: "admin_uid_1",
    updatedAt: past,
  };

  // Public get on 'latest' allowed; listing collection denied
  await assertSucceeds(unauthDb.collection("app_releases").doc("latest").get());
  await assertFails(unauthDb.collection("app_releases").get());

  // Unauthenticated, regular user, and unverified admin email spoof cannot publish
  await assertFails(unauthDb.collection("app_releases").doc("latest").set(validPayload));
  await assertFails(
    aliceDb.collection("app_releases").doc("latest").set({
      ...validPayload,
      updatedByUid: ALICE_UID,
    })
  );
  await assertFails(
    spoofAdminDb.collection("app_releases").doc("latest").set({
      ...validPayload,
      updatedByUid: "spoof_uid",
    })
  );

  // Ghost field or invalid downloadUrl rejected even for verified admin
  await assertFails(
    adminDb.collection("app_releases").doc("latest").set({
      ...validPayload,
      extraField: "bad",
    })
  );
  await assertFails(
    adminDb.collection("app_releases").doc("latest").set({
      ...validPayload,
      downloadUrl: "ftp://bad.example.com/app.apk",
    })
  );

  // Verified admin create & update succeed; delete denied
  await assertSucceeds(adminDb.collection("app_releases").doc("latest").set(validPayload));
  await assertSucceeds(
    adminDb.collection("app_releases").doc("latest").update({
      latestVersionCode: 3,
      latestVersionName: "1.2",
      updatedByUid: "admin_uid_1",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(adminDb.collection("app_releases").doc("latest").delete());
});

