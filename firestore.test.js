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

function validCreatePayload(uid, createdDate) {
  return {
    userId: uid,
    activeCharacter: "DANTE",
    regionName: "Hollow Creek Desert",
    cash: 185,
    timeOfDayHours: 17.8,
    odometerKm: 0.0,
    questStage: 0,
    dantePayload: "{\"x\":-10.0,\"z\":-203.0}",
    rogerioPayload: "{\"x\":-13.0,\"z\":-201.0}",
    vehiclePayload: "{\"x\":-18.0,\"z\":-195.0}",
    inventoryPayload: "[]",
    collectedIds: ["part_engine"],
    triggeredEncounters: ["intro_crash"],
    createdAt: createdDate,
    updatedAt: createdDate,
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

test("Unauthenticated user cannot read or write road_trips", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("road_trips").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("road_trips").doc("primary")
      .set(validCreatePayload(ALICE_UID, new Date(Date.now() - 1000)))
  );
});

test("Authenticated owner: valid Kotlin create, partial update, and list query succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const docRef = aliceDb.collection("users").doc(ALICE_UID).collection("road_trips").doc("primary");

  await assertSucceeds(docRef.set(validCreatePayload(ALICE_UID, created)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("road_trips").get());

  await assertSucceeds(
    docRef.update({
      activeCharacter: "ROGERIO",
      regionName: "Route 66 Corridor",
      cash: 210,
      timeOfDayHours: 18.4,
      odometerKm: 12.5,
      questStage: 2,
      dantePayload: "{\"x\":0.0,\"z\":280.0}",
      rogerioPayload: "{\"x\":0.0,\"z\":280.0}",
      vehiclePayload: "{\"x\":0.0,\"z\":280.0}",
      inventoryPayload: "[]",
      collectedIds: ["part_engine", "part_battery"],
      triggeredEncounters: ["intro_crash", "enter_r66"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Rejects cross-user reads/writes, @DocumentId 'id' injection, immutable field mutation, and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("road_trips").doc("primary")
      .set(validCreatePayload(ALICE_UID, created))
  );

  // Cross-user denial
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("road_trips").doc("primary").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("road_trips").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("road_trips").doc("primary")
      .update({ cash: 99999, updatedAt: new Date(Date.now() - 1000) })
  );

  // Ghost key ('id') injection rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("road_trips").doc("secondary")
      .set({ ...validCreatePayload(ALICE_UID, created), id: "secondary" })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("road_trips").doc("primary")
      .update({ createdAt: new Date(Date.now() - 500), updatedAt: new Date(Date.now() - 500) })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("road_trips").doc("future_doc")
      .set(validCreatePayload(ALICE_UID, new Date(Date.now() + 60000)))
  );
});
