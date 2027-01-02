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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("presence").where("onlineActive", "==", true).get());
  await assertFails(unauthDb.collection("chat_messages").where("channelId", "==", "moda_square").get());
  await assertFails(unauthDb.collection("showcase_books").where("listedActive", "==", true).get());
});

test("Private user profile and manuscripts enforce owner isolation and createdAt immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Elif Yılmaz",
      penName: "Elif",
      money: 2500,
      reputation: 15,
      readers: 10,
      background: "NOVELIST",
      spouseName: "",
      homeTier: 1,
      posX: 0,
      posZ: 5.5,
      facing: 0,
      platform: "ANDROID",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update allowed (createdAt unchanged)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      money: 3200,
      platform: "WEB",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read or modify Alice's private profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ money: 999999 }));

  // Tampering with createdAt or ghost field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Private manuscripts subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("manuscripts").doc("ms_1").set({
      userId: ALICE_UID,
      title: "Moda Günlükleri",
      authorName: "Elif",
      genre: "Roman",
      stage: "DRAFT",
      wordCount: 120,
      quality: 68,
      contractYears: 3,
      edition: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("manuscripts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("manuscripts").get());
});

test("Presence supports cross-platform ANDROID/WEB listing with strict owner writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("presence").doc(ALICE_UID).set({
      userId: ALICE_UID,
      penName: "Elif",
      onlineActive: true,
      posX: 1.5,
      posZ: 4.2,
      facing: 0.4,
      venueName: "Moda",
      seatedTyping: false,
      skinTone: "#E4B896",
      hairStyle: "WAVY",
      hairColor: "#2C1E1A",
      outfitStyle: "TRENCH",
      outfitColor: "#2F6E7E",
      glassesOn: false,
      spouseName: "",
      platform: "ANDROID",
      updatedAt: past,
    })
  );

  // Filtered query matches rule predicate
  await assertSucceeds(bobDb.collection("presence").where("onlineActive", "==", true).get());
  // Unfiltered list query denied
  await assertFails(bobDb.collection("presence").get());
  // Bob cannot hijack Alice's presence
  await assertFails(bobDb.collection("presence").doc(ALICE_UID).update({ posX: 10 }));
  // Invalid platform rejected
  await assertFails(aliceDb.collection("presence").doc(ALICE_UID).update({ platform: "UNKNOWN" }));
  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("presence").doc(ALICE_UID).update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Chat messages are immutable, channel-filtered, and sender-bound", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("chat_messages").doc("msg_1").set({
      channelId: "moda_square",
      senderId: ALICE_UID,
      senderName: "Elif",
      text: "Selam! iPhone'dan bağlanan var mı?",
      messageKind: "CHAT",
      senderPlatform: "ANDROID",
      createdAt: past,
    })
  );

  await assertSucceeds(
    bobDb.collection("chat_messages").where("channelId", "==", "moda_square").get()
  );
  await assertFails(bobDb.collection("chat_messages").get());
  await assertFails(aliceDb.collection("chat_messages").doc("msg_1").update({ text: "Edited" }));
  await assertFails(
    bobDb.collection("chat_messages").doc("msg_spoof").set({
      channelId: "moda_square",
      senderId: ALICE_UID,
      senderName: "Spoof",
      text: "Fake",
      messageKind: "CHAT",
      createdAt: past,
    })
  );
  await assertFails(bobDb.collection("chat_messages").doc("msg_1").delete());
  await assertSucceeds(aliceDb.collection("chat_messages").doc("msg_1").delete());
});

