const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_01";
const BOB_UID = "bob_uid_02";
const ADMIN_UID = "admin_uid_99";
const ADMIN_EMAIL = "akashseno2012@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function adminCtx() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("wallets").doc(ALICE_UID).get());
  await assertFails(db.collection("tasks").where("active", "==", true).get());
  await assertFails(db.collection("withdrawals").where("userId", "==", ALICE_UID).get());
});

test("User registration grants exact 100 welcome bonus once and blocks self balance edits", async () => {
  const now = new Date(Date.now() - 1000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("phone_registry").doc("01711112222"), {
    userId: ALICE_UID,
    createdAt: now,
  });
  batch.set(aliceDb.collection("referral_codes").doc("TV123456"), {
    userId: ALICE_UID,
    code: "TV123456",
    createdAt: now,
  });
  batch.set(aliceDb.collection("users").doc(ALICE_UID), {
    userId: ALICE_UID,
    fullName: "Alice Rahman",
    email: "alice@example.com",
    mobileNumber: "01711112222",
    referralCode: "TV123456",
    role: "user",
    status: "active",
    whatsappCountryCode: "+880",
    whatsappNumber: "",
    whatsappStatus: "disconnected",
    welcomeBonusCredited: true,
    firstWithdrawalPaid: false,
    createdAt: now,
    updatedAt: now,
  });
  batch.set(aliceDb.collection("wallets").doc(ALICE_UID), {
    userId: ALICE_UID,
    mainBalance: 100,
    welcomeBonus: 100,
    smsEarnings: 0,
    taskEarnings: 0,
    referralEarnings: 0,
    totalWithdrawn: 0,
    welcomeBonusClaimed: true,
    updatedAt: now,
  });
  batch.set(aliceDb.collection("transactions").doc(`welcome_${ALICE_UID}`), {
    userId: ALICE_UID,
    type: "welcome_bonus",
    amount: 100,
    title: "Welcome Bonus",
    status: "completed",
    referenceId: `welcome_${ALICE_UID}`,
    createdAt: now,
  });
  await assertSucceeds(batch.commit());

  // User cannot modify their own balance
  await assertFails(
    aliceDb.collection("wallets").doc(ALICE_UID).update({
      mainBalance: 99999,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // User cannot escalate role or fake active WhatsApp status
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      whatsappStatus: "active",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation blocks Bob from reading Alice's wallet, profile, and transactions", async () => {
  const now = new Date(Date.now() - 2000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("wallets").doc(ALICE_UID).set({
      userId: ALICE_UID,
      mainBalance: 300,
      welcomeBonus: 100,
      smsEarnings: 200,
      taskEarnings: 0,
      referralEarnings: 0,
      totalWithdrawn: 0,
      welcomeBonusClaimed: true,
      updatedAt: now,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("wallets").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("transactions").where("userId", "==", ALICE_UID).get());
});

test("Admin can manage tasks and announcements; users can only read active ones", async () => {
  const now = new Date(Date.now() - 1000);
  const admDb = adminCtx().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    admDb.collection("tasks").doc("task_sms_1").set({
      title: "Verified SMS Campaign",
      description: "Send consent-based campaign messages",
      category: "sms",
      rewardAmount: 20,
      instructions: "Confirm recipient opt-in",
      active: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("tasks").doc("hack_task").set({
      title: "Fake Task",
      description: "Bypass",
      category: "general",
      rewardAmount: 5000,
      instructions: "Nope",
      active: true,
      createdBy: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("tasks").where("active", "==", true).get());
  await assertFails(aliceDb.collection("tasks").get());
});

test("Self-referral is blocked; valid referral relationship succeeds and prevents duplicate payout", async () => {
  const now = new Date(Date.now() - 1000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("referral_codes").doc("ALICEREF").set({
      userId: ALICE_UID,
      code: "ALICEREF",
      createdAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Self referral rejected
  await assertFails(
    aliceDb.collection("referrals").doc(ALICE_UID).set({
      referredUid: ALICE_UID,
      referredName: "Alice",
      referrerId: ALICE_UID,
      referralCode: "ALICEREF",
      status: "pending",
      bonusAmount: 0,
      bonusCredited: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid referral created once
  await assertSucceeds(
    bobDb.collection("referrals").doc(BOB_UID).set({
      referredUid: BOB_UID,
      referredName: "Bob",
      referrerId: ALICE_UID,
      referralCode: "ALICEREF",
      status: "pending",
      bonusAmount: 0,
      bonusCredited: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Referrer cannot self-credit bonus
  await assertFails(
    aliceDb.collection("referrals").doc(BOB_UID).update({
      status: "eligible",
      bonusCredited: true,
      bonusAmount: 50,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Withdrawals enforce min 250, balance check, and block duplicate payout", async () => {
  const now = new Date(Date.now() - 1000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice",
      mobileNumber: "01711112222",
      referralCode: "TV123456",
      role: "user",
      status: "active",
      whatsappCountryCode: "+880",
      whatsappStatus: "disconnected",
      welcomeBonusCredited: true,
      firstWithdrawalPaid: false,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("wallets").doc(ALICE_UID).set({
      userId: ALICE_UID,
      mainBalance: 300,
      welcomeBonus: 100,
      smsEarnings: 200,
      taskEarnings: 0,
      referralEarnings: 0,
      totalWithdrawn: 0,
      welcomeBonusClaimed: true,
      updatedAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const admDb = adminCtx().firestore();

  // Below minimum rejected
  await assertFails(
    aliceDb.collection("withdrawals").doc("w_low").set({
      userId: ALICE_UID,
      userName: "Alice",
      method: "bkash",
      accountNumber: "01711112222",
      amount: 100,
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Exceeding balance rejected
  await assertFails(
    aliceDb.collection("withdrawals").doc("w_high").set({
      userId: ALICE_UID,
      userName: "Alice",
      method: "nagad",
      accountNumber: "01711112222",
      amount: 500,
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid request succeeds
  await assertSucceeds(
    aliceDb.collection("withdrawals").doc("w_ok").set({
      userId: ALICE_UID,
      userName: "Alice",
      method: "bkash",
      accountNumber: "01711112222",
      amount: 250,
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin marks paid
  await assertSucceeds(
    admDb.collection("withdrawals").doc("w_ok").update({
      status: "paid",
      paymentReference: "TRX998877",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal state blocks duplicate payout update
  await assertFails(
    admDb.collection("withdrawals").doc("w_ok").update({
      paymentReference: "DUP123",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Email spoofing with unverified admin email is denied", async () => {
  const spoofDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
  await assertFails(spoofDb.collection("admin_logs").get());
  await assertFails(spoofDb.collection("users").get());
});

test("Password hashes in user_credentials are strictly owner-only (even admin denied)", async () => {
  const now = new Date(Date.now() - 1000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const admDb = adminCtx().firestore();

  await assertSucceeds(
    aliceDb.collection("user_credentials").doc(ALICE_UID).set({
      userId: ALICE_UID,
      passwordHash: "aGFzaGVkcGFzc3dvcmRiYXNlNjRleGFtcGxlMTIzNDU2Nzg=",
      passwordSalt: "c2FsdGJhc2U2NGV4YW1wbGU=",
      passwordIterations: 120000,
      mobileVerified: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("user_credentials").doc(ALICE_UID).get());
  await assertFails(admDb.collection("user_credentials").doc(ALICE_UID).get());
  await assertFails(admDb.collection("user_credentials").get());
});

test("WhatsApp connection requests protect pairing codes and forbid fake Active status", async () => {
  const now = new Date(Date.now() - 1000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice",
      mobileNumber: "01711112222",
      referralCode: "TV123456",
      role: "user",
      status: "active",
      whatsappCountryCode: "+880",
      whatsappNumber: "",
      whatsappStatus: "disconnected",
      welcomeBonusCredited: true,
      firstWithdrawalPaid: false,
      createdAt: now,
      updatedAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const admDb = adminCtx().firestore();

  await assertSucceeds(
    aliceDb.collection("whatsapp_connection_requests").doc("req_alice_1").set({
      request_id: "req_alice_1",
      user_id: ALICE_UID,
      user_name: "Alice",
      registered_mobile: "01711112222",
      whatsapp_number: "+8801711112222",
      country_code: "+880",
      request_status: "pending_approval",
      verified_connection_status: "unverified",
      admin_note: "",
      created_at: now,
      updated_at: now,
    })
  );

  // Admin can view and approve to waiting_for_connection, but CANNOT fabricate Active or pairing code
  await assertSucceeds(admDb.collection("whatsapp_connection_requests").doc("req_alice_1").get());
  await assertSucceeds(
    admDb.collection("whatsapp_connection_requests").doc("req_alice_1").update({
      request_status: "waiting_for_connection",
      verified_connection_status: "waiting_for_connection",
      admin_note: "Approved for official WhatsApp linking",
      updated_at: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    admDb.collection("whatsapp_connection_requests").doc("req_alice_1").update({
      request_status: "active",
      verified_connection_status: "active",
      updated_at: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    admDb.collection("whatsapp_connection_requests").doc("req_alice_1")
      .collection("private").doc("linking").set({ pairing_code: "FAKE-1234" })
  );

  // Bob cannot view Alice's request or pairing code
  await assertFails(bobDb.collection("whatsapp_connection_requests").doc("req_alice_1").get());
  await assertFails(
    bobDb.collection("whatsapp_connection_requests").doc("req_alice_1")
      .collection("private").doc("linking").get()
  );

  // Admin cannot read private pairing code either
  await assertFails(
    admDb.collection("whatsapp_connection_requests").doc("req_alice_1")
      .collection("private").doc("linking").get()
  );
});

