const { initializeTestEnvironment, assertFails, assertSucceeds } = require('@firebase/rules-unit-testing');
const { readFileSync } = require('fs');
const { describe, it, before, after, beforeEach } = require('node:test');

const PROJECT_ID = 'demo-no-project';
const DB_ID = 'ai-studio-android-zavio-902c0f36-c63a-4da7-bdd8-e10a90c4c875';
const FIRST_DEV_UID = 'dev_first_primary_uid';
const SECOND_DEV_UID = 'dev_email_uid';
const DEV_EMAIL = '34353ygydk@gmail.com';
const ALICE_UID = 'alice_uid';
const BOB_UID = 'bob_uid';
const CHARLIE_UID = 'charlie_uid';

let testEnv;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: readFileSync('firestore.rules', 'utf8'),
      host: '127.0.0.1',
      port: 8085
    }
  });
});

after(async () => {
  await testEnv.cleanup();
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

function ctx(uid, email = null, emailVerified = false) {
  const token = email ? { email, email_verified: emailVerified } : {};
  return testEnv.authenticatedContext(uid, token);
}

function unauthCtx() {
  return testEnv.unauthenticatedContext();
}

function nowTs() {
  return new Date();
}

function devConfigPayload(uid, originalUid = uid, authorizedUids = [uid], claimEpoch = 6) {
  return {
    developerUid: uid,
    originalDeveloperUid: originalUid,
    authorizedUids,
    claimEpoch,
    developerEmail: DEV_EMAIL,
    developerName: 'Abdullah Mustafa',
    whatsappNumber: '201063006506',
    facebookUrl: 'https://www.facebook.com/share/p/1U38UkuyTM/',
    instagramUrl: 'https://www.instagram.com/alord_store0',
    tiktokUrl: 'https://www.tiktok.com/@zavio',
    twitterUrl: 'https://x.com/zavio',
    instapayUrl: 'https://ipn.eg/S/abdullahmustafasaab/instapay/3rCqDi',
    storeUrl: 'https://www.instagram.com/alord_store0',
    storeTitle: 'Alord Store',
    storeSubtitle: 'Top-ups & Escrow',
    createdAt: nowTs(),
    updatedAt: nowTs()
  };
}

function userProfilePayload(uid) {
  return {
    userId: uid,
    displayName: 'Player One',
    preferredLanguage: 'ar',
    creatorRegion: 'both',
    favoritePlatforms: ['ANDROID'],
    favoriteGenres: ['Shooter'],
    onboardingCompleted: true,
    createdAt: nowTs(),
    updatedAt: nowTs()
  };
}

describe('ZAVIO Zero-Trust Firestore Security Rules', () => {

  it('denies unauthenticated access to all protected documents', async () => {
    const db = unauthCtx().firestore(DB_ID);
    await assertFails(db.doc(`users/${ALICE_UID}`).get());
    await assertFails(db.doc('app_config/developer').get());
    await assertFails(db.collection('community_posts').get());
    await assertFails(db.collection('trade_chats').get());
  });

  it('first claimant sets originalDeveloperUid and verified email keeps BOTH accounts as developers without lockout', async () => {
    const firstDevDb = ctx(FIRST_DEV_UID, 'primary@example.com', true).firestore(DB_ID);
    const secondDevDb = ctx(SECOND_DEV_UID, DEV_EMAIL, true).firestore(DB_ID);
    const aliceDb = ctx(ALICE_UID, 'alice@example.com', true).firestore(DB_ID);

    // 1. First account claims app_config/developer
    await assertSucceeds(firstDevDb.doc('app_config/developer').set(devConfigPayload(FIRST_DEV_UID)));

    // 2. Verified dev email adds itself to authorizedUids while preserving originalDeveloperUid
    await assertSucceeds(
      secondDevDb.doc('app_config/developer').set(
        devConfigPayload(SECOND_DEV_UID, FIRST_DEV_UID, [FIRST_DEV_UID, SECOND_DEV_UID])
      )
    );

    // 3. Original first developer MUST STILL be recognized and allowed to update config
    await assertSucceeds(
      firstDevDb.doc('app_config/developer').set(
        devConfigPayload(FIRST_DEV_UID, FIRST_DEV_UID, [FIRST_DEV_UID, SECOND_DEV_UID])
      )
    );

    // 4. Cannot erase originalDeveloperUid
    await assertFails(
      secondDevDb.doc('app_config/developer').set(
        devConfigPayload(SECOND_DEV_UID, SECOND_DEV_UID, [SECOND_DEV_UID])
      )
    );

    // 5. Alice cannot spoof developer config update once claimEpoch == 2
    await assertFails(
      aliceDb.doc('app_config/developer').set(devConfigPayload(ALICE_UID, FIRST_DEV_UID, [FIRST_DEV_UID, ALICE_UID]))
    );
  });

  it('keeps primary developer permanently locked across updates and supports delegated authorizedEmails only when primary adds them', async () => {
    const primaryDevDb = ctx(FIRST_DEV_UID, DEV_EMAIL, true).firestore(DB_ID);
    const aliceDb = ctx(ALICE_UID, 'alice@example.com', true).firestore(DB_ID);
    const bobDb = ctx(BOB_UID, 'bob@example.com', true).firestore(DB_ID);

    // 1. Primary account (Abdullah Mustafa) holds originalDeveloperUid
    await assertSucceeds(primaryDevDb.doc('app_config/developer').set(devConfigPayload(FIRST_DEV_UID, FIRST_DEV_UID, [FIRST_DEV_UID], 5)));

    // 2. Random user Alice CANNOT take over developer ownership on any update
    await assertFails(aliceDb.doc('app_config/developer').set(devConfigPayload(ALICE_UID, ALICE_UID, [ALICE_UID], 6)));

    // 3. Primary developer explicitly delegates developer access to Alice via authorizedEmails
    await assertSucceeds(
      primaryDevDb.doc('app_config/developer').set(
        {
          ...devConfigPayload(FIRST_DEV_UID, FIRST_DEV_UID, [FIRST_DEV_UID], 6),
          authorizedEmails: ['alice@example.com']
        },
        { merge: true }
      )
    );

    // 4. Delegated co-developer Alice CAN manage store items and co-register UID while preserving originalDeveloperUid
    await assertSucceeds(
      aliceDb.doc('store_items/co_dev_item').set({
        developerUid: ALICE_UID,
        title: '120 UC',
        gameTitle: 'PUBG Mobile',
        category: 'TOP_UP',
        priceText: '100 EGP',
        inStock: true,
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );
    await assertSucceeds(
      aliceDb.doc('app_config/developer').set(
        {
          ...devConfigPayload(FIRST_DEV_UID, FIRST_DEV_UID, [FIRST_DEV_UID, ALICE_UID], 6),
          authorizedEmails: ['alice@example.com']
        },
        { merge: true }
      )
    );

    // 5. Co-developer Alice CANNOT tamper with authorizedEmails or strip primary developer
    await assertFails(
      aliceDb.doc('app_config/developer').set(
        {
          ...devConfigPayload(ALICE_UID, ALICE_UID, [ALICE_UID], 6),
          authorizedEmails: ['alice@example.com', 'bob@example.com']
        },
        { merge: true }
      )
    );

    // 6. Uninvited Bob still has zero developer access
    await assertFails(bobDb.doc('app_config/developer').set(devConfigPayload(BOB_UID, BOB_UID, [BOB_UID], 6)));
  });

  it('allows all app startup list queries for both developer and standard users', async () => {
    const devDb = ctx(FIRST_DEV_UID, 'primary@example.com', true).firestore(DB_ID);
    const aliceDb = ctx(ALICE_UID, 'alice@example.com', true).firestore(DB_ID);

    await assertSucceeds(devDb.doc('app_config/developer').set(devConfigPayload(FIRST_DEV_UID)));

    // Startup observers for developer
    await assertSucceeds(devDb.doc('app_config/developer').get());
    await assertSucceeds(devDb.doc(`users/${FIRST_DEV_UID}`).get());
    await assertSucceeds(devDb.collection(`users/${FIRST_DEV_UID}/saved_games`).get());
    await assertSucceeds(devDb.collection('store_items').get());
    await assertSucceeds(devDb.collection('catalog_games').get());
    await assertSucceeds(devDb.collection('community_posts').get());
    await assertSucceeds(devDb.collection('community_likes').get());
    await assertSucceeds(devDb.collection('support_threads').where('userId', '==', FIRST_DEV_UID).get());
    await assertSucceeds(devDb.collection('support_threads').get());
    await assertSucceeds(devDb.collection('trade_chats').get());

    // Startup observers for regular signed-in user
    await assertSucceeds(aliceDb.doc('app_config/developer').get());
    await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}`).get());
    await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/saved_games`).get());
    await assertSucceeds(aliceDb.collection('store_items').get());
    await assertSucceeds(aliceDb.collection('catalog_games').get());
    await assertSucceeds(aliceDb.collection('community_posts').get());
    await assertSucceeds(aliceDb.collection('community_likes').get());
    await assertSucceeds(aliceDb.collection('support_threads').where('userId', '==', ALICE_UID).get());
    await assertSucceeds(aliceDb.collection('trade_chats').where('buyerUid', '==', ALICE_UID).get());
    await assertSucceeds(aliceDb.collection('trade_chats').where('sellerUid', '==', ALICE_UID).get());
    // Unfiltered list on trade_chats / support_threads MUST still be denied for regular users
    await assertFails(aliceDb.collection('trade_chats').get());
    await assertFails(aliceDb.collection('support_threads').get());
  });

  it('isolates users/{uid} and allows saving full GameDossier to saved_games with Firestore Timestamps', async () => {
    const aliceDb = ctx(ALICE_UID).firestore(DB_ID);
    const bobDb = ctx(BOB_UID).firestore(DB_ID);

    await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}`).set(userProfilePayload(ALICE_UID)));
    await assertFails(aliceDb.doc(`users/${BOB_UID}`).set(userProfilePayload(BOB_UID)));
    // Signed-in players can view another player's public gaming profile showcase by UID,
    // but cannot list all users or edit someone else's profile or inspect their private saved_games.
    await assertSucceeds(bobDb.doc(`users/${ALICE_UID}`).get());
    await assertFails(bobDb.doc(`users/${ALICE_UID}`).update({ displayName: 'Hijacked', updatedAt: nowTs() }));
    await assertFails(aliceDb.collection('users').get());

    const gamePayload = {
      userId: ALICE_UID,
      title: 'PUBG Mobile',
      subtitle: 'Battle Royale',
      developer: 'Krafton',
      genre: 'Shooter',
      platformsCsv: 'ANDROID,IOS',
      releaseYear: 2018,
      rating: 4.5,
      summary: 'A 100-player tactical battle royale.',
      strategies: ['Drop safe'],
      creatorsArab: ['Ibn Syria'],
      creatorsGlobal: ['Levinho'],
      journeyMilestones: ['2018 Launch'],
      aiGenerated: false,
      createdAt: nowTs(),
      updatedAt: nowTs()
    };
    await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/saved_games/pubg_mobile`).set(gamePayload));
    await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/saved_games`).get());
    await assertFails(bobDb.doc(`users/${ALICE_UID}/saved_games/pubg_mobile`).get());
  });

  it('enforces 2-section community hub rules and isolates seller personal contact info', async () => {
    const devDb = ctx(FIRST_DEV_UID, 'primary@example.com', true).firestore(DB_ID);
    const aliceDb = ctx(ALICE_UID).firestore(DB_ID);
    const bobDb = ctx(BOB_UID).firestore(DB_ID);

    await assertSucceeds(devDb.doc('app_config/developer').set(devConfigPayload(FIRST_DEV_UID)));

    // 1. Only Developer can create ADMIN_POST
    await assertFails(
      aliceDb.doc('community_posts/admin1').set({
        userId: ALICE_UID,
        postSection: 'ADMIN_POST',
        authorName: 'Alice',
        authorRole: 'USER',
        topic: 'ANNOUNCEMENT',
        gameTitle: 'ZAVIO',
        title: 'Fake Admin Post',
        body: 'Should fail',
        listingStatus: 'AVAILABLE',
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );

    await assertSucceeds(
      devDb.doc('community_posts/admin1').set({
        userId: FIRST_DEV_UID,
        postSection: 'ADMIN_POST',
        authorName: 'Abdullah Mustafa',
        authorRole: 'DEVELOPER',
        topic: 'ANNOUNCEMENT',
        gameTitle: 'ZAVIO',
        title: 'Official Update',
        body: 'Welcome to ZAVIO Escrow Community!',
        listingStatus: 'AVAILABLE',
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );

    // 2. Player Alice creates ACCOUNT_LISTING + private seller_contact
    await assertSucceeds(
      aliceDb.doc('community_posts/acc1').set({
        userId: ALICE_UID,
        postSection: 'ACCOUNT_LISTING',
        authorName: 'Alice',
        authorRole: 'USER',
        topic: 'ACCOUNT_SALE',
        gameTitle: 'PUBG Mobile',
        gameIconUrl: 'https://example.com/icon.png',
        title: 'Conqueror Account',
        body: 'Level 78 glacier M4 maxed',
        priceText: '2500 EGP',
        listingStatus: 'AVAILABLE',
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );

    await assertSucceeds(
      aliceDb.doc('community_posts/acc1/seller_contact/private').set({
        sellerUid: ALICE_UID,
        whatsappNumber: '+201099998888',
        facebookUrl: 'https://fb.com/alice',
        otherContact: 'Discord alice#123',
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );

    // 3. Regular buyer Bob CANNOT read Alice's private seller contact!
    await assertFails(bobDb.doc('community_posts/acc1/seller_contact/private').get());
    await assertFails(bobDb.collection('community_posts/acc1/seller_contact').get());

    // 4. Seller Alice AND Official Developer CAN read Alice's private seller contact!
    await assertSucceeds(aliceDb.doc('community_posts/acc1/seller_contact/private').get());
    await assertSucceeds(devDb.doc('community_posts/acc1/seller_contact/private').get());

    // 5. Regular player Alice CAN publish PLAYER_POST with DISCUSSION/HIGHLIGHT topic
    await assertSucceeds(
      aliceDb.doc('community_posts/player1').set({
        userId: ALICE_UID,
        postSection: 'PLAYER_POST',
        authorName: 'Alice',
        authorRole: 'USER',
        topic: 'DISCUSSION',
        gameTitle: 'PUBG Mobile',
        title: 'Best drop spot this season?',
        body: 'Loving Pochinki lately with the new loot table.',
        listingStatus: 'AVAILABLE',
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );

    // 6. Another regular player Bob CANNOT delete Alice's player post or account listing
    await assertFails(bobDb.doc('community_posts/player1').delete());
    await assertFails(bobDb.doc('community_posts/acc1').delete());

    // 7. Official Developer CAN delete ANY post (player post or account listing) for moderation
    await assertSucceeds(devDb.doc('community_posts/player1').delete());
    await assertSucceeds(devDb.doc('community_posts/acc1').delete());
  });

  it('enforces Trade Chat membership, Mediator Escrow permissions, and Held PII isolation', async () => {
    const devDb = ctx(FIRST_DEV_UID, 'primary@example.com', true).firestore(DB_ID);
    const aliceDb = ctx(ALICE_UID).firestore(DB_ID); // Seller
    const bobDb = ctx(BOB_UID).firestore(DB_ID);     // Buyer
    const charlieDb = ctx(CHARLIE_UID).firestore(DB_ID); // Outsider

    await assertSucceeds(devDb.doc('app_config/developer').set(devConfigPayload(FIRST_DEV_UID)));

    // 1. Bob starts a trade chat with Seller Alice
    await assertSucceeds(
      bobDb.doc('trade_chats/chat1').set({
        listingPostId: 'acc1',
        gameTitle: 'PUBG Mobile',
        priceText: '2500 EGP',
        sellerUid: ALICE_UID,
        sellerName: 'Alice',
        buyerUid: BOB_UID,
        buyerName: 'Bob',
        mediatorUid: '',
        mediatorStatus: 'NONE',
        lastMessage: 'Is this still available?',
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );

    // 2. Outsider Charlie cannot read chat1
    await assertFails(charlieDb.doc('trade_chats/chat1').get());

    // 3. Buyer Bob cannot spoof mediatorStatus = JOINED directly!
    await assertFails(
      bobDb.doc('trade_chats/chat1').update({
        mediatorStatus: 'JOINED',
        updatedAt: nowTs()
      })
    );

    // 4. Buyer Bob CAN request Developer Mediator (NONE -> REQUESTED)
    await assertSucceeds(
      bobDb.doc('trade_chats/chat1').update({
        mediatorStatus: 'REQUESTED',
        updatedAt: nowTs()
      })
    );

    // 5. Non-developer cannot self-approve PII
    await assertFails(
      bobDb.doc('trade_chats/chat1/messages/m1').set({
        chatId: 'chat1',
        buyerUid: BOB_UID,
        sellerUid: ALICE_UID,
        senderUid: BOB_UID,
        senderRole: 'BUYER',
        body: 'Attempted bypass',
        messageType: 'TEXT',
        containsSensitiveInfo: true,
        piiStatus: 'APPROVED_BY_MEDIATOR',
        approvedText: '01012345678',
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );

    await assertSucceeds(
      bobDb.doc('trade_chats/chat1/messages/m1').set({
        chatId: 'chat1',
        buyerUid: BOB_UID,
        sellerUid: ALICE_UID,
        senderUid: BOB_UID,
        senderName: 'Bob',
        senderRole: 'BUYER',
        body: '[تم حجب بيانات تواصل لحين موافقة الوسيط]',
        messageType: 'TEXT',
        containsSensitiveInfo: true,
        piiStatus: 'HELD_FOR_MEDIATOR',
        approvedText: '',
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );

    await assertSucceeds(
      bobDb.doc('trade_chats/chat1/held_pii/m1').set({
        messageId: 'm1',
        chatId: 'chat1',
        senderUid: BOB_UID,
        buyerUid: BOB_UID,
        sellerUid: ALICE_UID,
        rawText: 'My number is 01012345678',
        detectedReason: 'PHONE_NUMBER',
        createdAt: nowTs()
      })
    );

    // 6. Seller Alice CANNOT read held_pii/m1 directly! Only sender (Bob) and Developer can!
    await assertFails(aliceDb.doc('trade_chats/chat1/held_pii/m1').get());
    await assertSucceeds(devDb.doc('trade_chats/chat1/held_pii/m1').get());

    // 7. Official Developer accepts mediation and approves m1
    await assertSucceeds(
      devDb.doc('trade_chats/chat1').update({
        mediatorUid: FIRST_DEV_UID,
        mediatorStatus: 'JOINED',
        updatedAt: nowTs()
      })
    );
    await assertSucceeds(
      devDb.doc('trade_chats/chat1/messages/m1').update({
        piiStatus: 'APPROVED_BY_MEDIATOR',
        approvedText: 'My number is 01012345678',
        updatedAt: nowTs()
      })
    );

    // 8. Seller Alice can read trade_chats/chat1 and message m1 after mediator approval
    await assertSucceeds(aliceDb.doc('trade_chats/chat1').get());
    await assertSucceeds(aliceDb.doc('trade_chats/chat1/messages/m1').get());
  });

  it('supports CLUB store items, up to 3 listing images (rejects 4), and case-insensitive Google dev email', async () => {
    const devTokenCtx = testEnv.authenticatedContext('dev_google_uid', {
      email: 'AbdullahMustafaSaab@gmail.com',
      email_verified: false,
      firebase: { sign_in_provider: 'google.com' }
    });
    const devDb = devTokenCtx.firestore(DB_ID);
    const aliceDb = ctx(ALICE_UID).firestore(DB_ID);

    // 1. Mixed-case verified google.com dev account can claim & upsert CLUB store item
    await assertSucceeds(devDb.doc('app_config/developer').set(devConfigPayload('dev_google_uid')));
    await assertSucceeds(
      devDb.doc('store_items/club_pass_1').set({
        developerUid: 'dev_google_uid',
        title: 'Fortnite Crew Monthly Club',
        gameTitle: 'Fortnite',
        category: 'CLUB',
        priceText: '420 EGP',
        description: 'Monthly club subscription',
        accountProvider: 'Epic Games',
        inStock: true,
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );
    await assertFails(
      aliceDb.doc('store_items/club_pass_2').set({
        developerUid: ALICE_UID,
        title: 'Unauthorized Club',
        gameTitle: 'Fortnite',
        category: 'CLUB',
        priceText: '100 EGP',
        description: 'Should fail',
        accountProvider: '',
        inStock: true,
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );

    // 2. Player account listing allows up to 3 images in imagesBase64, rejects 4
    await assertSucceeds(
      aliceDb.doc('community_posts/acc_3imgs').set({
        userId: ALICE_UID,
        postSection: 'ACCOUNT_LISTING',
        authorName: 'Alice',
        authorRole: 'USER',
        topic: 'ACCOUNT_SALE',
        gameTitle: 'Valorant',
        gameIconUrl: 'https://example.com/val.png',
        title: 'Valorant Radiant',
        body: '3 screenshots attached',
        priceText: '1500 EGP',
        imageBase64: 'img1',
        imagesBase64: ['img1', 'img2', 'img3'],
        listingStatus: 'AVAILABLE',
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );

    await assertFails(
      aliceDb.doc('community_posts/acc_4imgs').set({
        userId: ALICE_UID,
        postSection: 'ACCOUNT_LISTING',
        authorName: 'Alice',
        authorRole: 'USER',
        topic: 'ACCOUNT_SALE',
        gameTitle: 'Valorant',
        gameIconUrl: 'https://example.com/val.png',
        title: 'Valorant 4imgs',
        body: '4 screenshots should fail',
        priceText: '1500 EGP',
        imageBase64: 'img1',
        imagesBase64: ['img1', 'img2', 'img3', 'img4'],
        listingStatus: 'AVAILABLE',
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );
  });

  it('allows developer to publish /catalog_games with AI artwork data URI while players have read-only access', async () => {
    const devDb = ctx(FIRST_DEV_UID, DEV_EMAIL, true).firestore(DB_ID);
    const aliceDb = ctx(ALICE_UID).firestore(DB_ID);

    await assertSucceeds(devDb.doc('app_config/developer').set(devConfigPayload(FIRST_DEV_UID)));

    const payload = {
      userId: FIRST_DEV_UID,
      title: 'ZAVIO Odyssey',
      subtitle: 'Action RPG',
      developer: 'ZAVIO Studio',
      genre: 'RPG',
      iconUrl: 'data:image/jpeg;base64,/9j/4AAQSkZJRg==',
      bannerUrl: 'data:image/jpeg;base64,/9j/4AAQSkZJRg==',
      releaseYear: 2026,
      rating: 4.8,
      summary: 'Generated catalog game.',
      aiGenerated: true,
      createdAt: nowTs(),
      updatedAt: nowTs()
    };

    await assertSucceeds(devDb.doc('catalog_games/zavio_odyssey').set(payload));
    await assertSucceeds(aliceDb.collection('catalog_games').get());
    await assertFails(aliceDb.doc('catalog_games/alice_fake').set({ ...payload, userId: ALICE_UID }));
  });

  it('validates UserProfile showcase fields, developer-only post pinning, and atomic commentsCount increments', async () => {
    const devDb = ctx(FIRST_DEV_UID, DEV_EMAIL, true).firestore(DB_ID);
    const aliceDb = ctx(ALICE_UID).firestore(DB_ID);
    const bobDb = ctx(BOB_UID).firestore(DB_ID);

    await assertSucceeds(devDb.doc('app_config/developer').set(devConfigPayload(FIRST_DEV_UID)));

    // 1. UserProfile accepts bio, photoBase64, and currentlyPlayingGameIds
    await assertSucceeds(
      aliceDb.doc(`users/${ALICE_UID}`).set({
        ...userProfilePayload(ALICE_UID),
        bio: 'Competitive PUBG & Valorant player',
        photoBase64: '/9j/4AAQSkZJRg==',
        currentlyPlayingGameIds: ['pubg_mobile', 'valorant']
      })
    );

    // Oversized bio (> 240 chars) is rejected
    await assertFails(
      aliceDb.doc(`users/${ALICE_UID}`).set({
        ...userProfilePayload(ALICE_UID),
        bio: 'a'.repeat(245)
      })
    );

    // 2. Regular player cannot create a pre-pinned post
    await assertFails(
      aliceDb.doc('community_posts/fake_pin').set({
        userId: ALICE_UID,
        postSection: 'PLAYER_POST',
        authorName: 'Alice',
        authorRole: 'USER',
        topic: 'DISCUSSION',
        gameTitle: 'PUBG Mobile',
        title: 'Self pinned',
        body: 'Trying to pin myself',
        pinned: true,
        commentsCount: 0,
        likesCount: 0,
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );

    // Regular player creates unpinned post
    await assertSucceeds(
      aliceDb.doc('community_posts/p_rank').set({
        userId: ALICE_UID,
        postSection: 'PLAYER_POST',
        authorName: 'Alice',
        authorRole: 'USER',
        topic: 'DISCUSSION',
        gameTitle: 'PUBG Mobile',
        title: 'Best loadout',
        body: 'M416 + Mini14',
        pinned: false,
        commentsCount: 0,
        likesCount: 0,
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );

    // Owner Alice cannot pin her own post
    await assertFails(
      aliceDb.doc('community_posts/p_rank').update({
        pinned: true,
        updatedAt: nowTs()
      })
    );

    // Official Developer CAN pin and unpin any post
    await assertSucceeds(
      devDb.doc('community_posts/p_rank').update({
        pinned: true,
        updatedAt: nowTs()
      })
    );
    await assertSucceeds(
      devDb.doc('community_posts/p_rank').update({
        pinned: false,
        updatedAt: nowTs()
      })
    );

    // 3. Another signed-in user (Bob) CAN increment commentsCount by +1
    await assertSucceeds(
      bobDb.doc('community_posts/p_rank').update({
        commentsCount: 1,
        updatedAt: nowTs()
      })
    );

    // Bob CANNOT tamper with body or pinned alongside commentsCount
    await assertFails(
      bobDb.doc('community_posts/p_rank').update({
        commentsCount: 2,
        body: 'Tampered body',
        updatedAt: nowTs()
      })
    );
    await assertFails(
      bobDb.doc('community_posts/p_rank').update({
        commentsCount: 2,
        pinned: true,
        updatedAt: nowTs()
      })
    );

    // 4. Post author CAN attach authorPhotoBase64 and quick-edit their own post, while Bob cannot
    await assertSucceeds(
      aliceDb.doc('community_posts/p_rank').update({
        title: 'Best loadout (Updated)',
        body: 'M416 + Kar98k after patch',
        authorPhotoBase64: '/9j/4AAQSkZJRg==',
        updatedAt: nowTs()
      })
    );
    await assertFails(
      bobDb.doc('community_posts/p_rank').update({
        body: 'Unauthorized edit by Bob',
        updatedAt: nowTs()
      })
    );
  });

  it('allows only developer to update store banner, layout, and store games settings with strict validation', async () => {
    const devDb = ctx(FIRST_DEV_UID, 'primary@example.com', true).firestore(DB_ID);
    const aliceDb = ctx(ALICE_UID, 'alice@example.com', true).firestore(DB_ID);

    // Seed developer config
    await assertSucceeds(devDb.doc('app_config/developer').set(devConfigPayload(FIRST_DEV_UID)));

    // 1. Developer CAN save custom store banner, layout, and games visibility/featured/custom list
    await assertSucceeds(
      devDb.doc('app_config/developer').set(
        {
          ...devConfigPayload(FIRST_DEV_UID),
          storeBannerBase64: '/9j/4AAQSkZJRgABAQAAAQABAAD/',
          storeBannerVisible: true,
          storeBannerScaleMode: 'FIT',
          storeGridColumns: 2,
          storeShowPackageBadges: false,
          storeHiddenGames: ['roblox'],
          storeFeaturedGames: ['pubg mobile', 'free fire'],
          storeCustomGames: [{ title: 'Brawl Stars', iconUrl: 'https://example.com/bs.png' }],
          updatedAt: nowTs()
        },
        { merge: true }
      )
    );

    // 2. Non-developer CANNOT modify store banner or games
    await assertFails(
      aliceDb.doc('app_config/developer').set(
        {
          ...devConfigPayload(FIRST_DEV_UID),
          storeBannerVisible: false,
          updatedAt: nowTs()
        },
        { merge: true }
      )
    );

    // 3. Invalid grid columns or invalid scale mode are rejected even for developer
    await assertFails(
      devDb.doc('app_config/developer').set(
        {
          ...devConfigPayload(FIRST_DEV_UID),
          storeGridColumns: 9,
          updatedAt: nowTs()
        },
        { merge: true }
      )
    );
    await assertFails(
      devDb.doc('app_config/developer').set(
        {
          ...devConfigPayload(FIRST_DEV_UID),
          storeBannerScaleMode: 'STRETCH',
          updatedAt: nowTs()
        },
        { merge: true }
      )
    );
  });

  it('validates package-level discountPercent (0..95) and game-wide storeGameDiscounts', async () => {
    const devDb = ctx(FIRST_DEV_UID, 'primary@example.com', true).firestore(DB_ID);
    const aliceDb = ctx(ALICE_UID, 'alice@example.com', true).firestore(DB_ID);

    await assertSucceeds(devDb.doc('app_config/developer').set(devConfigPayload(FIRST_DEV_UID)));

    // Game-wide discounts saved on developer config
    await assertSucceeds(
      devDb.doc('app_config/developer').set(
        {
          ...devConfigPayload(FIRST_DEV_UID),
          storeGameDiscounts: [{ gameTitle: 'PUBG Mobile', discountPercent: 15 }],
          updatedAt: nowTs()
        },
        { merge: true }
      )
    );

    // Non-developer cannot change game-wide discounts
    await assertFails(
      aliceDb.doc('app_config/developer').set(
        {
          ...devConfigPayload(FIRST_DEV_UID),
          storeGameDiscounts: [{ gameTitle: 'PUBG Mobile', discountPercent: 50 }],
          updatedAt: nowTs()
        },
        { merge: true }
      )
    );

    // Package discount 0..95 succeeds; >95 fails
    await assertSucceeds(
      devDb.doc('store_items/discounted_uc').set({
        developerUid: FIRST_DEV_UID,
        title: '60 UC',
        gameTitle: 'PUBG Mobile',
        category: 'TOP_UP',
        priceText: '50 EGP',
        discountPercent: 10,
        inStock: true,
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );

    await assertFails(
      devDb.doc('store_items/invalid_discount_uc').set({
        developerUid: FIRST_DEV_UID,
        title: '60 UC',
        gameTitle: 'PUBG Mobile',
        category: 'TOP_UP',
        priceText: '50 EGP',
        discountPercent: 99,
        inStock: true,
        createdAt: nowTs(),
        updatedAt: nowTs()
      })
    );
  });
});
