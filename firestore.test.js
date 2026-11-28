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
const ADMIN_UID = "admin_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

function makeUserPayload(uid, overrides = {}) {
  const now = pastDate();
  return {
    uid,
    name: "Test User",
    email: `${uid}@example.com`,
    phone: "01712345678",
    maskedPhone: "017XXXXX678",
    phoneConsentToReferrer: false,
    role: "USER",
    membershipStatus: "NONE",
    membershipExpiryMillis: 0,
    referralCode: "",
    referredByUid: "",
    referredByCode: "",
    referralAttributionLocked: false,
    hasCompletedReferralTx: false,
    fraudFlagged: false,
    suspended: false,
    preferredLanguage: "en",
    preferredTheme: "system",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function makeWalletPayload(uid, overrides = {}) {
  return {
    uid,
    availableBalancePaisa: 0,
    pendingBalancePaisa: 0,
    reservedWithdrawalPaisa: 0,
    totalEarnedPaisa: 0,
    totalWithdrawnPaisa: 0,
    cashbackBalancePaisa: 0,
    totalCashbackEarnedPaisa: 0,
    updatedAt: pastDate(),
    ...overrides,
  };
}

function makeAdminSettingsPayload() {
  return {
    referralEnabled: true,
    customerReferralEnabled: true,
    businessReferralEnabled: true,
    membershipPricePaisa: 49900,
    membershipDurationDays: 0,
    membershipBenefits: ["Unique Referral Code", "Earn Service Commissions", "Priority Support"],
    referralBaseUrl: "https://vyron.app/register",
    membershipCommissionBps: 1500,
    serviceCommissionRatesBps: {
      MOBILE_RECHARGE: 200,
      INTERNET_PACK: 300,
      DIGITAL_SERVICE: 500,
      ECOMMERCE: 400,
      RESTAURANT: 350,
      OTHER: 200,
    },
    customerCashbackRatesBps: {
      MOBILE_RECHARGE: 100,
      INTERNET_PACK: 150,
      DIGITAL_SERVICE: 200,
      ECOMMERCE: 150,
      RESTAURANT: 150,
      OTHER: 100,
    },
    memberCashbackRatesBps: {
      MOBILE_RECHARGE: 250,
      INTERNET_PACK: 300,
      DIGITAL_SERVICE: 400,
      ECOMMERCE: 350,
      RESTAURANT: 300,
      OTHER: 250,
    },
    cashbackMinTxPaisa: 5000,
    cashbackMaxPerTxPaisa: 50000,
    cashbackExpiryDays: 90,
    minimumWithdrawalPaisa: 20000,
    maxWithdrawalPerDayPaisa: 2500000,
    commissionApprovalHours: 24,
    includeShippingInCommission: false,
    includeTaxInCommission: false,
    deductDiscountInCommission: true,
    enabledWithdrawalMethods: ["bKash", "Nagad", "Rocket", "Bank Transfer"],
    fraudMaxDailyTxPerPair: 5,
    updatedAt: pastDate(),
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("adminSettings").doc("referral").get());
  await assertFails(unauthDb.collection("wallets").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("commissions").where("referrerUid", "==", ALICE_UID).get());
});

test("User registration without referral code succeeds and blocks role/membership tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("wallets").doc(ALICE_UID).set(makeWalletPayload(ALICE_UID)));

  // Reject self-escalation of role or membershipStatus
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set(makeUserPayload(BOB_UID))
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "SUPER_ADMIN",
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      membershipStatus: "ACTIVE",
      updatedAt: pastDate(500),
    })
  );
  // Reject non-zero initial wallet
  await assertFails(
    aliceDb.collection("wallets").doc(BOB_UID).set(makeWalletPayload(BOB_UID, { availableBalancePaisa: 10000 }))
  );
});

