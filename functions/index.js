const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { initializeApp, applicationDefault } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");
const { getFirestore } = require("firebase-admin/firestore");

initializeApp({ credential: applicationDefault() });

const BOOTSTRAPPED_ADMIN_EMAIL = "mdriyanrahman420@gmail.com";

function phoneLoginEmail(phone) {
  let digits = String(phone || "").replace(/\D/g, "");
  if (digits.startsWith("880")) {
    // Already international.
  } else if (digits.startsWith("0")) {
    digits = `880${digits.slice(1)}`;
  } else if (digits) {
    digits = `880${digits}`;
  }
  return digits ? `${digits}@skynet.local` : "";
}

exports.resetTeamPassword = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Admin login required.");
  }

  const db = getFirestore();
  const auth = getAuth();
  const callerUid = request.auth.uid;
  const callerEmail = String(request.auth.token.email || "").toLowerCase();
  const { workspaceId, memberId, oldLoginEmail, phone, password } = request.data || {};

  if (!workspaceId || !memberId || !phone || !password) {
    throw new HttpsError("invalid-argument", "Member, phone, and password are required.");
  }
  if (String(password).length < 6) {
    throw new HttpsError("invalid-argument", "Password must contain at least 6 characters.");
  }

  const workspaceSnap = await db.collection("workspaces").doc(workspaceId).get();
  if (!workspaceSnap.exists) {
    throw new HttpsError("not-found", "Workspace not found.");
  }
  const workspace = workspaceSnap.data();
  const isAdmin =
    workspace.ownerUid === callerUid ||
    callerEmail === BOOTSTRAPPED_ADMIN_EMAIL;
  if (!isAdmin) {
    throw new HttpsError("permission-denied", "Only admins may reset team passwords.");
  }

  const memberRef = db.collection("workspaces").doc(workspaceId).collection("team_members").doc(memberId);
  const memberSnap = await memberRef.get();
  if (!memberSnap.exists) {
    throw new HttpsError("not-found", "Team member not found.");
  }

  const loginEmail = phoneLoginEmail(phone);
  if (!loginEmail) {
    throw new HttpsError("invalid-argument", "A valid phone number is required.");
  }

  const previousEmail = String(oldLoginEmail || memberSnap.data().loginEmail || "").toLowerCase();
  let user;
  if (previousEmail) {
    try {
      user = await auth.getUserByEmail(previousEmail);
      await auth.updateUser(user.uid, { email: loginEmail, password: String(password) });
    } catch (error) {
      if (error.code === "auth/user-not-found") {
        user = await auth.createUser({ email: loginEmail, password: String(password) });
      } else {
        throw new HttpsError("failed-precondition", error.message || "Could not update team login.");
      }
    }
  } else {
    try {
      user = await auth.getUserByEmail(loginEmail);
      await auth.updateUser(user.uid, { password: String(password) });
    } catch (error) {
      if (error.code === "auth/user-not-found") {
        user = await auth.createUser({ email: loginEmail, password: String(password) });
      } else {
        throw new HttpsError("failed-precondition", error.message || "Could not update team login.");
      }
    }
  }

  await memberRef.update({
    phone: String(phone).trim().slice(0, 30),
    loginEmail,
    updatedAt: new Date()
  });

  return { success: true, loginEmail };
});
