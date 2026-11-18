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

function validSavedSongPayload(userId, now = new Date(Date.now() - 2000)) {
  return {
    userId,
    trackId: "1440857781",
    title: "Nuvole Bianche",
    artist: "Ludovico Einaudi",
    album: "Una Mattina",
    genre: "Classical",
    artworkUrl: "https://example.com/art.jpg",
    previewUrl: "https://example.com/preview.m4a",
    appleMusicUrl: "https://music.apple.com/track/1440857781",
    durationMillis: 357000,
    moodId: "calm",
    moodConfidence: 0.92,
    moodNote: "Gentle cascading piano evokes serene stillness.",
    energyScore: 0.22,
    valenceScore: 0.64,
    createdAt: now,
    updatedAt: now,
  };
}

function validPlaylistPayload(userId, now = new Date(Date.now() - 2000)) {
  return {
    userId,
    name: "Midnight Rain",
    description: "Quiet reflections after dark",
    targetMoodId: "late_night",
    createdAt: now,
    updatedAt: now,
  };
}

function validPlaylistTrackPayload(userId, playlistId, now = new Date(Date.now() - 2000)) {
  return {
    userId,
    playlistId,
    trackId: "1440857781",
    title: "Nuvole Bianche",
    artist: "Ludovico Einaudi",
    album: "Una Mattina",
    genre: "Classical",
    durationMillis: 357000,
    moodId: "calm",
    moodNote: "Gentle piano",
    energyScore: 0.22,
    valenceScore: 0.64,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user cannot read or write saved_songs or playlists", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/saved_songs`).get());
  await assertFails(
    unauthDb.doc(`users/${ALICE_UID}/saved_songs/1440857781`).set(validSavedSongPayload(ALICE_UID))
  );
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/playlists`).get());
  await assertFails(
    unauthDb.doc(`users/${ALICE_UID}/playlists/pl_1`).set(validPlaylistPayload(ALICE_UID))
  );
});

test("Owner can create, read, update mood, and delete saved_songs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const docRef = aliceDb.doc(`users/${ALICE_UID}/saved_songs/1440857781`);

  await assertSucceeds(docRef.set(validSavedSongPayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/saved_songs`).get());

  await assertSucceeds(
    docRef.update({
      moodId: "late_night",
      moodConfidence: 0.88,
      moodNote: "Updated late night feel",
      energyScore: 0.35,
      valenceScore: 0.45,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field or immutable field mutation
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/saved_songs/1440857782`).set({
      ...validSavedSongPayload(ALICE_UID),
      id: "1440857782",
    })
  );
  await assertFails(
    docRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    docRef.update({
      moodId: "invalid_mood",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(docRef.delete());
});

test("Cross-user isolation prevents Bob from reading or modifying Alice's saved_songs and playlists", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/saved_songs/1440857781`).set(validSavedSongPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/playlists/pl_1`).set(validPlaylistPayload(ALICE_UID))
  );

  await assertFails(bobDb.collection(`users/${ALICE_UID}/saved_songs`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/saved_songs/1440857781`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/playlists/pl_1`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/playlists/pl_1`).delete());
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}/playlists/pl_2`).set(validPlaylistPayload(ALICE_UID))
  );
});

test("Playlist and playlist tracks enforce parent existence, ownership, and timestamp bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const playlistRef = aliceDb.doc(`users/${ALICE_UID}/playlists/pl_1`);
  const trackRef = aliceDb.doc(`users/${ALICE_UID}/playlists/pl_1/tracks/1440857781`);

  // Orphaned track without parent playlist must fail
  await assertFails(trackRef.set(validPlaylistTrackPayload(ALICE_UID, "pl_1")));

  // Create parent playlist then add track
  await assertSucceeds(playlistRef.set(validPlaylistPayload(ALICE_UID)));
  await assertSucceeds(trackRef.set(validPlaylistTrackPayload(ALICE_UID, "pl_1")));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/playlists/pl_1/tracks`).get());

  // Future timestamp must fail
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/playlists/pl_future`).set(
      validPlaylistPayload(ALICE_UID, new Date(Date.now() + 60000))
    )
  );

  // Rename playlist succeeds
  await assertSucceeds(
    playlistRef.update({
      name: "Midnight Rain Vol 2",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(trackRef.delete());
  await assertSucceeds(playlistRef.delete());
});
