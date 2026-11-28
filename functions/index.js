/**
 * VYRON Reference Firebase Cloud Functions (Node.js / Firebase Functions v2)
 *
 * NOTE: Deploying Firebase Cloud Functions requires the Firebase Blaze (pay-as-you-go) plan.
 * Do NOT deploy without confirming billing and live Bangladesh payment gateway credentials
 * (bKash / Nagad / Rocket / SSLCommerz webhook secrets).
 *
 * For Spark/development environments, the equivalent atomic Firestore transactions are exposed
 * inside the Super Admin Console (`AdminCommissionEngine.kt`), protected by zero-trust `firestore.rules`.
 */

const { onDocumentUpdated } = require("firebase-functions/v2/firestore");
const { onSchedule } = require("firebase-functions/v2/scheduler");
const admin = require("firebase-admin");
const crypto = require("crypto");

admin.initializeApp();

const DATABASE_ID = "ai-studio-android-vyron-602af042-008b-406a-8d18-68cfe659af55";
const db = admin.firestore();
db.settings({ databaseId: DATABASE_ID });

function generateUniqueCode() {
  const chars = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
  let code = "VYRON";
  for (let i = 0; i < 4; i++) {
    code += chars[crypto.randomInt(0, chars.length)];
  }
  return code;
}

exports.onMembershipPaymentVerified = onDocumentUpdated(
  { document: "membershipPayments/{paymentId}", database: DATABASE_ID },
  async (event) => {
    const before = event.data.before.data();
    const after = event.data.after.data();
    if (!before || !after) return;
    if (before.status === "VERIFIED" || after.status !== "VERIFIED") return;

    const paymentId = event.params.paymentId;
    const codeCandidate = generateUniqueCode();

    await db.runTransaction(async (tx) => {
      const userRef = db.collection("users").doc(after.userId);
      const userSnap = await tx.get(userRef);
      if (!userSnap.exists) return;
      const user = userSnap.data();

      const assignedCode = user.referralCode || codeCandidate;
      if (!user.referralCode) {
        tx.set(db.collection("referralCodes").doc(assignedCode), {
          ownerUid: user.uid,
          ownerName: user.name || "VYRON Member",
          status: "ACTIVE",
          createdAt: admin.firestore.FieldValue.serverTimestamp(),
        });
      }

      const expiryMillis = Date.now() + after.durationDays * 86400000;
      tx.update(userRef, {
        membershipStatus: "ACTIVE",
        membershipExpiryMillis: expiryMillis,
        referralCode: assignedCode,
        updatedAt: admin.firestore.FieldValue.serverTimestamp(),
      });
    });
  }
);

exports.onServiceTransactionCompletedOrRefunded = onDocumentUpdated(
  { document: "transactions/{txId}", database: DATABASE_ID },
  async (event) => {
    const before = event.data.before.data();
    const after = event.data.after.data();
    if (!before || !after) return;
    const txId = event.params.txId;

    if (before.transactionStatus !== "COMPLETED" && after.transactionStatus === "COMPLETED" && !after.commissionProcessed) {
      // Idempotent integer-paisa commission + cashback processing
      const commId = `comm_${txId}`;
      const commRef = db.collection("commissions").doc(commId);
      await db.runTransaction(async (tx) => {
        const existing = await tx.get(commRef);
        if (existing.exists) return;
        const settingsSnap = await tx.get(db.collection("adminSettings").doc("referral"));
        const settings = settingsSnap.data() || {};
        if (!settings.referralEnabled || !settings.customerReferralEnabled) return;
        if (!after.referrerUid || after.referrerUid === after.customerUid) return;

        const rateBps = (settings.serviceCommissionRatesBps || {})[after.serviceCategory] || 0;
        const eligible = Number(after.subtotalPaisa || 0);
        const commAmount = Math.floor((eligible * rateBps) / 10000);
        if (commAmount <= 0) return;

        tx.set(commRef, {
          referrerUid: after.referrerUid,
          referredUid: after.customerUid,
          referredName: after.customerName || "Customer",
          transactionId: txId,
          referralId: after.customerUid,
          commissionType: "CUSTOMER_SERVICE",
          serviceCategory: after.serviceCategory,
          eligibleAmountPaisa: eligible,
          commissionRateBps: rateBps,
          commissionAmountPaisa: commAmount,
          status: "PENDING",
          fraudReason: "",
          createdAt: admin.firestore.FieldValue.serverTimestamp(),
          updatedAt: admin.firestore.FieldValue.serverTimestamp(),
        });
      });
    }
  }
);

exports.approveMaturedCommissions = onSchedule("every 1 hours", async () => {
  const settingsSnap = await db.collection("adminSettings").doc("referral").get();
  const hours = settingsSnap.exists ? (settingsSnap.data().commissionApprovalHours || 24) : 24;
  const cutoff = admin.firestore.Timestamp.fromMillis(Date.now() - hours * 3600000);

  const pendingSnap = await db
    .collection("commissions")
    .where("status", "==", "PENDING")
    .where("createdAt", "<=", cutoff)
    .limit(100)
    .get();

  for (const doc of pendingSnap.docs) {
    const comm = doc.data();
    await db.runTransaction(async (tx) => {
      const fresh = await tx.get(doc.ref);
      if (fresh.data().status !== "PENDING") return;
      const walletRef = db.collection("wallets").doc(comm.referrerUid);
      const walletSnap = await tx.get(walletRef);
      const w = walletSnap.exists ? walletSnap.data() : {};
      tx.update(doc.ref, {
        status: "AVAILABLE",
        approvedAt: admin.firestore.FieldValue.serverTimestamp(),
        updatedAt: admin.firestore.FieldValue.serverTimestamp(),
      });
      tx.set(
        walletRef,
        {
          uid: comm.referrerUid,
          availableBalancePaisa: (w.availableBalancePaisa || 0) + comm.commissionAmountPaisa,
          pendingBalancePaisa: Math.max(0, (w.pendingBalancePaisa || 0) - comm.commissionAmountPaisa),
          totalEarnedPaisa: (w.totalEarnedPaisa || 0) + comm.commissionAmountPaisa,
          updatedAt: admin.firestore.FieldValue.serverTimestamp(),
        },
        { merge: true }
      );
    });
  }
});
