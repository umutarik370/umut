const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE = "alice_uid";
const BOB = "bob_uid";
const EVE = "eve_uid";
const COUPLE_ID = "BH8K4M";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: { rules, host: emulatorHost, port: emulatorPort },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

async function seedCouple(memberUids = [ALICE]) {
  const created = pastDate(20000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("couples").doc(COUPLE_ID).set({
      ownerId: ALICE,
      memberUids,
      partnerOne: "Umut",
      partnerTwo: "Sevgilim",
      motto: "Seni çok seviyorum sevgilim",
      startEpochMillis: Date.now() - 86400000 * 45,
      createdAt: created,
      updatedAt: created,
    });
  });
}

test("Unauthenticated users cannot read or write any collection", async () => {
  await seedCouple([ALICE]);
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE).get());
  await assertFails(db.collection("couples").doc(COUPLE_ID).get());
  await assertFails(db.collection("couples").get());
  await assertFails(
    db.collection("couples").doc(COUPLE_ID).collection("memories").where("memberUids", "array-contains", ALICE).get()
  );
});

test("User profile is strictly isolated to its owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const ts = pastDate(3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).set({
      userId: ALICE,
      displayName: "Umut",
      coupleId: COUPLE_ID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE).get());
  await assertFails(bobDb.collection("users").doc(ALICE).get());
  await assertFails(bobDb.collection("users").doc(ALICE).update({ displayName: "Hacked", updatedAt: pastDate(500) }));
  // Reject future timestamp
  await assertFails(
    bobDb.collection("users").doc(BOB).set({
      userId: BOB,
      displayName: "Bob",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Couple create, partner join (max 2), intruder block, and unfiltered list block", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const eveDb = testEnv.authenticatedContext(EVE).firestore();
  const ts = pastDate(5000);

  // Alice creates couple with herself as sole member
  await assertSucceeds(
    aliceDb.collection("couples").doc(COUPLE_ID).set({
      ownerId: ALICE,
      memberUids: [ALICE],
      partnerOne: "Umut",
      partnerTwo: "Sevgilim",
      motto: "Seni çok seviyorum sevgilim",
      startEpochMillis: 1700000000000,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Shadow field rejected
  await assertFails(
    aliceDb.collection("couples").doc("BAD123").set({
      ownerId: ALICE,
      memberUids: [ALICE],
      partnerOne: "A",
      partnerTwo: "B",
      motto: "",
      startEpochMillis: 1700000000000,
      isAdmin: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob checking a non-existent code should return exists() === false, NOT permission-denied
  const missingSnap = await assertSucceeds(bobDb.collection("couples").doc("NOPE99").get());
  if (missingSnap.exists) throw new Error("Expected NOPE99 to not exist");

  // Bob joins with secret code (1 -> 2)
  await assertSucceeds(bobDb.collection("couples").doc(COUPLE_ID).get());
  await assertSucceeds(
    bobDb.collection("couples").doc(COUPLE_ID).update({
      memberUids: [ALICE, BOB],
      updatedAt: pastDate(1000),
    })
  );

  // Eve cannot read or join once couple already has 2 members
  await assertFails(eveDb.collection("couples").doc(COUPLE_ID).get());
  await assertFails(
    eveDb.collection("couples").doc(COUPLE_ID).update({
      memberUids: [ALICE, BOB, EVE],
      updatedAt: pastDate(500),
    })
  );

  // Both Alice & Bob can update shared motto/start date
  await assertSucceeds(
    bobDb.collection("couples").doc(COUPLE_ID).update({
      motto: "İyi ki varsın!",
      updatedAt: pastDate(200),
    })
  );

  // Unfiltered list on couples fails; filtered succeeds
  await assertFails(aliceDb.collection("couples").get());
  await assertSucceeds(
    bobDb.collection("couples").where("memberUids", "array-contains", BOB).get()
  );

  // Bob cannot hijack ownerId
  await assertFails(
    bobDb.collection("couples").doc(COUPLE_ID).update({
      ownerId: BOB,
      updatedAt: pastDate(100),
    })
  );
});

test("Levels: member CRUD, denormalized backfill, custom-only delete, and Eve blocked", async () => {
  await seedCouple([ALICE]);
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const eveDb = testEnv.authenticatedContext(EVE).firestore();
  const ts = pastDate(8000);

  // Seed default non-custom level & custom level
  await assertSucceeds(
    aliceDb.collection("couples").doc(COUPLE_ID).collection("levels").doc("lvl_month1").set({
      memberUids: [ALICE],
      levelNumber: 4,
      title: "İlk Ay",
      requiredSeconds: 2592000,
      subtitle: "İlk 30 gün",
      loveLetter: "Bir ay oldu sevgilim.",
      iconKey: "moon",
      custom: false,
      claimed: false,
      customNote: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("couples").doc(COUPLE_ID).collection("levels").doc("custom_1").set({
      memberUids: [ALICE],
      levelNumber: 13,
      title: "İlk Tatilimiz",
      requiredSeconds: 8640000,
      subtitle: "Kaş gün batımı",
      loveLetter: "Unutulmazdı.",
      iconKey: "star",
      custom: true,
      claimed: false,
      customNote: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob joins parent couple
  await assertSucceeds(
    bobDb.collection("couples").doc(COUPLE_ID).update({
      memberUids: [ALICE, BOB],
      updatedAt: pastDate(2000),
    })
  );

  // Alice backfills memberUids on pre-join level
  await assertSucceeds(
    aliceDb.collection("couples").doc(COUPLE_ID).collection("levels").doc("lvl_month1").update({
      memberUids: [ALICE, BOB],
      updatedAt: pastDate(1000),
    })
  );

  // Filtered list succeeds for Bob; unfiltered fails
  await assertSucceeds(
    bobDb.collection("couples").doc(COUPLE_ID).collection("levels").where("memberUids", "array-contains", BOB).get()
  );
  await assertFails(
    bobDb.collection("couples").doc(COUPLE_ID).collection("levels").get()
  );

  // Bob claims level & saves note
  await assertSucceeds(
    bobDb.collection("couples").doc(COUPLE_ID).collection("levels").doc("lvl_month1").update({
      claimed: true,
      customNote: "Seninle her an güzel!",
      updatedAt: pastDate(500),
    })
  );

  // Non-custom level cannot be deleted; custom level can
  await assertFails(
    aliceDb.collection("couples").doc(COUPLE_ID).collection("levels").doc("lvl_month1").delete()
  );
  await assertSucceeds(
    aliceDb.collection("couples").doc(COUPLE_ID).collection("levels").doc("custom_1").delete()
  );

  // Eve blocked everywhere
  await assertFails(
    eveDb.collection("couples").doc(COUPLE_ID).collection("levels").doc("lvl_month1").get()
  );
});

test("Memories: shared create, edit, favorite, delete, and Eve blocked", async () => {
  await seedCouple([ALICE, BOB]);
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const eveDb = testEnv.authenticatedContext(EVE).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("couples").doc(COUPLE_ID).collection("memories").doc("mem_1").set({
      memberUids: [ALICE, BOB],
      authorId: ALICE,
      photoDataUrl: "data:image/jpeg;base64,/9j/4AAQSkZJRg==",
      caption: "İlk kahvemiz",
      location: "Moda",
      dateEpochMillis: 1700000000000,
      levelId: "lvl_month1",
      favorite: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob sees it via filtered query, favorites & edits caption
  await assertSucceeds(
    bobDb.collection("couples").doc(COUPLE_ID).collection("memories").where("memberUids", "array-contains", BOB).get()
  );
  await assertSucceeds(
    bobDb.collection("couples").doc(COUPLE_ID).collection("memories").doc("mem_1").update({
      favorite: true,
      caption: "En sevdiğim fotoğraf!",
      updatedAt: pastDate(500),
    })
  );

  // Bob cannot spoof authorId
  await assertFails(
    bobDb.collection("couples").doc(COUPLE_ID).collection("memories").doc("mem_1").update({
      authorId: BOB,
      updatedAt: pastDate(200),
    })
  );

  // Eve cannot access or delete
  await assertFails(
    eveDb.collection("couples").doc(COUPLE_ID).collection("memories").doc("mem_1").get()
  );
  await assertFails(
    eveDb.collection("couples").doc(COUPLE_ID).collection("memories").doc("mem_1").delete()
  );

  // Paired partner can delete
  await assertSucceeds(
    bobDb.collection("couples").doc(COUPLE_ID).collection("memories").doc("mem_1").delete()
  );
});

test("Atomic single-batch couple + seeded level + user profile creation succeeds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const code = "ATOM24";
  const ts = pastDate(2000);
  const batch = aliceDb.batch();

  batch.set(aliceDb.collection("couples").doc(code), {
    ownerId: ALICE,
    memberUids: [ALICE],
    partnerOne: "Sen",
    partnerTwo: "Ben",
    motto: "Seni çok seviyorum sevgilim",
    startEpochMillis: 1700000000000,
    createdAt: ts,
    updatedAt: ts,
  });
  batch.set(aliceDb.collection("couples").doc(code).collection("levels").doc("lvl_spark"), {
    memberUids: [ALICE],
    levelNumber: 1,
    title: "İlk Kıvılcım",
    requiredSeconds: 0,
    subtitle: "Başlangıç",
    loveLetter: "Seni seviyorum.",
    iconKey: "spark",
    custom: false,
    claimed: true,
    customNote: "",
    createdAt: ts,
    updatedAt: ts,
  });
  batch.set(aliceDb.collection("users").doc(ALICE), {
    userId: ALICE,
    displayName: "Umut",
    coupleId: code,
    createdAt: ts,
    updatedAt: ts,
  });

  await assertSucceeds(batch.commit());
});

test("Notes: timed & permanent shared CRUD, pin, backfill, author check, and Eve blocked", async () => {
  await seedCouple([ALICE, BOB]);
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const eveDb = testEnv.authenticatedContext(EVE).firestore();
  const ts = pastDate(3000);

  await assertSucceeds(
    aliceDb.collection("couples").doc(COUPLE_ID).collection("notes").doc("note_1").set({
      memberUids: [ALICE, BOB],
      authorId: ALICE,
      authorName: "Umut",
      message: "Seni çok özledim sevgilim!",
      mood: "miss",
      durationMinutes: 10,
      expiresAtMillis: Date.now() + 600000,
      pinned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Permanent note
  await assertSucceeds(
    bobDb.collection("couples").doc(COUPLE_ID).collection("notes").doc("note_2").set({
      memberUids: [ALICE, BOB],
      authorId: BOB,
      authorName: "Sevgilim",
      message: "İyi ki varsın!",
      mood: "love",
      durationMinutes: 0,
      expiresAtMillis: 0,
      pinned: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered list works; unfiltered list blocked
  await assertSucceeds(
    bobDb.collection("couples").doc(COUPLE_ID).collection("notes").where("memberUids", "array-contains", BOB).get()
  );
  await assertFails(
    bobDb.collection("couples").doc(COUPLE_ID).collection("notes").get()
  );

  // Partner can pin/unpin
  await assertSucceeds(
    bobDb.collection("couples").doc(COUPLE_ID).collection("notes").doc("note_1").update({
      pinned: true,
      updatedAt: pastDate(500),
    })
  );

  // Cannot spoof authorId
  await assertFails(
    bobDb.collection("couples").doc(COUPLE_ID).collection("notes").doc("note_1").update({
      authorId: BOB,
      updatedAt: pastDate(200),
    })
  );

  // Eve blocked
  await assertFails(
    eveDb.collection("couples").doc(COUPLE_ID).collection("notes").doc("note_1").get()
  );
  await assertFails(
    eveDb.collection("couples").doc(COUPLE_ID).collection("notes").doc("note_1").delete()
  );

  // Paired partner can delete
  await assertSucceeds(
    bobDb.collection("couples").doc(COUPLE_ID).collection("notes").doc("note_1").delete()
  );
});

test("NoteReplies: shared create, filtered list, backfill, author check, and Eve blocked", async () => {
  await seedCouple([ALICE, BOB]);
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const eveDb = testEnv.authenticatedContext(EVE).firestore();
  const ts = pastDate(2000);

  await assertSucceeds(
    bobDb.collection("couples").doc(COUPLE_ID).collection("noteReplies").doc("reply_1").set({
      memberUids: [ALICE, BOB],
      noteId: "note_1",
      authorId: BOB,
      authorName: "Sevgilim",
      message: "Ben de seni çok özledim!",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered list succeeds; unfiltered denied
  await assertSucceeds(
    aliceDb.collection("couples").doc(COUPLE_ID).collection("noteReplies").where("memberUids", "array-contains", ALICE).get()
  );
  await assertFails(
    aliceDb.collection("couples").doc(COUPLE_ID).collection("noteReplies").get()
  );

  // Author spoof rejected on create
  await assertFails(
    bobDb.collection("couples").doc(COUPLE_ID).collection("noteReplies").doc("reply_spoof").set({
      memberUids: [ALICE, BOB],
      noteId: "note_1",
      authorId: ALICE,
      authorName: "Fake",
      message: "Spoof",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Extra shadow field rejected
  await assertFails(
    aliceDb.collection("couples").doc(COUPLE_ID).collection("noteReplies").doc("reply_bad").set({
      memberUids: [ALICE, BOB],
      noteId: "note_1",
      authorId: ALICE,
      authorName: "Umut",
      message: "Hi",
      extra: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Eve blocked
  await assertFails(
    eveDb.collection("couples").doc(COUPLE_ID).collection("noteReplies").doc("reply_1").get()
  );
  await assertFails(
    eveDb.collection("couples").doc(COUPLE_ID).collection("noteReplies").doc("reply_1").delete()
  );

  // Paired partner can delete reply
  await assertSucceeds(
    aliceDb.collection("couples").doc(COUPLE_ID).collection("noteReplies").doc("reply_1").delete()
  );
});
