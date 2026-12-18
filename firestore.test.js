const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DEV_UID = "dev_official_1";
const ALICE_UID = "alice_gamer_2";
const BOB_UID = "bob_gamer_3";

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

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("app_config").doc("developer").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("support_threads").get());
});

test("First signed-in user claims developer singleton; second user cannot overwrite or update it", async () => {
  const devDb = testEnv.authenticatedContext(DEV_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // First user claims developer config
  await assertSucceeds(
    devDb.collection("app_config").doc("developer").set({
      developerUid: DEV_UID,
      developerName: "Official Dev",
      storeTitle: "GamePulse Gear Store",
      storeSubtitle: "Pro accessories & gift cards",
      storeUrl: "https://example.com/store",
      whatsappNumber: "201063006506",
      facebookUrl: "https://www.facebook.com/share/p/1U38UkuyTM/",
      instagramUrl: "https://www.instagram.com/alord_store0?knvt=bnAzc2NyNXpleGN0",
      instapayUrl: "https://ipn.eg/S/abdullahmustafasaab/instapay/3rCqDi",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Second user can read config, but cannot hijack or update it
  await assertSucceeds(aliceDb.collection("app_config").doc("developer").get());
  await assertFails(
    aliceDb.collection("app_config").doc("developer").update({
      storeTitle: "Hijacked Store",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("app_config").doc("developer").set({
      developerUid: ALICE_UID,
      developerName: "Fake Dev",
      storeTitle: "Fake Store",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Official developer can update store settings while keeping developerUid and createdAt immutable
  await assertSucceeds(
    devDb.collection("app_config").doc("developer").update({
      storeTitle: "GamePulse Pro Store",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("User profiles and saved_games enforce strict owner isolation and validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      preferredLanguage: "ar",
      creatorRegion: "arab",
      favoritePlatforms: ["ANDROID", "PC"],
      favoriteGenres: ["Strategy", "RPG"],
      onboardingCompleted: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read or write Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Bob Hijack",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice creates a saved AI game dossier (no `id` key!)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_games").doc("clash_of_clans").set({
      userId: ALICE_UID,
      title: "Clash of Clans",
      subtitle: "Epic Village Strategy",
      developer: "Supercell",
      genre: "Strategy",
      platformsCsv: "Android, iOS",
      releaseYear: 2012,
      activePlayersText: "14.2M Monthly",
      revenueText: "$420M / Year",
      rating: 4.8,
      summary: "Build your village and battle in Clan Wars.",
      strategies: ["Queen Charge Lalo", "Root Rider Smash"],
      creatorsArab: ["AbuFelah", "BanderitaX"],
      creatorsGlobal: ["Judo Sloth", "Itzu"],
      journeyMilestones: ["2012: Launch", "2024: TH17 Era"],
      aiGenerated: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_games").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("saved_games").get()
  );
});

test("Support threads and messages route only between owner and official developer", async () => {
  const devDb = testEnv.authenticatedContext(DEV_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    devDb.collection("app_config").doc("developer").set({
      developerUid: DEV_UID,
      developerName: "Official Dev",
      storeTitle: "GamePulse Store",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice creates a bug report thread routed to DEV_UID
  await assertSucceeds(
    aliceDb.collection("support_threads").doc("thread_alice_1").set({
      userId: ALICE_UID,
      developerUid: DEV_UID,
      userName: "Alice",
      category: "BUG_REPORT",
      subject: "Crash on device check",
      gameTitle: "Genshin Impact",
      lastMessage: "Help please",
      status: "OPEN",
      unreadByDeveloper: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice queries her own threads; Developer queries inbox threads; unfiltered fails
  await assertSucceeds(
    aliceDb.collection("support_threads").where("userId", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    devDb.collection("support_threads").where("developerUid", "==", DEV_UID).get()
  );
  await assertFails(bobDb.collection("support_threads").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("support_threads").get());

  // Alice sends USER message; Dev replies with DEVELOPER message; Bob is blocked
  await assertSucceeds(
    aliceDb.collection("support_threads").doc("thread_alice_1").collection("messages").doc("msg_1").set({
      threadOwnerId: ALICE_UID,
      developerUid: DEV_UID,
      senderUid: ALICE_UID,
      senderName: "Alice",
      senderRole: "USER",
      body: "FPS drops on Pixel.",
      gameTitle: "Genshin Impact",
      createdAt: now,
    })
  );

  await assertSucceeds(
    devDb.collection("support_threads").doc("thread_alice_1").collection("messages").doc("msg_2").set({
      threadOwnerId: ALICE_UID,
      developerUid: DEV_UID,
      senderUid: DEV_UID,
      senderName: "Official Dev",
      senderRole: "DEVELOPER",
      body: "Thanks! Fixing this in next patch.",
      createdAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    bobDb.collection("support_threads").doc("thread_alice_1").collection("messages").doc("msg_3").set({
      threadOwnerId: ALICE_UID,
      developerUid: DEV_UID,
      senderUid: BOB_UID,
      senderName: "Bob",
      senderRole: "USER",
      body: "Spying",
      createdAt: now,
    })
  );

  // Developer can send encrypted ACCOUNT_VAULT and APP_SHARE messages
  await assertSucceeds(
    devDb.collection("support_threads").doc("thread_alice_1").collection("messages").doc("msg_vault").set({
      threadOwnerId: ALICE_UID,
      developerUid: DEV_UID,
      senderUid: DEV_UID,
      senderName: "Official Dev",
      senderRole: "DEVELOPER",
      body: "[Encrypted Account: Google]",
      messageType: "ACCOUNT_VAULT",
      vaultProvider: "Google",
      vaultCiphertext: "abc123cipher",
      vaultSalt: "salt123",
      vaultIv: "iv123",
      vaultHint: "ab***om",
      createdAt: new Date(Date.now() - 500),
    })
  );
});

test("Internal store_items allow signed-in reads and developer-only writes", async () => {
  const devDb = testEnv.authenticatedContext(DEV_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    devDb.collection("app_config").doc("developer").set({
      developerUid: DEV_UID,
      developerName: "Abdullah Mustafa",
      storeTitle: "Alord Store",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Developer creates a store item
  await assertSucceeds(
    devDb.collection("store_items").doc("pubg_1800uc").set({
      developerUid: DEV_UID,
      title: "1800 UC PUBG Mobile",
      gameTitle: "PUBG MOBILE",
      category: "TOP_UP",
      priceText: "450 EGP",
      description: "Instant ID top-up inside GamePulse",
      accountProvider: "",
      inStock: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Regular user can list/read store_items, but cannot create/modify/delete
  await assertSucceeds(aliceDb.collection("store_items").get());
  await assertFails(
    aliceDb.collection("store_items").doc("fake_offer").set({
      developerUid: ALICE_UID,
      title: "Fake Offer",
      gameTitle: "PUBG",
      category: "TOP_UP",
      priceText: "1 EGP",
      inStock: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(aliceDb.collection("store_items").doc("pubg_1800uc").delete());
});

test("Community posts, likes, and comments enforce ownership, role, and parent post existence", async () => {
  const devDb = testEnv.authenticatedContext(DEV_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    devDb.collection("app_config").doc("developer").set({
      developerUid: DEV_UID,
      developerName: "Abdullah Mustafa",
      storeTitle: "Alord Store",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice cannot impersonate DEVELOPER role
  await assertFails(
    aliceDb.collection("community_posts").doc("post_fake_dev").set({
      userId: ALICE_UID,
      authorName: "Alice",
      authorRole: "DEVELOPER",
      topic: "REVIEW",
      body: "Fake admin post",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice creates a valid USER post
  await assertSucceeds(
    aliceDb.collection("community_posts").doc("post_1").set({
      userId: ALICE_UID,
      authorName: "Alice",
      authorRole: "USER",
      gameId: "pubg_mobile",
      gameTitle: "PUBG MOBILE",
      topic: "TIPS",
      body: "Use 4-finger claw gyroscope for smooth sprays!",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can read posts, like using deterministic id, and comment
  await assertSucceeds(bobDb.collection("community_posts").get());
  await assertSucceeds(
    bobDb.collection("community_likes").doc(`post_1_${BOB_UID}`).set({
      postId: "post_1",
      userId: BOB_UID,
      createdAt: now,
    })
  );
  // Deterministic ID mismatch or fake post fails
  await assertFails(
    bobDb.collection("community_likes").doc("random_like_id").set({
      postId: "post_1",
      userId: BOB_UID,
      createdAt: now,
    })
  );
  await assertFails(
    bobDb.collection("community_likes").doc(`ghost_${BOB_UID}`).set({
      postId: "ghost",
      userId: BOB_UID,
      createdAt: now,
    })
  );

  // Bob comments on existing post
  await assertSucceeds(
    bobDb.collection("community_posts").doc("post_1").collection("comments").doc("c1").set({
      postId: "post_1",
      userId: BOB_UID,
      authorName: "Bob",
      authorRole: "USER",
      body: "Great advice!",
      createdAt: now,
    })
  );

  // Bob cannot delete Alice's post; Dev can moderate/delete
  await assertFails(bobDb.collection("community_posts").doc("post_1").delete());
  await assertSucceeds(devDb.collection("community_posts").doc("post_1").delete());
});


