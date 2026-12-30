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
const EVE_UID = "eve_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function friendshipId(uidA, uidB) {
  return [uidA, uidB].sort().join("_");
}

function makeProfile(uid, username, displayName, ageTier = "junior") {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    username,
    displayName,
    searchName: displayName.toLowerCase(),
    ageTier,
    colorId: "google_blue",
    moodId: "happy",
    statusText: "Salut pe Helptiume!",
    totalBumps: 0,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot read or write profiles or friendships", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("public_profiles").limit(10).get());
  await assertFails(
    unauthDb
      .collection("public_profiles")
      .doc(ALICE_UID)
      .set(makeProfile(ALICE_UID, "alice_ro", "Alice"))
  );
  await assertFails(
    unauthDb.collection("friendships").where("memberUids", "array-contains", ALICE_UID).get()
  );
});

test("Public profile creation, PII rejection, search, and partial update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Valid create matching Kotlin payload (no @DocumentId id field)
  await assertSucceeds(
    aliceDb
      .collection("public_profiles")
      .doc(ALICE_UID)
      .set(makeProfile(ALICE_UID, "alice_10", "Alice"))
  );

  // Reject PII ghost field (email)
  await assertFails(
    bobDb
      .collection("public_profiles")
      .doc(BOB_UID)
      .set({
        ...makeProfile(BOB_UID, "bob_14", "Bob", "teens"),
        email: "bob@example.com",
      })
  );

  // Reject creating another user's profile
  await assertFails(
    bobDb
      .collection("public_profiles")
      .doc("charlie_1")
      .set(makeProfile(ALICE_UID, "spoofed", "Spoofed"))
  );

  // Reject future timestamp
  await assertFails(
    bobDb
      .collection("public_profiles")
      .doc(BOB_UID)
      .set({
        ...makeProfile(BOB_UID, "bob_14", "Bob"),
        createdAt: new Date(Date.now() + 60000),
      })
  );

  // Prefix search query with limit <= 30 succeeds
  await assertSucceeds(
    bobDb
      .collection("public_profiles")
      .orderBy("searchName")
      .startAt("ali")
      .endAt("ali\uf8ff")
      .limit(20)
      .get()
  );

  // Exact username lookup succeeds
  await assertSucceeds(
    bobDb.collection("public_profiles").where("username", "==", "alice_10").limit(10).get()
  );

  // Unbounded list query (no limit or > 30) fails
  await assertFails(bobDb.collection("public_profiles").get());

  // Partial update by owner succeeds
  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).update({
      displayName: "Alice Nova",
      searchName: "alice nova",
      moodId: "curious",
      statusText: "Gata de teme",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user update fails
  await assertFails(
    bobDb.collection("public_profiles").doc(ALICE_UID).update({
      displayName: "Hacked",
      searchName: "hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Friendship lifecycle, Bump updates, and real-time chat isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const fId = friendshipId(ALICE_UID, BOB_UID);
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set(makeProfile(ALICE_UID, "alice_ro", "Alice"))
  );
  await assertSucceeds(
    bobDb.collection("public_profiles").doc(BOB_UID).set(makeProfile(BOB_UID, "bob_ro", "Bob"))
  );

  // Alice sends a pending friend request to Bob
  await assertSucceeds(
    aliceDb.collection("friendships").doc(fId).set({
      memberUids: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      receiverId: BOB_UID,
      senderName: "Alice",
      senderColorId: "google_blue",
      receiverName: "Bob",
      receiverColorId: "emerald",
      status: "pending",
      bumpCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice cannot self-accept her own request
  await assertFails(
    aliceDb.collection("friendships").doc(fId).update({
      status: "accepted",
      receiverName: "Bob",
      receiverColorId: "emerald",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cannot send messages while friendship is still pending
  await assertFails(
    aliceDb.collection("friendships").doc(fId).collection("messages").doc("msg_pending").set({
      memberUids: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      senderName: "Alice",
      text: "Salut!",
      kind: "text",
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Bob accepts friend request
  await assertSucceeds(
    bobDb.collection("friendships").doc(fId).update({
      status: "accepted",
      receiverName: "Bob",
      receiverColorId: "emerald",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Scoped list query succeeds for members, unfiltered fails
  await assertSucceeds(
    aliceDb.collection("friendships").where("memberUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("friendships").get());

  // Eve cannot read Alice & Bob's friendship
  await assertFails(eveDb.collection("friendships").doc(fId).get());

  // Alice sends a Bump (increments bumpCount from 0 -> 1)
  await assertSucceeds(
    aliceDb.collection("friendships").doc(fId).update({
      lastBumpBy: ALICE_UID,
      lastBumpAt: new Date(Date.now() - 300),
      bumpCount: 1,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Bob sends a real-time chat message
  await assertSucceeds(
    bobDb.collection("friendships").doc(fId).collection("messages").doc("msg_1").set({
      memberUids: [ALICE_UID, BOB_UID],
      senderId: BOB_UID,
      senderName: "Bob",
      text: "Salut Alice! Ne vedem la teme?",
      kind: "text",
      createdAt: new Date(Date.now() - 200),
    })
  );

  // Alice lists messages with matching memberUids filter
  await assertSucceeds(
    aliceDb
      .collection("friendships")
      .doc(fId)
      .collection("messages")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );

  // Eve cannot read Alice & Bob's messages directly, unfiltered, or by querying Alice's UID
  await assertFails(
    eveDb.collection("friendships").doc(fId).collection("messages").doc("msg_1").get()
  );
  await assertFails(
    eveDb.collection("friendships").doc(fId).collection("messages").get()
  );
  await assertFails(
    eveDb
      .collection("friendships")
      .doc(fId)
      .collection("messages")
      .where("memberUids", "array-contains", ALICE_UID)
      .get()
  );
  await assertFails(
    eveDb.collection("friendships").doc(fId).collection("messages").doc("msg_eve").set({
      memberUids: [ALICE_UID, BOB_UID],
      senderId: EVE_UID,
      senderName: "Eve",
      text: "Intruder!",
      kind: "text",
      createdAt: new Date(Date.now() - 100),
    })
  );

  // Messages are immutable (update/delete forbidden)
  await assertFails(
    bobDb.collection("friendships").doc(fId).collection("messages").doc("msg_1").update({
      text: "Edited",
    })
  );
  await assertFails(
    bobDb.collection("friendships").doc(fId).collection("messages").doc("msg_1").delete()
  );
});

test("Admin code double-hash claim, announcement, and privilege escalation prevention", async () => {
  const crypto = require("node:crypto");
  const OWNER_UID = "owner_victor";
  const ownerDb = testEnv
    .authenticatedContext(OWNER_UID, { email: "bvictorilie@gmail.com", email_verified: true })
    .firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  const sha256Hex = (str) => crypto.createHash("sha256").update(str, "utf8").digest("hex").toLowerCase();
  const secretCode = "HPT-DEMO-TEST-99";
  const salt = "0123456789abcdef0123456789abcdef";
  const validProof = sha256Hex(`helptiume-admin-v1:${secretCode.toLowerCase()}`);
  const wrongProof = sha256Hex("helptiume-admin-v1:wrong-code");
  const codeDoubleHash = sha256Hex(`${salt}:${validProof}`);

  // Non-owner cannot configure admin code or claim owner role
  await assertFails(
    aliceDb.collection("admin_config").doc("access").set({
      salt,
      codeDoubleHash,
      enabled: true,
      updatedBy: ALICE_UID,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      role: "owner",
      grantedAt: now,
    })
  );

  // Verified owner sets salted double-hash config
  await assertSucceeds(
    ownerDb.collection("admin_config").doc("access").set({
      salt,
      codeDoubleHash,
      enabled: true,
      updatedBy: OWNER_UID,
      updatedAt: now,
    })
  );

  // Regular user cannot read the secret hash config
  await assertFails(aliceDb.collection("admin_config").doc("access").get());

  // Regular user with wrong code proof is denied
  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      role: "admin",
      codeProof: wrongProof,
      grantedAt: now,
    })
  );

  // Regular user with valid code proof becomes admin
  await assertSucceeds(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      role: "admin",
      codeProof: validProof,
      grantedAt: now,
    })
  );

  // Granted admin can post global announcement; regular user cannot
  await assertFails(
    bobDb.collection("admin_config").doc("announcement").set({
      message: "Fake",
      active: true,
      updatedBy: BOB_UID,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("admin_config").doc("announcement").set({
      message: "Bine ați venit pe Helptiume 2.0!",
      active: true,
      updatedBy: ALICE_UID,
      updatedAt: now,
    })
  );

  // Any signed-in user can read the announcement
  await assertSucceeds(bobDb.collection("admin_config").doc("announcement").get());

  // Granted admin can list admins and delete abusive public_profile, but cannot revoke others
  await assertSucceeds(aliceDb.collection("admins").get());
  await assertSucceeds(
    bobDb.collection("public_profiles").doc(BOB_UID).set(makeProfile(BOB_UID, "bob_spam", "Bob"))
  );
  await assertSucceeds(aliceDb.collection("public_profiles").doc(BOB_UID).delete());
  await assertFails(aliceDb.collection("admins").doc(ALICE_UID).delete());

  // Owner can revoke delegated admin
  await assertSucceeds(ownerDb.collection("admins").doc(ALICE_UID).delete());
});