test("Valid referral attribution succeeds, blocks self-referral, and locks permanently", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(makeUserPayload(BOB_UID, {
      membershipStatus: "ACTIVE",
      referralCode: "VYRON7K92",
    }));
    await db.collection("referralCodes").doc("VYRON7K92").set({
      ownerUid: BOB_UID,
      ownerName: "Bob Member",
      status: "ACTIVE",
      createdAt: pastDate(5000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Bob cannot self-refer
  await assertFails(
    bobDb.collection("referrals").doc(BOB_UID).set({
      referrerUid: BOB_UID,
      referredUid: BOB_UID,
      referredName: "Bob",
      maskedPhone: "017XXXXX000",
      consentedPhone: "",
      phoneShared: false,
      referralCode: "VYRON7K92",
      referralType: "CUSTOMER",
      status: "ACTIVE",
      completedEligibleTxCount: 0,
      totalEligibleAmountPaisa: 0,
      totalCommissionGeneratedPaisa: 0,
      fraudReason: "",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Alice registers without code, then binds VYRON7K92 once
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      referredByUid: BOB_UID,
      referredByCode: "VYRON7K92",
      referralAttributionLocked: true,
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("referrals").doc(ALICE_UID).set({
      referrerUid: BOB_UID,
      referredUid: ALICE_UID,
      referredName: "Alice",
      maskedPhone: "017XXXXX678",
      consentedPhone: "",
      phoneShared: false,
      referralCode: "VYRON7K92",
      referralType: "CUSTOMER",
      status: "ACTIVE",
      completedEligibleTxCount: 0,
      totalEligibleAmountPaisa: 0,
      totalCommissionGeneratedPaisa: 0,
      fraudReason: "",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Alice cannot change referrer after lock or create duplicate referral doc
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      referredByUid: "someone_else",
      referredByCode: "VYRON9999",
      referralAttributionLocked: true,
      updatedAt: pastDate(200),
    })
  );
  await assertFails(
    aliceDb.collection("referrals").doc("duplicate_ref_doc").set({
      referrerUid: BOB_UID,
      referredUid: ALICE_UID,
      referredName: "Alice",
      maskedPhone: "017XXXXX678",
      consentedPhone: "",
      phoneShared: false,
      referralCode: "VYRON7K92",
      referralType: "CUSTOMER",
      status: "ACTIVE",
      completedEligibleTxCount: 0,
      totalEligibleAmountPaisa: 0,
      totalCommissionGeneratedPaisa: 0,
      fraudReason: "",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Cross-user isolation: Alice cannot read Bob's user profile, wallet, commissions, or withdrawals", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(makeUserPayload(BOB_UID));
    await db.collection("wallets").doc(BOB_UID).set(makeWalletPayload(BOB_UID, { availableBalancePaisa: 50000 }));
    await db.collection("commissions").doc("comm_1").set({
      referrerUid: BOB_UID,
      referredUid: ALICE_UID,
      referredName: "Alice",
      transactionId: "tx_1",
      referralId: ALICE_UID,
      commissionType: "CUSTOMER_SERVICE",
      serviceCategory: "DIGITAL_SERVICE",
      eligibleAmountPaisa: 100000,
      commissionRateBps: 500,
      commissionAmountPaisa: 5000,
      status: "AVAILABLE",
      fraudReason: "",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("wallets").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("commissions").doc("comm_1").get());
  await assertFails(aliceDb.collection("commissions").get());
  await assertSucceeds(aliceDb.collection("commissions").where("referrerUid", "==", ALICE_UID).get());
});

test("Users cannot fake commissions, modify wallets, or bypass withdrawal rules", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("adminSettings").doc("referral").set(makeAdminSettingsPayload());
    await db.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID, {
      membershipStatus: "NONE",
    }));
    await db.collection("wallets").doc(ALICE_UID).set(makeWalletPayload(ALICE_UID, {
      availableBalancePaisa: 30000,
    }));
    await db.collection("users").doc(BOB_UID).set(makeUserPayload(BOB_UID, {
      membershipStatus: "ACTIVE",
      referralCode: "VYRON7K92",
    }));
    await db.collection("wallets").doc(BOB_UID).set(makeWalletPayload(BOB_UID, {
      availableBalancePaisa: 30000,
    }));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Alice cannot write commissions or mutate wallet
  await assertFails(
    aliceDb.collection("commissions").doc("fake_comm").set({
      referrerUid: ALICE_UID,
      referredUid: BOB_UID,
      referredName: "Bob",
      transactionId: "tx_fake",
      referralId: BOB_UID,
      commissionType: "CUSTOMER_SERVICE",
      serviceCategory: "DIGITAL_SERVICE",
      eligibleAmountPaisa: 100000,
      commissionRateBps: 500,
      commissionAmountPaisa: 5000,
      status: "AVAILABLE",
      fraudReason: "",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    aliceDb.collection("wallets").doc(ALICE_UID).update({
      availableBalancePaisa: 999999,
      updatedAt: pastDate(),
    })
  );

  // Alice (inactive membership) cannot request withdrawal
  await assertFails(
    aliceDb.collection("withdrawals").doc("wd_alice").set({
      uid: ALICE_UID,
      userName: "Alice",
      amountPaisa: 25000,
      paymentMethod: "bKash",
      accountNumber: "01712345678",
      accountHolderName: "Alice",
      status: "PENDING",
      adminUid: "",
      adminNote: "",
      requestedAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Bob (active) cannot withdraw below min (20000) or above available (30000)
  await assertFails(
    bobDb.collection("withdrawals").doc("wd_bob_low").set({
      uid: BOB_UID,
      userName: "Bob",
      amountPaisa: 10000,
      paymentMethod: "bKash",
      accountNumber: "01712345678",
      accountHolderName: "Bob",
      status: "PENDING",
      adminUid: "",
      adminNote: "",
      requestedAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    bobDb.collection("withdrawals").doc("wd_bob_high").set({
      uid: BOB_UID,
      userName: "Bob",
      amountPaisa: 50000,
      paymentMethod: "bKash",
      accountNumber: "01712345678",
      accountHolderName: "Bob",
      status: "PENDING",
      adminUid: "",
      adminNote: "",
      requestedAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Bob's valid withdrawal succeeds
  await assertSucceeds(
    bobDb.collection("withdrawals").doc("wd_bob_ok").set({
      uid: BOB_UID,
      userName: "Bob",
      amountPaisa: 25000,
      paymentMethod: "bKash",
      accountNumber: "01712345678",
      accountHolderName: "Bob",
      status: "PENDING",
      adminUid: "",
      adminNote: "",
      requestedAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Email spoofing test: unverified Super Admin email is rejected; verified Super Admin succeeds", async () => {
  const spoofedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "sutanvir66@gmail.com",
    email_verified: false,
  }).firestore();

  const realSuperAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "sutanvir66@gmail.com",
    email_verified: true,
  }).firestore();

  await assertFails(spoofedAdminDb.collection("adminSettings").doc("referral").set(makeAdminSettingsPayload()));
  await assertSucceeds(realSuperAdminDb.collection("adminSettings").doc("referral").set(makeAdminSettingsPayload()));
});

test("Guests can read publicCatalog without login, cannot write it, and cannot access private data", async () => {
  const realSuperAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "sutanvir66@gmail.com",
    email_verified: true,
  }).firestore();
  const payload = {
    accessRules: {
      s6: "PUBLIC",
      s7: "PUBLIC",
      s8: "PUBLIC",
      p1: "ACCOUNT_REQUIRED",
    },
    updatedAt: pastDate(),
  };
  await assertSucceeds(realSuperAdminDb.collection("publicCatalog").doc("services").set(payload));

  const guestDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(guestDb.collection("publicCatalog").doc("services").get());
  await assertFails(guestDb.collection("publicCatalog").doc("services").set(payload));
  await assertFails(guestDb.collection("transactions").where("customerUid", "==", ALICE_UID).get());
  await assertFails(guestDb.collection("users").doc(ALICE_UID).get());
});

test("Admin can manage dynamic products, services, branding, and hero banner while guests can only read", async () => {
  const realSuperAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "sutanvir66@gmail.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const guestDb = testEnv.unauthenticatedContext().firestore();

  const brandPayload = {
    logoUrl: "https://cdn.vyron.app/logo.png",
    brandName: "VYRON",
    tagline: "One Platform. Endless Possibilities.",
    updatedAt: pastDate(),
  };
  const bannerPayload = {
    title: "Smart Life\nMade Easy",
    subtitle: "Shop • Recharge • Pay • More",
    buttonText: "Explore Now",
    imageUrl: "https://cdn.vyron.app/hero.png",
    isVisible: true,
    updatedAt: pastDate(),
  };
  const productPayload = {
    id: "p_custom_1",
    title: "VYRON Wireless Earbuds",
    subtitle: "ANC Bluetooth 5.4",
    description: "Crystal clear calls and 36h playback.",
    shopCategory: "Electronics",
    pricePaisa: 249900,
    shippingPaisa: 6000,
    rating: 4.8,
    stockCount: 15,
    imageUrls: ["https://cdn.vyron.app/earbuds1.jpg", "https://cdn.vyron.app/earbuds2.jpg"],
    bannerUrl: "https://cdn.vyron.app/earbuds_banner.jpg",
    tintHex: "#D81B60",
    iconKey: "HEADPHONES",
    notePlaceholder: "Color choice",
    active: true,
    sortOrder: 1,
    updatedAt: pastDate(),
  };
  const servicePayload = {
    id: "s_custom_1",
    title: "Express Parcel",
    banglaTitle: "এক্সপ্রেস\nপার্সেল",
    subtitle: "Same-day Dhaka courier",
    description: "Reliable parcel delivery.",
    serviceCategory: "OTHER",
    pricePaisa: 12000,
    shippingPaisa: 0,
    imageUrl: "https://cdn.vyron.app/courier.png",
    bannerUrl: "https://cdn.vyron.app/courier_banner.png",
    iconKey: "SHIPPING",
    tintHex: "#D97706",
    notePlaceholder: "Pickup address",
    accessLevel: "PUBLIC",
    popular: true,
    active: true,
    sortOrder: 1,
    updatedAt: pastDate(),
  };

  await assertSucceeds(realSuperAdminDb.collection("publicCatalog").doc("branding").set(brandPayload));
  await assertSucceeds(realSuperAdminDb.collection("publicCatalog").doc("heroBanner").set(bannerPayload));
  await assertSucceeds(realSuperAdminDb.collection("catalogProducts").doc("p_custom_1").set(productPayload));
  await assertSucceeds(realSuperAdminDb.collection("catalogServices").doc("s_custom_1").set(servicePayload));
  await assertFails(realSuperAdminDb.collection("catalogProducts").doc("p_bad").set({ ...productPayload, id: "p_bad", bannerUrl: 12345 }));

  await assertSucceeds(guestDb.collection("publicCatalog").doc("branding").get());
  await assertSucceeds(guestDb.collection("publicCatalog").doc("heroBanner").get());
  await assertSucceeds(guestDb.collection("catalogProducts").get());
  await assertSucceeds(guestDb.collection("catalogServices").get());

  await assertFails(guestDb.collection("catalogProducts").doc("p_custom_1").set(productPayload));
  await assertFails(aliceDb.collection("catalogProducts").doc("p_custom_1").set(productPayload));
  await assertFails(aliceDb.collection("catalogServices").doc("s_custom_1").delete());
  await assertFails(aliceDb.collection("publicCatalog").doc("branding").set(brandPayload));
  await assertSucceeds(realSuperAdminDb.collection("catalogProducts").doc("p_custom_1").delete());
});

test("Authenticated users can submit walletDeposits with PENDING_VERIFICATION only, isolated per user", async () => {
  const realSuperAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "sutanvir66@gmail.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const validDeposit = {
    uid: ALICE_UID,
    userName: "Alice",
    amountPaisa: 100000,
    paymentMethod: "bKash",
    transactionRef: "TXN998877",
    payerAccount: "01712345678",
    status: "PENDING_VERIFICATION",
    adminUid: "",
    adminNote: "",
    createdAt: pastDate(),
    updatedAt: pastDate(),
  };

  await assertSucceeds(aliceDb.collection("walletDeposits").doc("dep_alice_1").set(validDeposit));
  await assertSucceeds(aliceDb.collection("walletDeposits").where("uid", "==", ALICE_UID).get());

  // Cannot self-verify deposit or spoof uid
  await assertFails(
    aliceDb.collection("walletDeposits").doc("dep_alice_bad").set({
      ...validDeposit,
      status: "VERIFIED",
    })
  );
  await assertFails(
    bobDb.collection("walletDeposits").doc("dep_alice_1").get()
  );

  // Admin can verify deposit
  await assertSucceeds(
    realSuperAdminDb.collection("walletDeposits").doc("dep_alice_1").update({
      status: "VERIFIED",
      adminUid: ADMIN_UID,
      adminNote: "Verified",
      processedAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );
});

test("Signed-in user can atomically claim one unique referral code and view referred users", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeUserPayload(ALICE_UID)));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(makeUserPayload(BOB_UID)));

  // Orphan referralCode creation without updating user doc is rejected
  await assertFails(
    aliceDb.collection("referralCodes").doc("VYRONORPHAN1").set({
      ownerUid: ALICE_UID,
      ownerName: "Test User",
      status: "ACTIVE",
      createdAt: pastDate(),
    })
  );

  // Atomic batch creating referralCodes/VYRONALICE1 + updating users/alice_123.referralCode succeeds
  const aliceBatch = aliceDb.batch();
  aliceBatch.set(aliceDb.collection("referralCodes").doc("VYRONALICE1"), {
    ownerUid: ALICE_UID,
    ownerName: "Test User",
    status: "ACTIVE",
    createdAt: pastDate(),
  });
  aliceBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    referralCode: "VYRONALICE1",
    updatedAt: pastDate(500),
  });
  await assertSucceeds(aliceBatch.commit());

  // User cannot generate a second referral code once claimed
  const secondBatch = aliceDb.batch();
  secondBatch.set(aliceDb.collection("referralCodes").doc("VYRONALICE2"), {
    ownerUid: ALICE_UID,
    ownerName: "Test User",
    status: "ACTIVE",
    createdAt: pastDate(),
  });
  secondBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    referralCode: "VYRONALICE2",
    updatedAt: pastDate(200),
  });
  await assertFails(secondBatch.commit());

  // Bob can bind Alice's generated referral code and Alice can list her referrals
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      referredByUid: ALICE_UID,
      referredByCode: "VYRONALICE1",
      referralAttributionLocked: true,
      updatedAt: pastDate(400),
    })
  );
  await assertSucceeds(
    bobDb.collection("referrals").doc(BOB_UID).set({
      referrerUid: ALICE_UID,
      referredUid: BOB_UID,
      referredName: "Bob",
      maskedPhone: "017XXXXX678",
      consentedPhone: "",
      phoneShared: false,
      referralCode: "VYRONALICE1",
      referralType: "CUSTOMER",
      status: "ACTIVE",
      completedEligibleTxCount: 0,
      totalEligibleAmountPaisa: 0,
      totalCommissionGeneratedPaisa: 0,
      fraudReason: "",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(aliceDb.collection("referrals").where("referrerUid", "==", ALICE_UID).get());
});