test("Showcase books allow filtered public reads and author-only writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("showcase_books").doc("bk_1").set({
      userId: ALICE_UID,
      title: "Boğazda Gece",
      authorName: "Elif",
      publisherName: "Moda Kitap",
      genre: "Roman",
      synopsis: "İstanbul'da geçen bir edebiyat romanı.",
      isbn: "978-625-000-001-1",
      quality: 84,
      unitPrice: 220,
      copiesSold: 310,
      listedActive: true,
      coverHex: "#A84A35",
      authorPlatform: "ANDROID",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    bobDb.collection("showcase_books").where("listedActive", "==", true).get()
  );
  await assertFails(bobDb.collection("showcase_books").get());
  await assertFails(bobDb.collection("showcase_books").doc("bk_1").update({ copiesSold: 1 }));
  await assertSucceeds(
    aliceDb.collection("showcase_books").doc("bk_1").update({
      copiesSold: 420,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Cannot include @DocumentId `id` key in written payload
  await assertFails(
    aliceDb.collection("showcase_books").doc("bk_2").set({
      id: "bk_2",
      userId: ALICE_UID,
      title: "Bad Doc",
      authorName: "Elif",
      listedActive: true,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Multiplayer social_events enforce participant scoping and recipient-only accept/decline", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext("charlie_789").firestore();
  const past = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("social_events").doc("ev_1").set({
      fromUid: ALICE_UID,
      fromName: "Elif",
      toUid: BOB_UID,
      toName: "Kerem",
      participantUids: [ALICE_UID, BOB_UID],
      eventType: "FRIEND_REQUEST",
      status: "PENDING",
      ringName: "",
      venueName: "",
      note: "Kalem arkadaşı olalım!",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Scoped array-contains query works for both participants
  await assertSucceeds(
    bobDb.collection("social_events").where("participantUids", "array-contains", BOB_UID).get()
  );
  // Outsider cannot read or list
  await assertFails(charlieDb.collection("social_events").doc("ev_1").get());
  await assertFails(charlieDb.collection("social_events").where("participantUids", "array-contains", BOB_UID).get());

  // Sender cannot self-accept their own request
  await assertFails(
    aliceDb.collection("social_events").doc("ev_1").update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Recipient can accept
  await assertSucceeds(
    bobDb.collection("social_events").doc("ev_1").update({
      status: "ACCEPTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Presence supports genderFrame & facialHair & appearanceJson
  await assertSucceeds(
    bobDb.collection("presence").doc(BOB_UID).set({
      userId: BOB_UID,
      penName: "Kerem",
      onlineActive: true,
      posX: 2.0,
      posZ: 3.0,
      facing: 0.0,
      venueName: "Moda",
      seatedTyping: false,
      skinTone: "#E4B896",
      hairStyle: "FADE",
      hairColor: "#2C1E1A",
      outfitStyle: "BLAZER",
      outfitColor: "#2F6E7E",
      glassesOn: false,
      spouseName: "",
      genderFrame: "MASCULINE",
      facialHair: "STUBBLE",
      appearanceJson: '{"topStyle":"BLAZER","bottomStyle":"WIDE_JEANS"}',
      platform: "ANDROID",
      updatedAt: past,
    })
  );
});

test("Multi-character subcollection enforces owner isolation, size caps, and updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("characters").doc("chr_1").set({
      userId: ALICE_UID,
      slotName: "Karakter 1",
      fullName: "Elif Yılmaz",
      penName: "Elif",
      gender: "WOMAN",
      bodyFrame: "FEMININE",
      clothingPreference: "EVERYTHING",
      background: "ROMANCI",
      aspiration: "BESTSELLER",
      careerId: "WRITER",
      personalityTraits: "CREATIVE,BOOKWORM",
      appearanceJson: '{"skinTone":"#F5E0CF","topStyle":"CARDIGAN_LAYER","bottomStyle":"WIDE_JEANS"}',
      isActive: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("characters").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("characters").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("characters").doc("chr_1").delete());

  // Oversized appearanceJson rejected (> 2500 chars)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("characters").doc("chr_1").update({
      appearanceJson: "x".repeat(2600),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid update and delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("characters").doc("chr_1").update({
      isActive: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("characters").doc("chr_1").delete());
});

test("Inventory, furniture, and walls subcollections enforce owner isolation, immutability, and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 3000);

  // Inventory CRUD & isolation
  const invRef = aliceDb.collection("users").doc(ALICE_UID).collection("inventory").doc("inv_1");
  await assertSucceeds(
    invRef.set({
      userId: ALICE_UID,
      category: "RING",
      refKey: "ring_diamond",
      title: "Pırlanta Yüzük",
      value: 15000,
      quantity: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("inventory").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("inventory").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("inventory").doc("inv_1").get());
  await assertSucceeds(invRef.update({ quantity: 2, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(invRef.update({ quantity: 0, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(invRef.update({ createdAt: new Date(Date.now() - 500), updatedAt: new Date(Date.now() - 500) }));
  await assertFails(invRef.update({ userId: BOB_UID, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("inventory").doc("inv_1").delete());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("inventory").doc("inv_bad").set({
      id: "inv_bad",
      userId: ALICE_UID,
      category: "RING",
      refKey: "x",
      title: "Bad",
      value: 100,
      quantity: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(invRef.delete());

  // Furniture CRUD & bounds
  const furnRef = aliceDb.collection("users").doc(ALICE_UID).collection("furniture").doc("furn_1");
  await assertSucceeds(
    furnRef.set({
      userId: ALICE_UID,
      kind: "DESK",
      gridX: 2,
      gridZ: -1,
      rotationQuarter: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("furniture").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("furniture").get());
  await assertSucceeds(furnRef.update({ gridX: 3, rotationQuarter: 2, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(furnRef.update({ rotationQuarter: 5, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(furnRef.update({ gridX: 99, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("furniture").doc("furn_1").update({ gridX: 0 }));
  await assertSucceeds(furnRef.delete());

  // Walls CRUD & bounds
  const wallRef = aliceDb.collection("users").doc(ALICE_UID).collection("walls").doc("wall_1");
  await assertSucceeds(
    wallRef.set({
      userId: ALICE_UID,
      gridX: 0,
      gridZ: 2,
      orientation: "NORTH",
      wallKind: "DOOR",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("walls").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("walls").get());
  await assertSucceeds(wallRef.update({ wallKind: "WINDOW", updatedAt: new Date(Date.now() - 500) }));
  await assertFails(wallRef.update({ gridZ: -50, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(wallRef.update({ extraField: true, updatedAt: new Date(Date.now() - 500) }));
  await assertSucceeds(wallRef.delete());
});
