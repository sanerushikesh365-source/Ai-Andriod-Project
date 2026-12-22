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
const ADMIN_EMAIL = "sanerushikesh363@gmail.com";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read catalog or write data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("products").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("orders").where("userId", "==", ALICE_UID).get());
});

test("User profile isolation and role escalation protection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const past = new Date(Date.now() - 5000);

  // Alice creates valid customer profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Collector",
      email: "alice@example.com",
      role: "customer",
      darkMode: true,
      newsletterOptIn: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob cannot read Alice's PII profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Alice cannot self-escalate role to admin
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice can update allowed profile fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice K.",
      darkMode: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admin spoofed unverified email is rejected; verified admin succeeds", async () => {
  const spoofDb = testEnv
    .authenticatedContext("spoof_1", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const past = new Date(Date.now() - 5000);

  const productPayload = {
    name: "Neo Samurai 1/7 Scale",
    sku: "AV-FIG-001",
    categoryId: "anime_figures",
    series: "Neon Ronin Chronicles",
    characterName: "Kaito Zero",
    productType: "Scale Figure",
    description: "Limited cyber samurai figure.",
    imageKey: "img_prod_figure",
    priceCents: 18900,
    salePriceCents: 15900,
    stock: 12,
    rating: 4.9,
    reviewCount: 42,
    featured: true,
    trending: true,
    bestSeller: true,
    newArrival: true,
    limitedEdition: true,
    upcoming: false,
    active: true,
    tags: ["scale", "cyberpunk"],
    variantOptions: ["Standard Edition", "LED Base"],
    createdAt: past,
    updatedAt: past,
  };

  await assertFails(spoofDb.collection("products").doc("prod_001").set(productPayload));
  await assertSucceeds(adminDb.collection("products").doc("prod_001").set(productPayload));

  // Extra @DocumentId 'id' field rejected
  await assertFails(
    adminDb.collection("products").doc("prod_002").set({
      ...productPayload,
      id: "prod_002",
    })
  );

  // Regular customer can read products but cannot create/update
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("products").get());
  await assertFails(aliceDb.collection("products").doc("prod_003").set(productPayload));
});

test("Cart, Wishlist, and Addresses are strictly owner-scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("item_1").set({
      productId: "prod_001",
      productName: "Neo Samurai Figure",
      sku: "AV-FIG-001",
      imageKey: "img_prod_figure",
      variantLabel: "Standard Edition",
      unitPriceCents: 15900,
      quantity: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cartItems").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("item_1").delete());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("prod_001").set({
      productId: "prod_001",
      productName: "Neo Samurai Figure",
      imageKey: "img_prod_figure",
      priceCents: 15900,
      createdAt: past,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("wishlist").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").set({
      recipientName: "Alice Collector",
      phone: "555-0199",
      streetLine: "742 Cyber Ave",
      city: "San Francisco",
      state: "CA",
      postalCode: "94107",
      country: "USA",
      defaultAddress: true,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").get());
});

test("Orders enforce query alignment, demo status bounds, and admin fulfillment control", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const past = new Date(Date.now() - 5000);

  const orderPayload = {
    userId: ALICE_UID,
    orderNumber: "AV-20261221-1001",
    customerName: "Alice Collector",
    customerEmail: "alice@example.com",
    shippingAddress: "742 Cyber Ave, San Francisco, CA 94107, USA",
    shippingMethod: "Express Air",
    couponCode: "ANIME10",
    itemsSummary: ["Neo Samurai x1 (Standard Edition)"],
    subtotalCents: 15900,
    discountCents: 1590,
    shippingCents: 1200,
    totalCents: 15510,
    paymentStatus: "DEMO_PENDING",
    fulfillmentStatus: "PENDING",
    trackingNumber: "",
    createdAt: past,
    updatedAt: past,
  };

  await assertSucceeds(aliceDb.collection("orders").doc("ord_001").set(orderPayload));

  // Aligned filtered query succeeds; unfiltered query fails for customer
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("orders").get());

  // Bob cannot view Alice's order
  await assertFails(bobDb.collection("orders").doc("ord_001").get());

  // Alice cannot mark her order SHIPPED or DEMO_AUTHORIZED
  await assertFails(
    aliceDb.collection("orders").doc("ord_001").update({
      fulfillmentStatus: "SHIPPED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice can request cancellation on PENDING order
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_001").update({
      fulfillmentStatus: "CANCEL_REQUESTED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin can list all orders and update tracking/status
  await assertSucceeds(adminDb.collection("orders").get());
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_001").update({
      fulfillmentStatus: "SHIPPED",
      paymentStatus: "DEMO_AUTHORIZED",
      trackingNumber: "AV-TRK-998877",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Audit logs are admin-only and immutable", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const past = new Date(Date.now() - 5000);

  const logPayload = {
    actorUid: ADMIN_UID,
    actorEmail: ADMIN_EMAIL,
    action: "SEED_CATALOG",
    entityType: "Product",
    entityId: "batch_demo",
    details: "Seeded 12 demo products",
    createdAt: past,
  };

  await assertFails(aliceDb.collection("auditLogs").doc("log_1").set(logPayload));
  await assertSucceeds(adminDb.collection("auditLogs").doc("log_1").set(logPayload));
  await assertFails(adminDb.collection("auditLogs").doc("log_1").update({ details: "tampered" }));
  await assertFails(adminDb.collection("auditLogs").doc("log_1").delete());
});

test("Future timestamp tampering is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const future = new Date(Date.now() + 60000);
  await assertFails(
    aliceDb.collection("reviews").doc("rev_bad").set({
      productId: "prod_001",
      userId: ALICE_UID,
      authorName: "Alice",
      rating: 5,
      title: "Great!",
      body: "Amazing figure quality.",
      createdAt: future,
      updatedAt: future,
    })
  );
});

test("AnimeSeries and Characters allow signed-in read and admin-only writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const past = new Date(Date.now() - 5000);

  const seriesPayload = {
    name: "Naruto",
    slug: "naruto",
    genre: "Shonen",
    tagline: "Shinobi legends",
    description: "Demo series store",
    imageKey: "img_hero_banner",
    accentColorHex: "#F97316",
    rating: 4.9,
    featured: true,
    active: true,
    sortOrder: 1,
    createdAt: past,
    updatedAt: past,
  };

  await assertFails(unauthDb.collection("animeSeries").get());
  await assertFails(aliceDb.collection("animeSeries").doc("naruto").set(seriesPayload));
  await assertSucceeds(adminDb.collection("animeSeries").doc("naruto").set(seriesPayload));
  await assertSucceeds(aliceDb.collection("animeSeries").get());

  const charPayload = {
    seriesId: "naruto",
    name: "Naruto Uzumaki",
    role: "Protagonist",
    description: "Demo character",
    active: true,
    createdAt: past,
    updatedAt: past,
  };

  await assertFails(aliceDb.collection("characters").doc("ch_nar_1").set(charPayload));
  await assertSucceeds(adminDb.collection("characters").doc("ch_nar_1").set(charPayload));
  await assertSucceeds(aliceDb.collection("characters").get());
});

