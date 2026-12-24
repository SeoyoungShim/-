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
const CHARLIE_UID = "charlie_789";
const FOREST_ID = "HOPE7K3M";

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

test("Unauthenticated users cannot read or write users, forests, or letters", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("forests").doc(FOREST_ID).get());
  await assertFails(unauthDb.collection("forests").get());
  await assertFails(
    unauthDb.collection("forests").doc(FOREST_ID).set({
      inviteCode: FOREST_ID,
      title: "희망의 숲",
      ownerUid: ALICE_UID,
      ownerName: "서영",
      memberUids: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User profile isolation and valid partial updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "서영",
      soundEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeForestId: FOREST_ID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read or mutate Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "해커",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field & future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "미래",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Two-friend Forest creation, invite join, third-party lock, and filtered list", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Alice creates a forest
  await assertSucceeds(
    aliceDb.collection("forests").doc(FOREST_ID).set({
      inviteCode: FOREST_ID,
      title: "희망의 숲",
      ownerUid: ALICE_UID,
      ownerName: "서영",
      memberUids: [ALICE_UID],
      welcomeNote: "어서 와요, 희망의 숲에!",
      discoveredSecrets: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Unfiltered list must fail
  await assertFails(bobDb.collection("forests").get());

  // Bob can peek open forest by exact invite code
  await assertSucceeds(bobDb.collection("forests").doc(FOREST_ID).get());

  // Bob joins forest
  await assertSucceeds(
    bobDb.collection("forests").doc(FOREST_ID).update({
      friendUid: BOB_UID,
      friendName: "지민",
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Both members can list with array-contains filter
  await assertSucceeds(
    aliceDb.collection("forests").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("forests").where("memberUids", "array-contains", BOB_UID).get()
  );

  // Third party Charlie is completely locked out once 2 friends joined
  await assertFails(charlieDb.collection("forests").doc(FOREST_ID).get());
  await assertFails(
    charlieDb.collection("forests").doc(FOREST_ID).update({
      friendUid: CHARLIE_UID,
      friendName: "침입자",
      memberUids: [ALICE_UID, CHARLIE_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Letters create, query alignment, read status update, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("forests").doc(FOREST_ID).set({
      inviteCode: FOREST_ID,
      title: "희망의 숲",
      ownerUid: ALICE_UID,
      ownerName: "서영",
      friendUid: BOB_UID,
      friendName: "지민",
      memberUids: [ALICE_UID, BOB_UID],
      discoveredSecrets: 0,
      createdAt: created,
      updatedAt: created,
    });
  });

  const lettersRef = aliceDb.collection("forests").doc(FOREST_ID).collection("letters");

  // Reject letter with @DocumentId `id` field
  await assertFails(
    lettersRef.doc("letter_bad").set({
      id: "letter_bad",
      forestId: FOREST_ID,
      senderUid: ALICE_UID,
      senderName: "서영",
      recipientName: "지민",
      body: "오늘도 수고했어!",
      stampStyle: "STAR",
      paperTone: "CREAM",
      doodleStyle: "CAT",
      memberUids: [ALICE_UID, BOB_UID],
      readByUids: [ALICE_UID],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid letter create
  await assertSucceeds(
    lettersRef.doc("letter_1").set({
      forestId: FOREST_ID,
      senderUid: ALICE_UID,
      senderName: "서영",
      recipientName: "지민",
      body: "지민아! 오늘도 수고했어 :) 항상 네가 있어서 정말 행복해!",
      stampStyle: "STAR",
      paperTone: "CREAM",
      doodleStyle: "CAT",
      memberUids: [ALICE_UID, BOB_UID],
      readByUids: [ALICE_UID],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob queries letters matching Kotlin repository filter
  await assertSucceeds(
    bobDb
      .collection("forests")
      .doc(FOREST_ID)
      .collection("letters")
      .where("memberUids", "array-contains", BOB_UID)
      .get()
  );

  // Unfiltered list must fail
  await assertFails(
    bobDb.collection("forests").doc(FOREST_ID).collection("letters").get()
  );

  // Bob marks letter as read
  await assertSucceeds(
    bobDb.collection("forests").doc(FOREST_ID).collection("letters").doc("letter_1").update({
      readByUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot rewrite letter body
  await assertFails(
    bobDb.collection("forests").doc(FOREST_ID).collection("letters").doc("letter_1").update({
      body: "변조된 편지",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Charlie cannot read or write letters
  await assertFails(
    charlieDb.collection("forests").doc(FOREST_ID).collection("letters").doc("letter_1").get()
  );
  await assertFails(
    charlieDb.collection("forests").doc(FOREST_ID).collection("letters").where("memberUids", "array-contains", CHARLIE_UID).get()
  );
});
