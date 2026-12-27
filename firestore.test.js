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
const ADMIN_EMAIL = "priyushmahale143@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowMinus(ms = 1000) {
  return new Date(Date.now() - ms);
}

function validMachine(overrides = {}) {
  const ts = nowMinus(5000);
  return {
    code: "VX-001",
    name: "Mumbai CSMT Concourse",
    category: "RAILWAY",
    state: "Maharashtra",
    city: "Mumbai",
    address: "Platform 1 Main Hall, CSMT, Mumbai 400001",
    latitude: 18.9398,
    longitude: 72.8355,
    status: "ONLINE",
    active: true,
    totalSlots: 10,
    availableSlots: 7,
    slotStates: [
      "AVAILABLE", "OCCUPIED", "AVAILABLE", "AVAILABLE", "OCCUPIED",
      "AVAILABLE", "AVAILABLE", "OCCUPIED", "AVAILABLE", "AVAILABLE",
    ],
    powerWatts: 30,
    simulated: true,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validBooking(uid, overrides = {}) {
  const ts = nowMinus(2000);
  return {
    userId: uid,
    bookingCode: "VX-B2026-1001",
    machineId: "vx_001",
    machineCode: "VX-001",
    machineName: "Mumbai CSMT Concourse",
    machineCity: "Mumbai",
    slotNumber: 3,
    durationMinutes: 20,
    amountInr: 20,
    paymentMethod: "UPI_QR",
    paymentRef: "RAZORPAY-SIM-98123",
    paymentStatus: "VERIFIED",
    sessionStatus: "ACTIVE",
    lockerPinHash: "a".repeat(64),
    pinAttemptsLeft: 5,
    startTimeMillis: Date.now() - 1000,
    endTimeMillis: Date.now() + 20 * 60 * 1000,
    simulated: true,
    createdAt: ts,
    updatedAt: ts,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied everywhere", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("machines").where("active", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("support_tickets").where("userId", "==", ALICE_UID).get());
});

test("User profile enforces ownership and rejects shadow fields / role escalation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowMinus(3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Sharma",
      email: "alice@example.com",
      phoneNumber: "9876543210",
      phoneVerified: true,
      preferredCity: "Mumbai",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject ghost field / role escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: nowMinus(500),
    })
  );

  // Cross-user PII denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: nowMinus(500) }));

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice K. Sharma",
      preferredCity: "Pune",
      updatedAt: nowMinus(500),
    })
  );
});

test("Admin verified email check blocks spoofed unverified token", async () => {
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const realAdminDb = testEnv
    .authenticatedContext("admin_uid", { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await assertFails(spoofedAdminDb.collection("machines").doc("vx_001").set(validMachine()));
  await assertSucceeds(realAdminDb.collection("machines").doc("vx_001").set(validMachine()));
});

test("Machines query aligns with rules; regular user can only update slot states on ONLINE machine", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("machines").doc("vx_001").set(validMachine());
    await ctx.firestore().collection("machines").doc("vx_off").set(validMachine({ code: "VX-999", status: "OFFLINE" }));
    await ctx.firestore().collection("machines").doc("vx_hid").set(validMachine({ code: "VX-HID", active: false }));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  // Aligned active query succeeds; unfiltered query fails
  await assertSucceeds(aliceDb.collection("machines").where("active", "==", true).get());
  await assertFails(aliceDb.collection("machines").get());

  // Cannot create or delete machines
  await assertFails(aliceDb.collection("machines").doc("vx_fake").set(validMachine({ code: "VX-FAKE" })));
  await assertFails(aliceDb.collection("machines").doc("vx_001").delete());

  // Valid slot booking update on ONLINE machine
  await assertSucceeds(
    aliceDb.collection("machines").doc("vx_001").update({
      slotStates: [
        "AVAILABLE", "OCCUPIED", "OCCUPIED", "AVAILABLE", "OCCUPIED",
        "AVAILABLE", "AVAILABLE", "OCCUPIED", "AVAILABLE", "AVAILABLE",
      ],
      availableSlots: 6,
      updatedAt: nowMinus(500),
    })
  );

  // Blocked on OFFLINE machine or non-slot fields
  await assertFails(
    aliceDb.collection("machines").doc("vx_off").update({
      slotStates: Array(10).fill("AVAILABLE"),
      availableSlots: 10,
      updatedAt: nowMinus(500),
    })
  );
  await assertFails(
    aliceDb.collection("machines").doc("vx_001").update({
      name: "Hijacked Station",
      updatedAt: nowMinus(500),
    })
  );
});

test("Bookings enforce ownership, machine existence, and terminal state lock", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("machines").doc("vx_001").set(validMachine());
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Orphaned machine rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("b_bad").set(
      validBooking(ALICE_UID, { machineId: "missing_machine" })
    )
  );

  // Reject extra @DocumentId 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("b_id").set(
      validBooking(ALICE_UID, { id: "b_id" })
    )
  );

  // Valid booking create & list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("b_1").set(validBooking(ALICE_UID))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookings").get());

  // Cross-user booking access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookings").get());

  // Complete session -> terminal lock blocks subsequent user edit
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("b_1").update({
      sessionStatus: "COMPLETED",
      lockerPinHash: "",
      updatedAt: nowMinus(400),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("b_1").update({
      sessionStatus: "ACTIVE",
      updatedAt: nowMinus(200),
    })
  );
});

test("Support tickets enforce user isolation and aligned list query", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowMinus(2000);

  await assertSucceeds(
    aliceDb.collection("support_tickets").doc("t_1").set({
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      category: "LOCKER_ISSUE",
      machineCode: "VX-001",
      bookingCode: "VX-B2026-1001",
      subject: "Locker door delayed",
      description: "Slot 03 took a few seconds to latch after payment.",
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("support_tickets").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("support_tickets").get());
  await assertFails(bobDb.collection("support_tickets").doc("t_1").get());
  await assertFails(
    aliceDb.collection("support_tickets").doc("t_1").update({ status: "RESOLVED", updatedAt: nowMinus(500) })
  );
});
