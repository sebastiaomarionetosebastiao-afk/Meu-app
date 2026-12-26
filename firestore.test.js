const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_001";
const ADMIN_EMAIL = "sebastiaomarionetosebastiao@gmail.com";
const USER_UID = "user_alice";
const OTHER_UID = "user_bob";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function adminCtx() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
}

function spoofedAdminCtx() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
}

function userCtx(uid = USER_UID) {
  return testEnv.authenticatedContext(uid, {
    email: `${uid}@example.com`,
    email_verified: true,
  }).firestore();
}

function validWallpaper(overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    title: "Neon Ronin 4K",
    description: "Samurai futurista sob a lua roxa.",
    categoryId: "anime",
    categoryName: "Anime",
    imageUrl: "bundled:img_wall_anime",
    resolution: "4K",
    tags: ["anime", "samurai", "neon"],
    downloadCount: 0,
    favoriteCount: 0,
    featured: true,
    active: true,
    uploadedBy: ADMIN_UID,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("wallpapers").where("active", "==", true).get());
  await assertFails(unauth.collection("categories").get());
  await assertFails(unauth.collection("config").doc("app").get());
  await assertFails(unauth.collection("users").doc(USER_UID).get());
});

test("Admin can create/update/delete categories and wallpapers; spoofed unverified admin is blocked", async () => {
  const admin = adminCtx();
  const spoofed = spoofedAdminCtx();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    admin.collection("categories").doc("anime").set({
      name: "Anime",
      description: "Wallpapers de anime em HD e 4K.",
      iconKey: "auto_awesome",
      accentColorHex: "#A855F7",
      sortOrder: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(
    spoofed.collection("categories").doc("filmes").set({
      name: "Filmes",
      description: "Tentativa sem email verificado.",
      iconKey: "movie",
      accentColorHex: "#00D4FF",
      sortOrder: 2,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    admin.collection("wallpapers").doc("wall_1").set(validWallpaper())
  );

  // Reject extra @DocumentId 'id' field
  await assertFails(
    admin.collection("wallpapers").doc("wall_2").set(validWallpaper({ id: "wall_2" }))
  );

  // Reject future timestamp
  await assertFails(
    admin.collection("wallpapers").doc("wall_future").set(
      validWallpaper({ createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Admin can update title preserving createdAt and uploadedBy
  await assertSucceeds(
    admin.collection("wallpapers").doc("wall_1").update({
      title: "Neon Ronin Ultra 4K",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin cannot delete /config/app
  await assertSucceeds(
    admin.collection("config").doc("app").set({
      adUrl: "https://uplcm.com/4/12573987",
      adMessage: "Antes de descarregar, apoie a nossa plataforma através da publicidade.",
      updatedBy: ADMIN_UID,
      updatedAt: past,
    })
  );
  await assertFails(admin.collection("config").doc("app").delete());
});

test("Regular user can read active wallpapers, increment download/favorite counters by 1, cannot tamper", async () => {
  const admin = adminCtx();
  const alice = userCtx(USER_UID);
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(admin.collection("wallpapers").doc("w_active").set(validWallpaper()));
  await assertSucceeds(admin.collection("wallpapers").doc("w_hidden").set(validWallpaper({ active: false })));

  // Active filtered query succeeds; unfiltered query fails for regular user
  await assertSucceeds(alice.collection("wallpapers").where("active", "==", true).get());
  await assertFails(alice.collection("wallpapers").get());
  await assertFails(alice.collection("wallpapers").doc("w_hidden").get());

  // Valid +1 download increment
  await assertSucceeds(
    alice.collection("wallpapers").doc("w_active").update({
      downloadCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject arbitrary +10 jump
  await assertFails(
    alice.collection("wallpapers").doc("w_active").update({
      downloadCount: 11,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid +1 and -1 favorite toggle
  await assertSucceeds(
    alice.collection("wallpapers").doc("w_active").update({
      favoriteCount: 1,
      updatedAt: new Date(Date.now() - 900),
    })
  );
  await assertSucceeds(
    alice.collection("wallpapers").doc("w_active").update({
      favoriteCount: 0,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Cannot go negative
  await assertFails(
    alice.collection("wallpapers").doc("w_active").update({
      favoriteCount: -1,
      updatedAt: new Date(Date.now() - 700),
    })
  );

  // Cannot edit wallpaper metadata
  await assertFails(
    alice.collection("wallpapers").doc("w_active").update({
      title: "Hacked Title",
      updatedAt: past,
    })
  );

  // Cannot update ad URL
  await assertSucceeds(
    admin.collection("config").doc("app").set({
      adUrl: "https://uplcm.com/4/12573987",
      adMessage: "Antes de descarregar, apoie a nossa plataforma através da publicidade.",
      updatedBy: ADMIN_UID,
      updatedAt: past,
    })
  );
  await assertSucceeds(alice.collection("config").doc("app").get());
  await assertFails(
    alice.collection("config").doc("app").update({
      adUrl: "https://evil.example/ad",
      adMessage: "Hacked message",
      updatedBy: USER_UID,
      updatedAt: past,
    })
  );
});

test("User profiles, favorites, and download events enforce strict per-user isolation", async () => {
  const alice = userCtx(USER_UID);
  const bob = userCtx(OTHER_UID);
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    alice.collection("users").doc(USER_UID).set({
      userId: USER_UID,
      displayName: "Alice",
      email: "alice@example.com",
      totalDownloads: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Cross-user profile read/write blocked
  await assertFails(bob.collection("users").doc(USER_UID).get());
  await assertFails(bob.collection("users").doc(USER_UID).update({ displayName: "Bob", updatedAt: past }));

  // Favorites CRUD strictly owner-scoped
  await assertSucceeds(
    alice.collection("users").doc(USER_UID).collection("favorites").doc("wall_1").set({
      wallpaperId: "wall_1",
      title: "Neon Ronin 4K",
      imageUrl: "bundled:img_wall_anime",
      categoryName: "Anime",
      resolution: "4K",
      createdAt: past,
    })
  );
  await assertSucceeds(alice.collection("users").doc(USER_UID).collection("favorites").get());
  await assertFails(bob.collection("users").doc(USER_UID).collection("favorites").get());
  await assertFails(bob.collection("users").doc(USER_UID).collection("favorites").doc("wall_1").delete());
  await assertSucceeds(alice.collection("users").doc(USER_UID).collection("favorites").doc("wall_1").delete());

  // Download event create and filtered query
  await assertSucceeds(
    alice.collection("download_events").doc("evt_1").set({
      userId: USER_UID,
      wallpaperId: "wall_1",
      wallpaperTitle: "Neon Ronin 4K",
      categoryName: "Anime",
      resolution: "4K",
      createdAt: past,
    })
  );
  await assertSucceeds(alice.collection("download_events").where("userId", "==", USER_UID).get());
  await assertFails(bob.collection("download_events").where("userId", "==", USER_UID).get());
  await assertFails(alice.collection("download_events").doc("evt_1").delete());
});
