import { initializeApp } from "https://www.gstatic.com/firebasejs/11.10.0/firebase-app.js";
import {
  getAuth,
  GoogleAuthProvider,
  signInWithPopup,
  signInWithRedirect,
  getRedirectResult,
  onAuthStateChanged,
  signOut,
} from "https://www.gstatic.com/firebasejs/11.10.0/firebase-auth.js";
import {
  getFirestore,
  doc,
  collection,
  query,
  where,
  getDoc,
  getDocs,
  setDoc,
  updateDoc,
  deleteDoc,
  deleteField,
  onSnapshot,
  writeBatch,
  serverTimestamp,
} from "https://www.gstatic.com/firebasejs/11.10.0/firebase-firestore.js";

const DAY = 86400;
const THEME_KEY = "bizim_hikaye_theme_mode_v1";
const TR = "tr-TR";

const FIREBASE_CONFIG = {
  apiKey: "AIzaSyAxXR3ssW9JBRYt6a8IiSPF8H7BWVdIT5A",
  authDomain: "gen-lang-client-0452438675.firebaseapp.com",
  projectId: "gen-lang-client-0452438675",
  storageBucket: "gen-lang-client-0452438675.firebasestorage.app",
};
const FIRESTORE_DATABASE_ID = "ai-studio-android-bizimhik-741fc237-3b0c-429e-86e9-0b66ca367485";

const firebaseApp = initializeApp(FIREBASE_CONFIG);
const auth = getAuth(firebaseApp);
const db = getFirestore(firebaseApp, FIRESTORE_DATABASE_ID);
const googleProvider = new GoogleAuthProvider();
googleProvider.setCustomParameters({ prompt: "select_account" });

const ICON_MAP = {
  spark: "✨",
  sun: "☀️",
  petal: "♥",
  moon: "🌙",
  music: "♪",
  crown: "♛",
  flower: "❀",
  star: "★",
  diamond: "◆",
  ring: "🎁",
  infinity: "∞",
  trophy: "🏆",
};

const NOTE_MOODS = [
  { key: "love", label: "Aşk", emoji: "♥" },
  { key: "miss", label: "Özledim", emoji: "💭" },
  { key: "smile", label: "Gülümse", emoji: "😊" },
  { key: "hug", label: "Sarıl", emoji: "🤗" },
  { key: "kiss", label: "Öpücük", emoji: "😘" },
  { key: "star", label: "İyi ki", emoji: "✨" },
];

const NOTE_DURATIONS = [
  { minutes: 10, label: "10 Dakika", shortLabel: "10 dk" },
  { minutes: 60, label: "1 Saat", shortLabel: "1 saat" },
  { minutes: 360, label: "6 Saat", shortLabel: "6 saat" },
  { minutes: 1440, label: "24 Saat", shortLabel: "24 saat" },
  { minutes: 10080, label: "1 Hafta", shortLabel: "1 hafta" },
  { minutes: 0, label: "Kalıcı", shortLabel: "Kalıcı" },
];

function getMoodInfo(key) {
  return NOTE_MOODS.find((m) => m.key === key) || NOTE_MOODS[0];
}

function defaultStartMillis() {
  const d = new Date();
  d.setDate(d.getDate() - 45);
  d.setHours(20, 0, 0, 0);
  return d.getTime();
}

function defaultLevelsSeed() {
  return [
    { id: "lvl_spark", levelNumber: 1, title: "İlk Kıvılcım", requiredSeconds: 0, subtitle: "Hikayemizin başladığı o büyülü an", loveLetter: "Her güzel hikaye tek bir gülüşle, tek bir bakışla başlar. Bu uygulama seninle geçen her saniyeyi kutlamak ve biriktirdiğimiz anıları sonsuza dek saklamak için hazırlandı.", iconKey: "spark", custom: false, claimed: true, customNote: "" },
    { id: "lvl_day1", levelNumber: 2, title: "İlk Gün", requiredSeconds: 1 * DAY, subtitle: "Birlikte ilk 24 saatimiz", loveLetter: "İlk günümüzün heyecanı hâlâ aklımda. Dünyanın en sıradan anları bile seninle birlikte birden bire özel ve unutulmaz oldu.", iconKey: "sun", custom: false, claimed: true, customNote: "" },
    { id: "lvl_week1", levelNumber: 3, title: "İlk Hafta", requiredSeconds: 7 * DAY, subtitle: "Yedi gün boyunca hep aklımda", loveLetter: "Koskoca bir hafta geçti; ama sanki seni hep tanıyormuşum gibi. Her günüm senin mesajınla, sesinle ve sıcaklığınla güzelleşti.", iconKey: "petal", custom: false, claimed: true, customNote: "" },
    { id: "lvl_month1", levelNumber: 4, title: "İlk Ay", requiredSeconds: 30 * DAY, subtitle: "İlk 30 günlük tatlı alışkanlığım", loveLetter: "Bir ay oldu sevgilim. Bu kısacık sürede bile en sevdiğim alışkanlık, en güzel gülüş sebebi ve en huzurlu limanım olmayı başardın. İyi ki varsın!", iconKey: "moon", custom: false, claimed: false, customNote: "" },
    { id: "lvl_month2", levelNumber: 5, title: "İki Ay", requiredSeconds: 60 * DAY, subtitle: "İkimiz bir arada, ritmimiz aynı", loveLetter: "Altmış gün boyunca birbirimizi daha da yakından tanıdık. Şakalarımız, şarkılarımız ve sadece ikimizin anladığı küçük detaylar büyümeye başladı.", iconKey: "music", custom: false, claimed: false, customNote: "" },
    { id: "lvl_day100", levelNumber: 6, title: "100 Gün", requiredSeconds: 100 * DAY, subtitle: "Üç haneli ilk büyük dönüm noktası", loveLetter: "Tam yüz gün! Binlercesinin en tatlı provası. Bugüne kadar biriktirdiğimiz her fotoğraf, her kahkaha ve her sarılma kalbimin en özel yerinde.", iconKey: "crown", custom: false, claimed: false, customNote: "" },
    { id: "lvl_half_year", levelNumber: 7, title: "Yarım Yıl", requiredSeconds: 180 * DAY, subtitle: "Altı ay, iki mevsim, tek kalp", loveLetter: "Mevsimler değişti ama gözlerindeki ışık hiç değişmedi. Altı aydır en yakın arkadaşım, sırdaşım ve en güzel sevdam olduğun için teşekkür ederim.", iconKey: "flower", custom: false, claimed: false, customNote: "" },
    { id: "lvl_year1", levelNumber: 8, title: "İlk Yıldönümü", requiredSeconds: 365 * DAY, subtitle: "Dört mevsim boyunca el ele", loveLetter: "Bir tam yıl devirdik! İlk baharımız, yazımız, sonbaharımız ve kışımız seninle geçti. Her mevsimde en sevdiğim manzara hep senin gülüşündü.", iconKey: "star", custom: false, claimed: false, customNote: "" },
    { id: "lvl_day500", levelNumber: 9, title: "500 Gün", requiredSeconds: 500 * DAY, subtitle: "Beş yüz günün altın hatırası", loveLetter: "Beş yüz gündür her sabahıma anlam katan o güzel insanla aynı hikayeyi yazıyorum. Nice beş yüzlere, el ele ve hep gülümseyerek.", iconKey: "diamond", custom: false, claimed: false, customNote: "" },
    { id: "lvl_year2", levelNumber: 10, title: "İkinci Yıl", requiredSeconds: 730 * DAY, subtitle: "İki yılın sıcaklığı ve güveni", loveLetter: "İki yıl önce başlayan o kıvılcım artık koskoca bir yuva gibi sıcak. Seninle büyümek, gülmek ve geleceğe bakmak dünyanın en güzel duygusu.", iconKey: "ring", custom: false, claimed: false, customNote: "" },
    { id: "lvl_day1000", levelNumber: 11, title: "1000 Gün", requiredSeconds: 1000 * DAY, subtitle: "Dört haneli efsanevi yolculuk", loveLetter: "Bin günü geride bıraktık! Yüz binlerce mesaj, sayısız anı ve hâlâ ilk günkü gibi çarpan iki kalp. İyi ki benim hikayem sensin.", iconKey: "infinity", custom: false, claimed: false, customNote: "" },
    { id: "lvl_year5", levelNumber: 12, title: "Sonsuzluk", requiredSeconds: 1825 * DAY, subtitle: "Beş yıl ve ömürlük bir söz", loveLetter: "Beş yılın ardından geriye dönüp baktığımda gördüğüm tek şey sevgi, emek ve huzur. Bundan sonraki tüm seviyelerimiz sonsuzluğa açılsın.", iconKey: "trophy", custom: false, claimed: false, customNote: "" },
  ];
}

function generateCoupleCode() {
  const alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  const bytes = new Uint8Array(6);
  crypto.getRandomValues(bytes);
  let code = "";
  for (let i = 0; i < 6; i++) code += alphabet[bytes[i] % alphabet.length];
  return code;
}

function randomDocId(prefix) {
  const bytes = new Uint8Array(8);
  crypto.getRandomValues(bytes);
  return `${prefix}_${Array.from(bytes, (b) => b.toString(16).padStart(2, "0")).join("")}`;
}

// Safe DOM builder
function el(tag, attrs = {}, children = []) {
  const node = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs)) {
    if (v === null || v === undefined || v === false) continue;
    if (k === "class") node.className = v;
    else if (k === "text") node.textContent = v;
    else if (k.startsWith("on") && typeof v === "function") node.addEventListener(k.slice(2).toLowerCase(), v);
    else node.setAttribute(k, String(v));
  }
  const list = Array.isArray(children) ? children : [children];
  for (const child of list) {
    if (child === null || child === undefined || child === false) continue;
    node.appendChild(typeof child === "string" || typeof child === "number" ? document.createTextNode(String(child)) : child);
  }
  return node;
}

async function decodeImageSource(file) {
  if (typeof createImageBitmap === "function") {
    try {
      const bmp = await createImageBitmap(file, { imageOrientation: "from-image" });
      return { source: bmp, width: bmp.width, height: bmp.height, cleanup: () => bmp.close && bmp.close() };
    } catch (_) {
      try {
        const bmp = await createImageBitmap(file);
        return { source: bmp, width: bmp.width, height: bmp.height, cleanup: () => bmp.close && bmp.close() };
      } catch (_) { /* fall back to Image + objectURL */ }
    }
  }
  const objectUrl = URL.createObjectURL(file);
  try {
    const img = await new Promise((resolve, reject) => {
      const elImg = new Image();
      elImg.onload = () => resolve(elImg);
      elImg.onerror = () => reject(new Error("Bu görsel biçimi (ör. HEIC/AVIF) tarayıcıda açılamadı"));
      elImg.src = objectUrl;
    });
    return {
      source: img,
      width: img.naturalWidth || img.width,
      height: img.naturalHeight || img.height,
      cleanup: () => URL.revokeObjectURL(objectUrl),
    };
  } catch (err) {
    URL.revokeObjectURL(objectUrl);
    throw err;
  }
}

async function compressImageToLimit(file, startMaxDim = 920, startQuality = 0.76, maxChars = 600000) {
  const decoded = await decodeImageSource(file);
  try {
    let maxDim = startMaxDim;
    let quality = startQuality;
    let best = "";
    for (let attempt = 0; attempt < 12; attempt++) {
      const scale = Math.min(1, maxDim / Math.max(1, decoded.width, decoded.height));
      const w = Math.max(1, Math.round(decoded.width * scale));
      const h = Math.max(1, Math.round(decoded.height * scale));
      const canvas = document.createElement("canvas");
      canvas.width = w;
      canvas.height = h;
      const ctx = canvas.getContext("2d");
      ctx.fillStyle = "#FFFFFF";
      ctx.fillRect(0, 0, w, h);
      ctx.drawImage(decoded.source, 0, 0, w, h);
      best = canvas.toDataURL("image/jpeg", quality);
      if (best && best.length <= maxChars) {
        return best;
      }
      if (quality > 0.44) {
        quality = Math.max(0.36, quality - 0.1);
      } else {
        maxDim = Math.max(320, Math.round(maxDim * 0.78));
      }
    }
    if (best && best.length <= maxChars) return best;
    throw new Error("Fotoğraf boyutu küçültülemedi");
  } finally {
    decoded.cleanup();
  }
}

function loadThemeMode() {
  try {
    const saved = localStorage.getItem(THEME_KEY);
    if (saved === "light" || saved === "dark" || saved === "system") return saved;
  } catch (_) { /* ignore */ }
  return "system";
}

function saveThemeMode(mode) {
  try { localStorage.setItem(THEME_KEY, mode); } catch (_) { /* ignore */ }
}

const state = {
  authReady: false,
  authLoading: false,
  authError: null,
  user: null,
  coupleId: "",
  memberUids: [],
  isJoining: false,
  syncError: null,
  tab: "home",
  showSettings: false,
  levelFilter: "all",
  noteFilter: "all",
  albumFilter: "__ALL__",
  albumVisibleCount: 20,
  themeMode: loadThemeMode(),
  settings: {
    partnerOne: "Sen",
    partnerTwo: "Ben",
    motto: "Seni çok seviyorum sevgilim",
    startMillis: defaultStartMillis(),
    hasCustomizedDate: false,
  },
  levels: [],
  memories: [],
  notes: [],
  noteReplies: [],
  openReplyNoteIds: {},
  coverDataUrl: null,
  pendingLevelId: null,
};

const ALBUM_PAGE_SIZE = 20;
const deletingExpiredNoteIds = new Set();
let lastExpiredSweepAt = 0;

async function sweepExpiredNotes(nowMs = Date.now(), force = false) {
  if (!state.user || !state.coupleId) return;
  if (!force && lastExpiredSweepAt !== 0 && nowMs - lastExpiredSweepAt < 15000) return;
  lastExpiredSweepAt = nowMs;

  const expired = state.notes.filter((note) =>
    !isNotePermanent(note) &&
    note.expiresAtMillis > 0 &&
    nowMs >= note.expiresAtMillis + 2000 &&
    !deletingExpiredNoteIds.has(note.id)
  );
  for (const note of expired) {
    deletingExpiredNoteIds.add(note.id);
    (async () => {
      try {
        const matchingReplies = state.noteReplies.filter((r) => r.noteId === note.id);
        if (matchingReplies.length > 0) {
          const batch = writeBatch(db);
          matchingReplies.forEach((r) => {
            batch.delete(doc(db, "couples", state.coupleId, "noteReplies", r.id));
          });
          batch.delete(doc(db, "couples", state.coupleId, "notes", note.id));
          await batch.commit();
        } else {
          await deleteDoc(doc(db, "couples", state.coupleId, "notes", note.id));
        }
      } catch (err) {
        deletingExpiredNoteIds.delete(note.id);
        console.warn("Expired note cleanup skipped:", err);
      }
    })();
  }
}

let unsubUser = null;
let unsubCouple = null;
let unsubLevels = null;
let unsubMemories = null;
let unsubNotes = null;
let unsubNoteReplies = null;
let activeCoupleListenerId = "";
let lastBackfilledKey = "";
const sessionStartedAtMillis = Date.now();
const seenNoteIds = new Set();
const seenReplyIds = new Set();
const NOTIF_SEEN_KEY = "bizim_hikaye_notified_ids_v1";

function loadNotifiedSet() {
  try {
    const raw = localStorage.getItem(NOTIF_SEEN_KEY);
    const arr = raw ? JSON.parse(raw) : [];
    return new Set(Array.isArray(arr) ? arr : []);
  } catch (_) {
    return new Set();
  }
}

function saveNotifiedSet(set) {
  try {
    const trimmed = Array.from(set).slice(-300);
    localStorage.setItem(NOTIF_SEEN_KEY, JSON.stringify(trimmed));
  } catch (_) { /* ignore */ }
}

const persistedNotifiedIds = loadNotifiedSet();

function markNotified(id) {
  persistedNotifiedIds.add(id);
  saveNotifiedSet(persistedNotifiedIds);
}

function canUseNotifications() {
  return typeof window !== "undefined" && "Notification" in window;
}

async function requestWebNotifications() {
  if (!canUseNotifications()) {
    showToast("Bu tarayıcı bildirimleri desteklemiyor");
    return;
  }
  try {
    const res = await Notification.requestPermission();
    if (res === "granted") {
      showToast("Not bildirimleri açıldı!");
    } else if (res === "denied") {
      showToast("Bildirim izni engellendi. Tarayıcı ayarlarından açabilirsin.");
    }
    render();
  } catch (_) {
    showToast("Bildirim izni alınamadı");
  }
}

function fireBrowserNotification(keyId, title, body) {
  if (persistedNotifiedIds.has(keyId)) return;
  markNotified(keyId);
  if (!canUseNotifications() || Notification.permission !== "granted") return;

  const opts = {
    body,
    icon: "./assets/icon-192.png",
    badge: "./assets/icon-192.png",
    tag: keyId,
    renotify: false,
  };
  if (navigator.serviceWorker && navigator.serviceWorker.ready) {
    navigator.serviceWorker.ready
      .then((reg) => reg.showNotification(title, opts))
      .catch(() => {
        try { new Notification(title, opts); } catch (_) { /* ignore */ }
      });
  } else {
    try { new Notification(title, opts); } catch (_) { /* ignore */ }
  }
}

function clearCoupleListeners() {
  if (unsubCouple) { unsubCouple(); unsubCouple = null; }
  if (unsubLevels) { unsubLevels(); unsubLevels = null; }
  if (unsubMemories) { unsubMemories(); unsubMemories = null; }
  if (unsubNotes) { unsubNotes(); unsubNotes = null; }
  if (unsubNoteReplies) { unsubNoteReplies(); unsubNoteReplies = null; }
  activeCoupleListenerId = "";
}

function clearAllListeners() {
  if (unsubUser) { unsubUser(); unsubUser = null; }
  clearCoupleListeners();
  lastBackfilledKey = "";
}

function applyTheme() {
  const prefersDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
  const isDark = state.themeMode === "dark" || (state.themeMode === "system" && prefersDark);
  document.documentElement.setAttribute("data-theme", isDark ? "dark" : "light");
  const themeMeta = document.querySelector('meta[name="theme-color"]');
  if (themeMeta) themeMeta.setAttribute("content", isDark ? "#1A1113" : "#822841");
}

function mapAuthError(err) {
  const code = err && err.code ? err.code : "";
  if (code === "auth/unauthorized-domain") {
    return `Bu alan adı (${window.location.hostname}) Firebase Yetkili Alan Adları listesinde ekli değil. Firebase Console → Authentication → Settings → Authorized domains bölümüne ekleyin.`;
  }
  if (code === "auth/popup-closed-by-user" || code === "auth/cancelled-popup-request") {
    return "Giriş penceresi kapatıldı.";
  }
  if (code === "auth/network-request-failed") {
    return "İnternet bağlantısı kurulamadı. Lütfen tekrar deneyin.";
  }
  return (err && err.message) || "Google ile giriş yapılamadı.";
}

async function handleGoogleSignIn() {
  state.authError = null;
  state.authLoading = true;
  render();
  try {
    await signInWithPopup(auth, googleProvider);
  } catch (err) {
    if (err && (err.code === "auth/popup-blocked" || err.code === "auth/operation-not-supported-in-this-environment")) {
      try {
        await signInWithRedirect(auth, googleProvider);
        return;
      } catch (redirErr) {
        state.authError = mapAuthError(redirErr);
      }
    } else {
      state.authError = mapAuthError(err);
    }
  } finally {
    state.authLoading = false;
    render();
  }
}

async function handleSignOut() {
  clearAllListeners();
  try {
    await signOut(auth);
  } catch (_) {
    showToast("Çıkış yapılamadı");
  }
}

async function ensureUserAndCouple(user) {
  const uid = user.uid;
  const displayName = (user.displayName || (user.email ? user.email.split("@")[0] : "") || "Sevgilim").slice(0, 60);
  const userRef = doc(db, "users", uid);
  const userSnap = await getDoc(userRef);

  if (userSnap.exists()) {
    const existingCoupleId = userSnap.data().coupleId;
    if (existingCoupleId && typeof existingCoupleId === "string" && existingCoupleId.length > 0) {
      return existingCoupleId;
    }
  }

  let newCode = generateCoupleCode();
  for (let i = 0; i < 6; i++) {
    try {
      const check = await getDoc(doc(db, "couples", newCode));
      if (!check.exists()) break;
    } catch (_) {
      break;
    }
    newCode = generateCoupleCode();
  }

  const members = [uid];
  const coupleRef = doc(db, "couples", newCode);
  await setDoc(coupleRef, {
    ownerId: uid,
    memberUids: members,
    partnerOne: "Sen",
    partnerTwo: "Ben",
    motto: "Seni çok seviyorum sevgilim",
    startEpochMillis: defaultStartMillis(),
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });

  const batch = writeBatch(db);

  for (const lvl of defaultLevelsSeed()) {
    const lvlRef = doc(db, "couples", newCode, "levels", lvl.id);
    batch.set(lvlRef, {
      memberUids: members,
      levelNumber: lvl.levelNumber,
      title: lvl.title,
      requiredSeconds: lvl.requiredSeconds,
      subtitle: lvl.subtitle,
      loveLetter: lvl.loveLetter,
      iconKey: lvl.iconKey,
      custom: lvl.custom,
      claimed: lvl.claimed,
      customNote: lvl.customNote,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
  }

  if (userSnap.exists()) {
    batch.update(userRef, {
      displayName,
      coupleId: newCode,
      updatedAt: serverTimestamp(),
    });
  } else {
    batch.set(userRef, {
      userId: uid,
      displayName,
      coupleId: newCode,
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
  }

  await batch.commit();
  return newCode;
}

async function backfillMemberUids(coupleId, targetMemberUids) {
  if (!state.user || targetMemberUids.length < 2) return;
  const uid = state.user.uid;
  try {
    const [lvlSnap, memSnap, noteSnap, replySnap] = await Promise.all([
      getDocs(query(collection(db, "couples", coupleId, "levels"), where("memberUids", "array-contains", uid))),
      getDocs(query(collection(db, "couples", coupleId, "memories"), where("memberUids", "array-contains", uid))),
      getDocs(query(collection(db, "couples", coupleId, "notes"), where("memberUids", "array-contains", uid))),
      getDocs(query(collection(db, "couples", coupleId, "noteReplies"), where("memberUids", "array-contains", uid))),
    ]);

    const sortedTarget = [...targetMemberUids].sort().join(",");
    const pendingRefs = [];
    lvlSnap.forEach((d) => {
      const curr = Array.isArray(d.data().memberUids) ? [...d.data().memberUids].sort().join(",") : "";
      if (curr !== sortedTarget) pendingRefs.push(d.ref);
    });
    memSnap.forEach((d) => {
      const curr = Array.isArray(d.data().memberUids) ? [...d.data().memberUids].sort().join(",") : "";
      if (curr !== sortedTarget) pendingRefs.push(d.ref);
    });
    noteSnap.forEach((d) => {
      const curr = Array.isArray(d.data().memberUids) ? [...d.data().memberUids].sort().join(",") : "";
      if (curr !== sortedTarget) pendingRefs.push(d.ref);
    });
    replySnap.forEach((d) => {
      const curr = Array.isArray(d.data().memberUids) ? [...d.data().memberUids].sort().join(",") : "";
      if (curr !== sortedTarget) pendingRefs.push(d.ref);
    });

    for (let i = 0; i < pendingRefs.length; i += 400) {
      const batch = writeBatch(db);
      for (const ref of pendingRefs.slice(i, i + 400)) {
        batch.update(ref, { memberUids: targetMemberUids, updatedAt: serverTimestamp() });
      }
      await batch.commit();
    }
  } catch (err) {
    console.warn("Backfill skipped:", err);
  }
}

async function joinCoupleByCode(rawCode) {
  if (!state.user) return;
  const code = String(rawCode || "").trim().toUpperCase().replace(/\s+/g, "");
  if (code.length < 4 || !/^[A-Z0-9_-]+$/.test(code)) {
    showToast("Geçerli bir eşleşme kodu girin");
    return;
  }
  if (code === state.coupleId.toUpperCase()) {
    showToast("Zaten bu ortak alandasınız");
    return;
  }

  state.isJoining = true;
  state.syncError = null;
  render();

  let step = "okuma";
  try {
    const uid = state.user.uid;
    const displayName = (state.user.displayName || (state.user.email ? state.user.email.split("@")[0] : "") || "Sevgilim").slice(0, 60);
    const coupleRef = doc(db, "couples", code);
    const snap = await getDoc(coupleRef);
    if (!snap.exists()) {
      showToast("Bu kodla bir hikaye alanı bulunamadı. Kodu kontrol edin.");
      return;
    }
    const existingMembers = Array.isArray(snap.data().memberUids) ? snap.data().memberUids : [];
    if (!existingMembers.includes(uid)) {
      if (existingMembers.length >= 2) {
        showToast("Bu ortak alan zaten 2 kişi ile dolu");
        return;
      }
      step = "eşleşme";
      const nextMembers = [...existingMembers, uid];
      await updateDoc(coupleRef, {
        memberUids: nextMembers,
        updatedAt: serverTimestamp(),
      });
    }
    step = "profil";
    const userRef = doc(db, "users", uid);
    const userSnap = await getDoc(userRef);
    if (userSnap.exists()) {
      await updateDoc(userRef, {
        coupleId: code,
        updatedAt: serverTimestamp(),
      });
    } else {
      await setDoc(userRef, {
        userId: uid,
        displayName,
        coupleId: code,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    }
    showToast("Eşleşme tamamlandı! Ortak hikayeniz senkronize ediliyor.");
  } catch (err) {
    console.error("Join failed at step:", step, err);
    if (err && err.code === "permission-denied") {
      state.syncError = `Erişim reddedildi (${step}). Kod zaten 2 kişiyle eşleşmiş veya hatalı olabilir.`;
      showToast("Bu koda erişim izni yok (kod dolu veya hatalı olabilir)");
    } else {
      state.syncError = (err && err.message) || "Kod ile bağlanılamadı";
      showToast("Kod ile bağlanılamadı");
    }
  } finally {
    state.isJoining = false;
    render();
  }
}

function attachCoupleListeners(coupleId, uid) {
  if (activeCoupleListenerId === coupleId) return;
  clearCoupleListeners();
  activeCoupleListenerId = coupleId;
  state.coupleId = coupleId;
  state.syncError = null;

  unsubCouple = onSnapshot(
    doc(db, "couples", coupleId),
    (snap) => {
      if (!snap.exists()) return;
      const d = snap.data();
      state.memberUids = Array.isArray(d.memberUids) ? d.memberUids : [uid];
      state.settings = {
        partnerOne: d.partnerOne || "Sen",
        partnerTwo: d.partnerTwo || "Ben",
        motto: d.motto || "Seni çok seviyorum sevgilim",
        startMillis: Number(d.startEpochMillis) || defaultStartMillis(),
        hasCustomizedDate: Boolean(d.motto),
      };
      state.coverDataUrl = d.coverPhotoDataUrl || null;
      state.syncError = null;

      if (state.memberUids.length >= 2) {
        const key = `${coupleId}:${[...state.memberUids].sort().join(",")}`;
        if (key !== lastBackfilledKey) {
          lastBackfilledKey = key;
          backfillMemberUids(coupleId, state.memberUids);
        }
      }
      render();
    },
    (err) => {
      console.warn("Couple snapshot error:", err);
      state.syncError = err.message || "Bağlantı hatası";
      render();
    }
  );

  const lvlQuery = query(collection(db, "couples", coupleId, "levels"), where("memberUids", "array-contains", uid));
  unsubLevels = onSnapshot(
    lvlQuery,
    (snap) => {
      const items = [];
      snap.forEach((docSnap) => {
        const d = docSnap.data();
        items.push({
          id: docSnap.id,
          levelNumber: Number(d.levelNumber) || 1,
          title: d.title || "",
          requiredSeconds: Number(d.requiredSeconds) || 0,
          subtitle: d.subtitle || "",
          loveLetter: d.loveLetter || "",
          iconKey: d.iconKey || "spark",
          isCustom: Boolean(d.custom),
          isClaimed: Boolean(d.claimed),
          customNote: d.customNote || "",
        });
      });
      state.levels = items;
      render();
    },
    (err) => {
      console.warn("Levels snapshot error:", err);
      state.syncError = err.message || "Seviyeler yüklenemedi";
      render();
    }
  );

  const memQuery = query(collection(db, "couples", coupleId, "memories"), where("memberUids", "array-contains", uid));
  unsubMemories = onSnapshot(
    memQuery,
    (snap) => {
      const items = [];
      snap.forEach((docSnap) => {
        const d = docSnap.data();
        items.push({
          id: docSnap.id,
          dataUrl: d.photoDataUrl || "",
          caption: d.caption || "",
          location: d.location || "",
          dateMillis: Number(d.dateEpochMillis) || Date.now(),
          levelId: d.levelId || null,
          isFavorite: Boolean(d.favorite),
        });
      });
      items.sort((a, b) => b.dateMillis - a.dateMillis);
      state.memories = items;
      render();
    },
    (err) => {
      console.warn("Memories snapshot error:", err);
      state.syncError = err.message || "Albüm yüklenemedi";
      render();
    }
  );

  const notesQuery = query(collection(db, "couples", coupleId, "notes"), where("memberUids", "array-contains", uid));
  unsubNotes = onSnapshot(
    notesQuery,
    (snap) => {
      const items = [];
      snap.forEach((docSnap) => {
        const d = docSnap.data();
        const createdAtMillis = d.createdAt && typeof d.createdAt.toMillis === "function"
          ? d.createdAt.toMillis()
          : Date.now();
        items.push({
          id: docSnap.id,
          authorId: d.authorId || "",
          authorName: d.authorName || "Sevgilim",
          message: d.message || "",
          mood: d.mood || "love",
          durationMinutes: Number(d.durationMinutes) || 0,
          expiresAtMillis: Number(d.expiresAtMillis) || 0,
          pinned: Boolean(d.pinned),
          createdAtMillis,
        });
      });
      items.sort((a, b) => {
        if (a.pinned !== b.pinned) return a.pinned ? -1 : 1;
        return b.createdAtMillis - a.createdAtMillis;
      });
      const nowMs = Date.now();
      items.forEach((note) => {
        if (!seenNoteIds.has(note.id)) {
          seenNoteIds.add(note.id);
          const isFresh = note.createdAtMillis >= sessionStartedAtMillis - 10000;
          if (note.authorId !== uid && !isNoteExpired(note, nowMs) && isFresh && !persistedNotifiedIds.has(`note_${note.id}`)) {
            const mood = getMoodInfo(note.mood);
            fireBrowserNotification(
              `note_${note.id}`,
              `${mood.emoji} ${note.authorName || "Sevgilin"} yeni bir not bıraktı`,
              note.message
            );
            showToast(`${mood.emoji} ${note.authorName || "Sevgilin"} yeni bir not bıraktı!`);
          } else {
            markNotified(`note_${note.id}`);
          }
        }
      });
      state.notes = items;
      sweepExpiredNotes(nowMs, true);
      render();
    },
    (err) => {
      console.warn("Notes snapshot error:", err);
      state.syncError = err.message || "Notlar yüklenemedi";
      render();
    }
  );

  const repliesQuery = query(collection(db, "couples", coupleId, "noteReplies"), where("memberUids", "array-contains", uid));
  unsubNoteReplies = onSnapshot(
    repliesQuery,
    (snap) => {
      const items = [];
      snap.forEach((docSnap) => {
        const d = docSnap.data();
        const createdAtMillis = d.createdAt && typeof d.createdAt.toMillis === "function"
          ? d.createdAt.toMillis()
          : Date.now();
        items.push({
          id: docSnap.id,
          noteId: d.noteId || "",
          authorId: d.authorId || "",
          authorName: d.authorName || "Sevgilim",
          message: d.message || "",
          createdAtMillis,
        });
      });
      items.sort((a, b) => a.createdAtMillis - b.createdAtMillis);
      items.forEach((reply) => {
        if (!seenReplyIds.has(reply.id)) {
          seenReplyIds.add(reply.id);
          const isFresh = reply.createdAtMillis >= sessionStartedAtMillis - 10000;
          if (reply.authorId !== uid && isFresh && !persistedNotifiedIds.has(`rep_${reply.id}`)) {
            fireBrowserNotification(
              `rep_${reply.id}`,
              `💌 ${reply.authorName || "Sevgilin"} notuna cevap yazdı`,
              reply.message
            );
            showToast(`💌 ${reply.authorName || "Sevgilin"} notuna cevap yazdı!`);
          } else {
            markNotified(`rep_${reply.id}`);
          }
        }
      });
      state.noteReplies = items;
      render();
    },
    (err) => {
      console.warn("Note replies snapshot error:", err);
    }
  );
}

function startUserSession(user) {
  clearAllListeners();
  seenNoteIds.clear();
  seenReplyIds.clear();
  state.user = user;
  state.coupleId = "";
  state.levels = [];
  state.memories = [];
  state.notes = [];
  state.noteReplies = [];
  state.openReplyNoteIds = {};
  state.coverDataUrl = null;
  state.syncError = null;
  render();

  ensureUserAndCouple(user).catch((err) => {
    console.warn("ensureUserAndCouple error:", err);
    state.syncError = err.message || "Ortak alan hazırlanamadı";
    render();
  });

  unsubUser = onSnapshot(
    doc(db, "users", user.uid),
    (snap) => {
      if (!snap.exists()) return;
      const coupleId = snap.data().coupleId;
      if (coupleId && typeof coupleId === "string") {
        attachCoupleListeners(coupleId, user.uid);
      }
    },
    (err) => {
      console.warn("User snapshot error:", err);
      state.syncError = err.message || "Hesap okunamadı";
      render();
    }
  );
}

// Time calculations
function calculateElapsed(startMs, nowMs) {
  const diff = nowMs - startMs;
  const isFuture = diff < 0;
  const absSec = Math.floor(Math.abs(diff) / 1000);
  const start = new Date(isFuture ? nowMs : startMs);
  const end = new Date(isFuture ? startMs : nowMs);

  let years = end.getFullYear() - start.getFullYear();
  let months = end.getMonth() - start.getMonth();
  let days = end.getDate() - start.getDate();
  let hours = end.getHours() - start.getHours();
  let minutes = end.getMinutes() - start.getMinutes();
  let seconds = end.getSeconds() - start.getSeconds();

  if (seconds < 0) { seconds += 60; minutes -= 1; }
  if (minutes < 0) { minutes += 60; hours -= 1; }
  if (hours < 0) { hours += 24; days -= 1; }
  if (days < 0) {
    const prevMonthDays = new Date(end.getFullYear(), end.getMonth(), 0).getDate();
    days += prevMonthDays;
    months -= 1;
  }
  if (months < 0) { months += 12; years -= 1; }

  const totalDays = Math.floor(absSec / DAY);
  const totalHours = Math.floor(absSec / 3600);
  const totalWeeks = Math.floor(totalDays / 7);

  return {
    years: Math.max(0, years),
    months: Math.max(0, months),
    days: Math.max(0, days),
    hours: Math.max(0, hours),
    minutes: Math.max(0, minutes),
    seconds: Math.max(0, seconds),
    totalDays,
    totalHours,
    totalWeeks,
    isFuture,
  };
}

function daysToNextAnniversary(startMs, nowMs) {
  const s = new Date(startMs);
  const n = new Date(nowMs);
  let next = new Date(n.getFullYear(), s.getMonth(), s.getDate(), 0, 0, 0, 0);
  if (next.getTime() <= nowMs) next.setFullYear(n.getFullYear() + 1);
  return Math.max(0, Math.floor((next.getTime() - nowMs) / (DAY * 1000)));
}

function evaluateLevels(nowMs) {
  const elapsedSec = Math.max(0, Math.floor((nowMs - state.settings.startMillis) / 1000));
  const counts = {};
  for (const m of state.memories) {
    if (m.levelId) counts[m.levelId] = (counts[m.levelId] || 0) + 1;
  }
  const sorted = [...state.levels].sort((a, b) => a.requiredSeconds - b.requiredSeconds);
  return sorted.map((lvl, idx) => {
    const reached = elapsedSec >= lvl.requiredSeconds;
    const prev = idx === 0 ? 0 : sorted[idx - 1].requiredSeconds;
    const progress = reached ? 1 : lvl.requiredSeconds <= 0 ? 1 : Math.min(1, Math.max(0, (elapsedSec - prev) / Math.max(1, lvl.requiredSeconds - prev)));
    const status = reached ? (lvl.isClaimed ? "unlocked" : "ready") : "locked";
    return {
      level: { ...lvl, levelNumber: idx + 1 },
      status,
      progress,
      remainingSeconds: Math.max(0, lvl.requiredSeconds - elapsedSec),
      unlockMillis: state.settings.startMillis + lvl.requiredSeconds * 1000,
      photoCount: counts[lvl.id] || 0,
    };
  });
}

function fmtDate(ms, short = false) {
  return new Date(ms).toLocaleDateString(TR, { day: "numeric", month: short ? "short" : "long", year: "numeric" });
}

function fmtDurationLabel(sec) {
  const d = Math.floor(sec / DAY);
  if (d === 0) return "Başlangıç";
  if (d === 1) return "1. Gün";
  if (d === 7) return "1. Hafta";
  if (d === 30) return "1. Ay";
  if (d === 60) return "2. Ay";
  if (d === 180) return "6. Ay";
  if (d === 365) return "1. Yıl";
  if (d === 730) return "2. Yıl";
  if (d === 1825) return "5. Yıl";
  return `${d}. Gün`;
}

function fmtRemaining(sec) {
  if (sec <= 0) return "Açılmaya hazır";
  const d = Math.floor(sec / DAY);
  const h = Math.floor((sec % DAY) / 3600);
  const m = Math.floor((sec % 3600) / 60);
  const s = sec % 60;
  if (d > 0) return `${d}g ${h}s ${m}d kaldı`;
  if (h > 0) return `${h}s ${m}d ${s}sn kaldı`;
  if (m > 0) return `${m}d ${s}sn kaldı`;
  return `${s}sn kaldı`;
}

function fmtNum(n) { return n.toLocaleString(TR); }

function toDateInputValue(ms) {
  const d = new Date(ms);
  const pad = (n) => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}

function toTimeInputValue(ms) {
  const d = new Date(ms);
  const pad = (n) => String(n).padStart(2, "0");
  return `${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

let toastTimer = null;
function showToast(msg) {
  const t = document.getElementById("toast");
  t.textContent = msg;
  t.classList.remove("hidden");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => t.classList.add("hidden"), 2800);
}

// Cloud write helpers
async function toggleFavoriteCloud(mem) {
  if (!state.coupleId) return;
  try {
    await updateDoc(doc(db, "couples", state.coupleId, "memories", mem.id), {
      favorite: !mem.isFavorite,
      updatedAt: serverTimestamp(),
    });
  } catch (_) {
    showToast("Favori güncellenemedi");
  }
}

function createPolaroid(mem, levelLabel, idx, onOpen) {
  const tilt = idx % 2 === 0 ? "tilt-l" : "tilt-r";
  const meta = mem.location ? `${fmtDate(mem.dateMillis, true)} · ${mem.location}` : fmtDate(mem.dateMillis, true);
  return el("article", { class: `polaroid ${tilt}`, onClick: () => onOpen(mem) }, [
    el("div", { class: "polaroid-photo" }, [
      el("img", { src: mem.dataUrl, alt: mem.caption || "Anı fotoğrafı" }),
      levelLabel ? el("span", { class: "polaroid-level", text: levelLabel }) : null,
      el("button", {
        type: "button",
        class: `polaroid-fav ${mem.isFavorite ? "active" : ""}`,
        "aria-label": mem.isFavorite ? "Favorilerden çıkar" : "Favorilere ekle",
        onClick: (e) => {
          e.stopPropagation();
          toggleFavoriteCloud(mem);
        },
      }, el("span", { text: mem.isFavorite ? "♥" : "♡" })),
    ]),
    el("p", { class: "polaroid-caption", text: mem.caption || "Güzel bir anımız" }),
    el("p", { class: "polaroid-meta", text: meta }),
  ]);
}

function renderAuthScreen(main) {
  document.getElementById("bottom-nav").classList.add("hidden");
  document.querySelectorAll(".fab").forEach((f) => f.remove());
  main.innerHTML = "";
  main.appendChild(el("div", { class: "auth-screen" }, [
    el("img", { class: "auth-bg", src: "./assets/img_couple_hero.jpg", alt: "Bizim Hikaye" }),
    el("div", { class: "auth-scrim" }),
    el("div", { class: "auth-inner" }, [
      el("div", { class: "auth-heart", text: "♥" }),
      el("h1", { class: "auth-title", text: "Bizim Hikaye" }),
      el("p", { class: "auth-sub", text: "Seni çok seviyorum sevgilim" }),
      el("div", { class: "auth-card" }, [
        el("p", { text: "Birlikte kullanmak için Google hesabınızla giriş yapın. İkinizin yaptığı tüm değişiklikler, seviyeler ve fotoğraflar Android ve iPhone'da anında senkronize olur." }),
        state.authError ? el("p", { class: "auth-error", text: state.authError }) : null,
        el("button", {
          type: "button",
          class: "btn-gold",
          disabled: state.authLoading ? "disabled" : null,
          text: state.authLoading ? "Giriş yapılıyor..." : "✨ Google ile Giriş Yap",
          onClick: handleGoogleSignIn,
        }),
      ]),
    ]),
  ]));
}

function render() {
  const main = document.getElementById("main-content");
  if (!state.authReady) {
    document.getElementById("bottom-nav").classList.add("hidden");
    main.innerHTML = "";
    main.appendChild(el("div", { class: "card", style: "margin-top:40vh;text-align:center" }, [
      el("p", { style: "margin:0;color:var(--text-muted)", text: "Hikayeniz yükleniyor..." }),
    ]));
    return;
  }

  if (!state.user) {
    renderAuthScreen(main);
    return;
  }

  const now = Date.now();
  const evaluated = evaluateLevels(now);
  const elapsed = calculateElapsed(state.settings.startMillis, now);
  const readyLevels = evaluated.filter((l) => l.status === "ready");
  const unlockedCount = evaluated.filter((l) => l.status === "unlocked").length;
  const current = [...evaluated].filter((l) => l.status !== "locked").pop() || evaluated[0];
  const nextLocked = evaluated.find((l) => l.status === "locked") || null;

  const badge = document.getElementById("nav-ready-badge");
  if (readyLevels.length > 0) {
    badge.textContent = String(readyLevels.length);
    badge.classList.remove("hidden");
  } else {
    badge.classList.add("hidden");
  }

  const activeNotes = getActiveNotes(now);
  const partnerActiveCount = activeNotes.filter((n) => n.authorId !== state.user.uid).length;
  const notesBadge = document.getElementById("nav-notes-badge");
  if (notesBadge) {
    if (partnerActiveCount > 0) {
      notesBadge.textContent = String(partnerActiveCount);
      notesBadge.classList.remove("hidden");
    } else {
      notesBadge.classList.add("hidden");
    }
  }

  const bottomNav = document.getElementById("bottom-nav");
  bottomNav.classList.toggle("hidden", state.showSettings);
  document.querySelectorAll(".nav-item").forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.tab === state.tab);
  });

  main.innerHTML = "";
  document.querySelectorAll(".fab").forEach((f) => f.remove());

  if (state.showSettings) {
    renderSettings(main, elapsed, unlockedCount, evaluated.length);
    return;
  }

  if (state.tab === "home") {
    renderHome(main, elapsed, evaluated, current, nextLocked, readyLevels, unlockedCount);
  } else if (state.tab === "levels") {
    renderLevels(main, evaluated);
  } else if (state.tab === "notes") {
    renderNotes(main, activeNotes, now);
  } else {
    renderAlbum(main, evaluated);
  }
}

function renderHome(root, elapsed, evaluated, current, nextLocked, readyLevels, unlockedCount) {
  const settingsBtn = el("button", {
    type: "button",
    class: "icon-btn",
    "aria-label": "Ayarlar",
    onClick: () => { state.showSettings = true; render(); },
  });
  settingsBtn.textContent = "⚙";
  settingsBtn.style.fontSize = "22px";

  root.appendChild(el("header", { class: "top-header" }, [
    el("div", {}, [
      el("h1", { class: "brand-title", text: "Umut ve Ayşegül" }),
      el("p", { class: "brand-sub", text: state.settings.motto || "Seni çok seviyorum sevgilim" }),
    ]),
    settingsBtn,
  ]));

  root.appendChild(el("section", {
    class: "hero-card",
    onClick: () => { state.showSettings = true; render(); },
  }, [
    el("img", { src: state.coverDataUrl || "./assets/img_couple_hero.jpg", alt: "Hikaye kapak fotoğrafı" }),
    el("div", { class: "hero-scrim" }),
    current ? el("div", { class: "hero-pill" }, [
      el("span", { class: "dot", text: "✦" }),
      el("span", { text: `Seviye ${current.level.levelNumber} · ${current.level.title}` }),
    ]) : null,
    el("div", { class: "hero-bottom" }, [
      el("h2", { class: "hero-names" }, [
        el("span", { text: `${state.settings.partnerOne} & ${state.settings.partnerTwo}` }),
        el("span", { class: "heart-pulse", text: "♥" }),
      ]),
      el("div", { class: "hero-meta" }, [
        el("span", { text: fmtDate(state.settings.startMillis) }),
        el("span", { class: "hero-edit-chip", text: "Düzenle" }),
      ]),
    ]),
  ]));

  const annivDays = daysToNextAnniversary(state.settings.startMillis, Date.now());
  root.appendChild(el("section", { class: "card counter-card" }, [
    el("div", { class: "eyebrow", text: elapsed.isFuture ? "Büyük Güne Kalan" : "Birlikte Geçen Süre" }),
    el("div", { class: "big-days-row" }, [
      el("span", { id: "cnt-total-days", class: "big-days tnum", text: fmtNum(elapsed.totalDays) }),
      el("span", { class: "big-days-label", text: "GÜN" }),
    ]),
    el("div", { class: "counter-grid" }, [
      el("div", { class: "counter-tile" }, [el("div", { id: "cnt-y", class: "tile-num tnum", text: elapsed.years }), el("div", { class: "tile-label", text: "YIL" })]),
      el("div", { class: "counter-tile" }, [el("div", { id: "cnt-mo", class: "tile-num tnum", text: elapsed.months }), el("div", { class: "tile-label", text: "AY" })]),
      el("div", { class: "counter-tile" }, [el("div", { id: "cnt-d", class: "tile-num tnum", text: elapsed.days }), el("div", { class: "tile-label", text: "GÜN" })]),
    ]),
    el("div", { class: "counter-grid" }, [
      el("div", { class: "counter-tile" }, [el("div", { id: "cnt-h", class: "tile-num tnum", text: String(elapsed.hours).padStart(2, "0") }), el("div", { class: "tile-label", text: "SAAT" })]),
      el("div", { class: "counter-tile" }, [el("div", { id: "cnt-m", class: "tile-num tnum", text: String(elapsed.minutes).padStart(2, "0") }), el("div", { class: "tile-label", text: "DAKİKA" })]),
      el("div", { class: "counter-tile highlight" }, [el("div", { id: "cnt-s", class: "tile-num tnum", text: String(elapsed.seconds).padStart(2, "0") }), el("div", { class: "tile-label", text: "SANİYE" })]),
    ]),
    el("div", { class: "mini-stats" }, [
      el("div", { class: "mini-stat" }, [el("strong", { id: "cnt-weeks", class: "tnum", text: fmtNum(elapsed.totalWeeks) }), el("span", { text: "Hafta" })]),
      el("div", { class: "mini-divider" }),
      el("div", { class: "mini-stat" }, [el("strong", { id: "cnt-hours", class: "tnum", text: fmtNum(elapsed.totalHours) }), el("span", { text: "Saat" })]),
      el("div", { class: "mini-divider" }),
      el("div", { class: "mini-stat" }, [el("strong", { class: "tnum", text: `${annivDays} gün` }), el("span", { text: "Yıldönümü" })]),
    ]),
  ]));

  if (readyLevels.length > 0) {
    const ready = readyLevels[0];
    root.appendChild(el("button", {
      type: "button",
      class: "ready-banner",
      onClick: () => claimLevel(ready),
    }, [
      el("div", { class: "medallion ready", text: ICON_MAP[ready.level.iconKey] || "♥" }),
      el("div", { style: "flex:1" }, [
        el("div", { class: "badge-eyebrow", text: readyLevels.length > 1 ? `${readyLevels.length} YENİ SEVİYE HAZIR!` : "YENİ SEVİYE HAZIR!" }),
        el("h3", { text: `Seviye ${ready.level.levelNumber}: ${ready.level.title}` }),
        el("p", { text: "Kapsülü açmak ve mektubunu okumak için dokun" }),
      ]),
      el("span", { style: "font-size:24px", text: "🎁" }),
    ]));
  }

  root.appendChild(el("section", {
    class: "card",
    style: "cursor:pointer",
    onClick: () => { state.tab = "levels"; render(); },
  }, [
    el("div", { class: "section-row", style: "margin-bottom:12px" }, [
      el("h2", { class: "section-title", text: "Seviye İlerlemesi" }),
      el("strong", { style: "color:var(--gold);font-size:13px", text: `${unlockedCount} / ${evaluated.length} Açık` }),
    ]),
    nextLocked ? el("div", {}, [
      el("div", { style: "display:flex;align-items:center;gap:12px;margin-bottom:12px" }, [
        el("div", { class: "medallion locked", text: "🔒" }),
        el("div", {}, [
          el("div", { style: "font-weight:700;font-size:15px", text: `Sıradaki: Seviye ${nextLocked.level.levelNumber} · ${nextLocked.level.title}` }),
          el("div", { id: "cnt-next-rem", class: "tnum", style: "font-size:13px;color:var(--primary);font-weight:600", text: fmtRemaining(nextLocked.remainingSeconds) }),
        ]),
      ]),
      el("div", { class: "progress-track" }, el("div", { class: "progress-fill", style: `width:${Math.max(3, Math.round(nextLocked.progress * 100))}%` })),
      el("div", { class: "level-foot" }, [
        el("span", { text: `Mevcut: ${current ? current.level.title : "Başlangıç"}` }),
        el("span", { class: "tnum", text: `%${Math.round(nextLocked.progress * 100)} tamamlandı` }),
      ]),
    ]) : el("p", { style: "margin:0;color:var(--text-muted);font-size:13px", text: "Tüm seviyeleri birlikte açtınız! Özel seviye ekleyerek devam edebilirsiniz." }),
  ]));

  root.appendChild(el("div", { class: "section-row" }, [
    el("h2", { class: "section-title", text: "Anı Köşemiz" }),
    el("button", {
      type: "button",
      class: "text-btn",
      text: state.memories.length === 0 ? "+ Fotoğraf Ekle" : "Tümünü Gör",
      onClick: () => {
        if (state.memories.length === 0) triggerAddPhoto(current ? current.level.id : null);
        else { state.tab = "album"; render(); }
      },
    }),
  ]));

  if (state.memories.length === 0) {
    root.appendChild(el("section", { class: "card" }, [
      el("div", { class: "empty-album-row" }, [
        el("img", { src: "./assets/img_album_empty.jpg", alt: "Anı albümü" }),
        el("div", {}, [
          el("div", { style: "font-weight:700;font-size:15px", text: "İlk anınızı ekleyin" }),
          el("p", { style: "margin:4px 0 10px;font-size:12px;color:var(--text-muted)", text: "Birlikte çekildiğiniz fotoğrafları koyun ve seviyelere bağlayın." }),
          el("button", {
            type: "button",
            class: "btn-primary btn-pill",
            style: "min-height:40px;font-size:13px;padding:0 16px",
            text: "Fotoğraf Seç",
            onClick: () => triggerAddPhoto(current ? current.level.id : null),
          }),
        ]),
      ]),
    ]));
  } else {
    const byId = Object.fromEntries(evaluated.map((e) => [e.level.id, e]));
    const strip = el("div", { class: "polaroid-strip" });
    state.memories.slice(0, 10).forEach((mem, idx) => {
      const lbl = mem.levelId && byId[mem.levelId] ? `Sv. ${byId[mem.levelId].level.levelNumber}` : null;
      strip.appendChild(createPolaroid(mem, lbl, idx, (m) => openMemoryViewer(m, byId)));
    });
    root.appendChild(strip);
  }

  if (current) {
    root.appendChild(el("p", { class: "quote-footer", text: `“${current.level.subtitle}”` }));
  }
}

function renderLevels(root, evaluated) {
  const reached = evaluated.filter((l) => l.status !== "locked").length;
  const pct = Math.round((reached / Math.max(1, evaluated.length)) * 100);

  root.appendChild(el("section", { class: "levels-banner" }, [
    el("img", { src: "./assets/img_milestone_horizon.jpg", alt: "Aşk yolculuğu" }),
    el("div", { class: "levels-banner-overlay" }, [
      el("div", { style: "display:flex;justify-content:space-between;align-items:flex-start;gap:8px" }, [
        el("div", {}, [
          el("h1", { text: "Aşk Yolculuğu" }),
          el("p", { text: "Zaman aktıkça yeni seviyeler ve mektuplar açılır" }),
        ]),
        el("button", {
          type: "button",
          class: "btn-outline btn-pill",
          style: "min-height:38px;font-size:12px;padding:0 12px;color:#fff;border-color:rgba(242,212,155,0.7);background:rgba(45,15,27,0.65)",
          text: "+ Özel",
          onClick: openAddCustomLevelModal,
        }),
      ]),
      el("div", {}, [
        el("div", { style: "display:flex;justify-content:space-between;font-size:12px;margin-bottom:6px" }, [
          el("span", { style: "color:var(--gold-light);font-weight:600", text: `${reached} / ${evaluated.length} seviye ulaşıldı` }),
          el("span", { class: "tnum", text: `%${pct}` }),
        ]),
        el("div", { class: "progress-track light" }, el("div", { class: "progress-fill", style: `width:${pct}%` })),
      ]),
    ]),
  ]));

  const filters = [
    { id: "all", label: `Tümü (${evaluated.length})` },
    { id: "ready", label: `Hazır (${evaluated.filter((l) => l.status === "ready").length})` },
    { id: "unlocked", label: `Açık (${evaluated.filter((l) => l.status === "unlocked").length})` },
    { id: "locked", label: `Kilitli (${evaluated.filter((l) => l.status === "locked").length})` },
  ];
  root.appendChild(el("div", { class: "chips-row" }, filters.map((f) =>
    el("button", {
      type: "button",
      class: `chip ${state.levelFilter === f.id ? "active" : ""}`,
      text: f.label,
      onClick: () => { state.levelFilter = f.id; render(); },
    })
  )));

  const list = state.levelFilter === "all" ? evaluated : evaluated.filter((l) => l.status === state.levelFilter);
  if (list.length === 0) {
    root.appendChild(el("div", { class: "card-subtle", style: "text-align:center;color:var(--text-muted)", text: "Bu filtrede henüz seviye yok." }));
    return;
  }

  list.forEach((item, idx) => {
    const isLast = idx === list.length - 1;
    const openHandler = () => item.status === "ready" ? claimLevel(item) : openLevelDetailModal(item);
    root.appendChild(el("div", { class: "timeline-item" }, [
      el("div", { class: "timeline-rail" }, [
        el("div", {
          class: `medallion ${item.status}`,
          text: item.status === "locked" ? "🔒" : (ICON_MAP[item.level.iconKey] || "♥"),
          onClick: openHandler,
        }),
        !isLast ? el("div", { class: `timeline-line ${item.status !== "locked" ? "gold" : ""}` }) : null,
      ]),
      el("article", { class: `level-card ${item.status}`, onClick: openHandler }, [
        el("span", { class: "level-tag", text: `SV ${item.level.levelNumber} · ${fmtDurationLabel(item.level.requiredSeconds)}` }),
        el("h3", { text: item.level.title }),
        el("p", { text: item.level.subtitle }),
        item.status === "ready"
          ? el("span", { class: "btn-primary btn-pill", style: "min-height:36px;font-size:12px;padding:0 14px", text: "Aç & Kutla ✨" })
          : item.status === "unlocked"
            ? el("div", { class: "level-foot" }, [
              el("span", { text: fmtDate(item.unlockMillis, true) }),
              el("span", { style: "color:var(--primary);font-weight:600", text: `${item.photoCount} fotoğraf` }),
            ])
            : el("div", {}, [
              el("div", { class: "progress-track", style: "height:6px" }, el("div", { class: "progress-fill", style: `width:${Math.max(3, Math.round(item.progress * 100))}%` })),
              el("div", { class: "level-foot" }, [
                el("span", { class: "tnum", style: "color:var(--primary);font-weight:600", "data-rem-id": item.level.id, text: fmtRemaining(item.remainingSeconds) }),
                el("span", { text: fmtDate(item.unlockMillis, true) }),
              ]),
            ]),
      ]),
    ]));
  });
}

function isNotePermanent(note) {
  return note.durationMinutes <= 0 || note.expiresAtMillis <= 0;
}

function isNoteExpired(note, now) {
  return !isNotePermanent(note) && now >= note.expiresAtMillis;
}

function getActiveNotes(now) {
  return state.notes
    .filter((n) => !isNoteExpired(n, now))
    .sort((a, b) => {
      if (a.pinned !== b.pinned) return a.pinned ? -1 : 1;
      return b.createdAtMillis - a.createdAtMillis;
    });
}

function noteRemainingSeconds(note, now) {
  if (isNotePermanent(note)) return Infinity;
  return Math.max(0, Math.floor((note.expiresAtMillis - now) / 1000));
}

function noteProgressPct(note, now) {
  if (isNotePermanent(note)) return 100;
  const totalMs = Math.max(1, note.durationMinutes * 60000);
  return Math.max(0, Math.min(100, ((note.expiresAtMillis - now) / totalMs) * 100));
}

function formatNoteCountdown(sec) {
  if (!Number.isFinite(sec)) return "∞ Kalıcı";
  if (sec <= 0) return "Süresi doldu";
  const d = Math.floor(sec / 86400);
  const h = Math.floor((sec % 86400) / 3600);
  const m = Math.floor((sec % 3600) / 60);
  const s = sec % 60;
  if (d > 0) return `⏳ ${d}g ${h}sa kaldı`;
  if (h > 0) return `⏳ ${h}sa ${String(m).padStart(2, "0")}dk kaldı`;
  return `⏳ ${String(m).padStart(2, "0")}:${String(s).padStart(2, "0")} kaldı`;
}

function formatNoteDurationLabel(minutes) {
  if (!minutes || minutes <= 0) return "Kalıcı";
  if (minutes % 10080 === 0) return `${minutes / 10080} hafta`;
  if (minutes % 1440 === 0) return `${minutes / 1440} gün`;
  if (minutes % 60 === 0) return `${minutes / 60} saat`;
  return `${minutes} dk`;
}

function renderNotes(root, activeNotes, now) {
  const timedCount = activeNotes.filter((n) => !isNotePermanent(n)).length;
  const permCount = activeNotes.filter((n) => isNotePermanent(n)).length;
  const pinnedCount = activeNotes.filter((n) => n.pinned).length;

  root.appendChild(el("header", { class: "top-header" }, [
    el("div", {}, [
      el("h1", { class: "brand-title", text: "Notlarımız" }),
      el("p", {
        class: "brand-sub",
        text: activeNotes.length === 0
          ? "Süreli veya kalıcı aşk notları"
          : `${activeNotes.length} aktif not · ${timedCount} süreli · ${permCount} kalıcı`,
      }),
    ]),
    el("button", {
      type: "button",
      class: "btn-primary btn-pill",
      style: "min-height:42px;font-size:13px;padding:0 16px",
      text: "+ Not Bırak",
      onClick: () => openAddNoteModal(),
    }),
  ]));

  root.appendChild(el("div", { class: "chips-row" }, [
    el("button", { type: "button", class: `chip ${state.noteFilter === "all" ? "active" : ""}`, text: `Tümü (${activeNotes.length})`, onClick: () => { state.noteFilter = "all"; render(); } }),
    el("button", { type: "button", class: `chip ${state.noteFilter === "timed" ? "active" : ""}`, text: `Süreli (${timedCount})`, onClick: () => { state.noteFilter = "timed"; render(); } }),
    el("button", { type: "button", class: `chip ${state.noteFilter === "permanent" ? "active" : ""}`, text: `Kalıcı (${permCount})`, onClick: () => { state.noteFilter = "permanent"; render(); } }),
    el("button", { type: "button", class: `chip ${state.noteFilter === "pinned" ? "active" : ""}`, text: `Sabitlenen (${pinnedCount})`, onClick: () => { state.noteFilter = "pinned"; render(); } }),
  ]));

  if (canUseNotifications() && Notification.permission === "default") {
    root.appendChild(el("div", { class: "note-notif-banner" }, [
      el("span", { style: "font-size:20px", "aria-hidden": "true", text: "🔔" }),
      el("div", { class: "note-notif-banner-text" }, [
        el("strong", { text: "Not bildirimleri kapalı" }),
        el("span", { text: "Sevgilin not veya cevap yazdığında anında haber al." }),
      ]),
      el("button", {
        type: "button",
        class: "btn-primary btn-pill",
        style: "min-height:40px;padding:0 14px;font-size:12.5px",
        text: "Aç",
        onClick: requestWebNotifications,
      }),
    ]));
  }

  const list = state.noteFilter === "timed"
    ? activeNotes.filter((n) => !isNotePermanent(n))
    : state.noteFilter === "permanent"
      ? activeNotes.filter((n) => isNotePermanent(n))
      : state.noteFilter === "pinned"
        ? activeNotes.filter((n) => n.pinned)
        : activeNotes;

  if (list.length === 0) {
    root.appendChild(el("section", { class: "card empty-album-card" }, [
      el("img", { src: "./assets/img_level_capsule.jpg", alt: "Aşk notları" }),
      el("h2", {
        class: "section-title",
        style: "margin-top:16px",
        text: activeNotes.length === 0 ? "Birbirinize ilk notu bırakın" : "Bu filtrede henüz not yok",
      }),
      el("p", {
        style: "color:var(--text-muted);font-size:13px",
        text: "10 dakikalık tatlı bir sürpriz, 1 saatlik bir özlem mesajı ya da sonsuza kadar kalacak bir not yazın.",
      }),
      el("button", {
        type: "button",
        class: "btn-primary btn-pill",
        text: "İlk Notu Bırak",
        onClick: () => openAddNoteModal(),
      }),
    ]));
  } else {
    const container = el("div", { class: "notes-list" });
    list.forEach((note) => {
      const mood = getMoodInfo(note.mood);
      const isPartner = note.authorId !== state.user.uid;
      const perm = isNotePermanent(note);
      const remSec = noteRemainingSeconds(note, now);
      const urgent = !perm && remSec <= 300;
      const pct = noteProgressPct(note, now);
      const timeText = new Date(note.createdAtMillis).toLocaleTimeString(TR, { hour: "2-digit", minute: "2-digit" });
      const dateText = fmtDate(note.createdAtMillis, true);

      const card = el("article", {
        class: `note-card${isPartner ? " partner" : ""}${note.pinned ? " pinned" : ""}`,
        "data-note-id": note.id,
      }, [
        el("div", { class: "note-head" }, [
          el("div", { class: "note-author-wrap" }, [
            el("div", { class: "note-mood-circle", "aria-hidden": "true", text: mood.emoji }),
            el("div", { class: "note-author-meta" }, [
              el("div", { class: "note-author-name", text: isPartner ? `${note.authorName} · Sevgilin` : `Sen (${note.authorName})` }),
              el("div", { class: "note-sub-meta", text: `${mood.label} · ${dateText} ${timeText}` }),
            ]),
          ]),
          el("div", { class: "note-actions" }, [
            el("button", {
              type: "button",
              class: `note-action-btn${note.pinned ? " pinned" : ""}`,
              "aria-label": note.pinned ? "Sabitlemeyi kaldır" : "Sabitle",
              title: note.pinned ? "Sabitlemeyi kaldır" : "Sabitle",
              text: note.pinned ? "★" : "☆",
              onClick: () => toggleNotePinned(note),
            }),
            el("button", {
              type: "button",
              class: "note-action-btn danger",
              "aria-label": "Notu sil",
              title: "Notu sil",
              text: "🗑",
              onClick: () => confirmDeleteNote(note),
            }),
          ]),
        ]),
        el("p", { class: "note-body", text: note.message }),
        el("div", { class: "note-footer" }, [
          el("div", { class: "note-badges" }, [
            el("span", {
              class: `note-timer${perm ? " permanent" : ""}${urgent ? " urgent" : ""}`,
              "data-note-rem-id": note.id,
              text: perm ? "∞ Kalıcı Not" : formatNoteCountdown(remSec),
            }),
            el("div", { style: "display:flex;align-items:center;gap:8px" }, [
              note.pinned ? el("span", { class: "note-pin-pill", text: "Sabitlendi" }) : null,
              !perm ? el("span", { style: "font-size:11px;color:var(--text-muted)", text: formatNoteDurationLabel(note.durationMinutes) }) : null,
            ]),
          ]),
          !perm ? el("div", { class: "note-progress-track" }, [
            el("div", {
              class: `note-progress-fill${urgent ? " urgent" : ""}`,
              "data-note-bar-id": note.id,
              style: `width:${pct.toFixed(1)}%`,
            }),
          ]) : null,
        ]),
        el("div", { class: "note-divider" }),
        (() => {
          const replies = state.noteReplies.filter((r) => r.noteId === note.id);
          const composerOpen = Boolean(state.openReplyNoteIds[note.id]);
          const wrapper = el("div", { style: "display:flex;flex-direction:column;gap:8px" });

          if (replies.length > 0) {
            const listNode = el("div", { class: "note-replies" });
            replies.forEach((reply) => {
              const replyIsPartner = reply.authorId !== state.user.uid;
              const rTime = new Date(reply.createdAtMillis).toLocaleTimeString(TR, { hour: "2-digit", minute: "2-digit" });
              listNode.appendChild(el("div", { class: `note-reply-item${replyIsPartner ? " partner" : ""}` }, [
                el("div", { class: "note-reply-content" }, [
                  el("div", { class: "note-reply-meta" }, [
                    el("strong", { text: replyIsPartner ? reply.authorName : "Sen" }),
                    el("span", { text: rTime }),
                  ]),
                  el("p", { class: "note-reply-text", text: reply.message }),
                ]),
                el("button", {
                  type: "button",
                  class: "note-reply-del",
                  "aria-label": "Cevabı sil",
                  title: "Cevabı sil",
                  text: "✕",
                  onClick: () => deleteNoteReply(reply),
                }),
              ]));
            });
            wrapper.appendChild(listNode);
          }

          if (composerOpen) {
            const replyInput = el("input", {
              type: "text",
              maxlength: "400",
              placeholder: "Cevabını yaz...",
            });
            const sendReply = async () => {
              const msg = replyInput.value.trim();
              if (!msg) return;
              replyInput.disabled = true;
              await addNoteReply(note, msg);
              delete state.openReplyNoteIds[note.id];
              render();
            };
            replyInput.addEventListener("keydown", (e) => {
              if (e.key === "Enter") {
                e.preventDefault();
                sendReply();
              }
            });
            wrapper.appendChild(el("div", { class: "note-reply-composer" }, [
              replyInput,
              el("button", {
                type: "button",
                class: "note-reply-send",
                text: "Gönder",
                onClick: sendReply,
              }),
            ]));
          }

          wrapper.appendChild(el("div", { class: "note-reply-toggle-row" }, [
            el("button", {
              type: "button",
              class: "note-reply-toggle-btn",
              text: composerOpen ? "Kapat" : (replies.length > 0 ? `↩ Cevap yaz (${replies.length})` : "↩ Cevap yaz"),
              onClick: () => {
                if (composerOpen) delete state.openReplyNoteIds[note.id];
                else state.openReplyNoteIds[note.id] = true;
                render();
              },
            }),
          ]));

          return wrapper;
        })(),
      ]);
      container.appendChild(card);
    });
    root.appendChild(container);
  }

  document.body.appendChild(el("button", {
    type: "button",
    class: "fab",
    "aria-label": "Yeni not bırak",
    text: "+",
    onClick: () => openAddNoteModal(),
  }));
}

async function addNoteReply(note, message) {
  if (!state.coupleId || !state.user) return;
  try {
    const replyId = randomDocId("rep");
    const memberUids = state.memberUids.includes(state.user.uid)
      ? [...new Set(state.memberUids)].slice(0, 2)
      : [state.user.uid];
    const rawAuthor = (state.user.displayName || state.settings.partnerOne || "Sevgilim").trim();
    const authorName = (rawAuthor.split(" ")[0] || rawAuthor).slice(0, 40);
    await setDoc(doc(db, "couples", state.coupleId, "noteReplies", replyId), {
      memberUids,
      noteId: note.id,
      authorId: state.user.uid,
      authorName,
      message: message.slice(0, 400),
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
    showToast("Cevabın gönderildi");
  } catch (err) {
    console.warn("addNoteReply error:", err);
    showToast("Cevap gönderilemedi");
  }
}

async function deleteNoteReply(reply) {
  if (!state.coupleId) return;
  try {
    await deleteDoc(doc(db, "couples", state.coupleId, "noteReplies", reply.id));
  } catch (err) {
    console.warn("deleteNoteReply error:", err);
    showToast("Cevap silinemedi");
  }
}

async function toggleNotePinned(note) {
  if (!state.coupleId) return;
  try {
    await updateDoc(doc(db, "couples", state.coupleId, "notes", note.id), {
      pinned: !note.pinned,
      updatedAt: serverTimestamp(),
    });
    showToast(!note.pinned ? "Not sabitlendi" : "Sabitleme kaldırıldı");
  } catch (err) {
    console.warn("toggleNotePinned error:", err);
    showToast("Not güncellenemedi");
  }
}

function confirmDeleteNote(note) {
  showModal(el("div", { class: "modal-card" }, [
    el("h2", { style: "margin:0 0 8px;font-family:var(--font-display);font-size:22px", text: "Notu Sil" }),
    el("p", { style: "margin:0 0 18px;font-size:13.5px;color:var(--text-muted)", text: "Bu not ve tüm cevapları hem senin hem sevgilinin ekranından silinecek. Emin misin?" }),
    el("div", { class: "btn-row" }, [
      el("button", { type: "button", class: "btn-outline", text: "Vazgeç", onClick: closeModal }),
      el("button", {
        type: "button",
        class: "btn-danger",
        text: "Sil",
        onClick: async () => {
          if (!state.coupleId) return;
          try {
            const matchingReplies = state.noteReplies.filter((r) => r.noteId === note.id);
            if (matchingReplies.length > 0) {
              const batch = writeBatch(db);
              matchingReplies.forEach((r) => {
                batch.delete(doc(db, "couples", state.coupleId, "noteReplies", r.id));
              });
              batch.delete(doc(db, "couples", state.coupleId, "notes", note.id));
              await batch.commit();
            } else {
              await deleteDoc(doc(db, "couples", state.coupleId, "notes", note.id));
            }
            closeModal();
            showToast("Not silindi");
          } catch (err) {
            console.warn("deleteNote error:", err);
            showToast("Not silinemedi");
          }
        },
      }),
    ]),
  ]));
}

function openAddNoteModal() {
  let selectedMood = "love";
  let selectedDuration = 60; // 1 saat default
  let useCustom = false;
  let saving = false;

  const textarea = el("textarea", {
    class: "note-composer-textarea",
    maxlength: "600",
    placeholder: "Sevgiline küçük bir sürpriz, özlem mesajı ya da kalıcı bir not yaz...",
  });
  const counter = el("div", { class: "note-char-counter", text: "0/600" });
  textarea.addEventListener("input", () => {
    counter.textContent = `${textarea.value.length}/600`;
  });

  const moodContainer = el("div", { class: "note-chip-grid" });
  const renderMoodChips = () => {
    moodContainer.innerHTML = "";
    NOTE_MOODS.forEach((m) => {
      moodContainer.appendChild(el("button", {
        type: "button",
        class: `chip ${selectedMood === m.key ? "active" : ""}`,
        text: `${m.emoji} ${m.label}`,
        onClick: () => { selectedMood = m.key; renderMoodChips(); },
      }));
    });
  };
  renderMoodChips();

  const customWrap = el("div", { class: "field hidden", style: "margin-top:8px" }, [
    el("label", { text: "Özel süre (dakika, en fazla 1 yıl = 525600)" }),
  ]);
  const customInput = el("input", {
    type: "number",
    min: "1",
    max: "525600",
    step: "1",
    value: "45",
    placeholder: "Örn. 30",
  });
  customWrap.appendChild(customInput);

  const durationContainer = el("div", { class: "note-chip-grid" });
  const renderDurationChips = () => {
    durationContainer.innerHTML = "";
    NOTE_DURATIONS.forEach((d) => {
      durationContainer.appendChild(el("button", {
        type: "button",
        class: `chip ${!useCustom && selectedDuration === d.minutes ? "active" : ""}`,
        text: d.shortLabel,
        onClick: () => {
          useCustom = false;
          selectedDuration = d.minutes;
          customWrap.classList.add("hidden");
          renderDurationChips();
        },
      }));
    });
    durationContainer.appendChild(el("button", {
      type: "button",
      class: `chip ${useCustom ? "active" : ""}`,
      text: "Özel dk",
      onClick: () => {
        useCustom = true;
        customWrap.classList.remove("hidden");
        renderDurationChips();
        customInput.focus();
      },
    }));
  };
  renderDurationChips();

  const pinCheckbox = el("input", { type: "checkbox", id: "note-pin-toggle" });

  const saveBtn = el("button", {
    type: "button",
    class: "btn-primary",
    text: "Notu Bırak",
    onClick: async () => {
      if (saving || !state.coupleId || !state.user) return;
      const message = textarea.value.trim();
      if (!message) {
        showToast("Lütfen bir not yaz");
        textarea.focus();
        return;
      }

      let durationMinutes = selectedDuration;
      if (useCustom) {
        const parsed = Math.floor(Number(customInput.value));
        if (!Number.isFinite(parsed) || parsed < 1 || parsed > 525600) {
          showToast("1 ile 525600 arasında geçerli bir dakika girin");
          customInput.focus();
          return;
        }
        durationMinutes = parsed;
      }

      saving = true;
      saveBtn.disabled = true;
      saveBtn.textContent = "Gönderiliyor...";

      try {
        const noteId = randomDocId("note");
        const memberUids = state.memberUids.includes(state.user.uid)
          ? [...new Set(state.memberUids)].slice(0, 2)
          : [state.user.uid];
        const rawAuthor = (state.user.displayName || state.settings.partnerOne || "Sevgilim").trim();
        const authorName = (rawAuthor.split(" ")[0] || rawAuthor).slice(0, 40);
        const expiresAtMillis = durationMinutes > 0 ? Date.now() + durationMinutes * 60000 : 0;

        await setDoc(doc(db, "couples", state.coupleId, "notes", noteId), {
          memberUids,
          authorId: state.user.uid,
          authorName,
          message: message.slice(0, 600),
          mood: selectedMood,
          durationMinutes,
          expiresAtMillis,
          pinned: Boolean(pinCheckbox.checked),
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp(),
        });

        closeModal();
        showToast(durationMinutes > 0 ? `${formatNoteDurationLabel(durationMinutes)} süreli not bırakıldı` : "Kalıcı not bırakıldı");
      } catch (err) {
        console.warn("addNote error:", err);
        showToast("Not gönderilemedi, bağlantınızı kontrol edin");
        saving = false;
        saveBtn.disabled = false;
        saveBtn.textContent = "Notu Bırak";
      }
    },
  });

  showModal(el("div", { class: "modal-card" }, [
    el("h2", { style: "margin:0 0 4px;font-family:var(--font-display);font-size:24px", text: "Yeni Not Bırak" }),
    el("p", { style: "margin:0 0 12px;font-size:12.5px;color:var(--text-muted)", text: "Süre dolduğunda süreli notlar otomatik olarak gizlenir." }),
    el("div", { class: "field" }, [
      el("label", { text: "Notun" }),
      textarea,
      counter,
    ]),
    el("div", { class: "field" }, [
      el("label", { text: "Ruh hali" }),
      moodContainer,
    ]),
    el("div", { class: "field" }, [
      el("label", { text: "Görünme süresi" }),
      durationContainer,
      customWrap,
    ]),
    el("label", { class: "note-toggle-row", for: "note-pin-toggle" }, [
      el("div", {}, [
        el("strong", { style: "font-size:13.5px;display:block", text: "Notu üste sabitle" }),
        el("span", { style: "font-size:11.5px;color:var(--text-muted)", text: "Listenin en üstünde öne çıkar" }),
      ]),
      pinCheckbox,
    ]),
    el("div", { class: "btn-row", style: "margin-top:14px" }, [
      el("button", { type: "button", class: "btn-outline", text: "Vazgeç", onClick: closeModal }),
      saveBtn,
    ]),
  ]));
}

function renderAlbum(root, evaluated) {
  const favCount = state.memories.filter((m) => m.isFavorite).length;
  const byId = Object.fromEntries(evaluated.map((e) => [e.level.id, e]));

  root.appendChild(el("header", { class: "top-header" }, [
    el("div", {}, [
      el("h1", { class: "brand-title", text: "Anı Albümü" }),
      el("p", { class: "brand-sub", text: state.memories.length === 0 ? "En güzel kareleriniz burada" : `${state.memories.length} fotoğraf · ${favCount} favori` }),
    ]),
    el("button", {
      type: "button",
      class: "btn-primary btn-pill",
      style: "min-height:42px;font-size:13px;padding:0 16px",
      text: "+ Ekle",
      onClick: () => triggerAddPhoto(null),
    }),
  ]));

  const activeLvls = evaluated.filter((e) => e.status !== "locked" || state.memories.some((m) => m.levelId === e.level.id));
  root.appendChild(el("div", { class: "chips-row" }, [
    el("button", { type: "button", class: `chip ${state.albumFilter === "__ALL__" ? "active" : ""}`, text: `Tümü (${state.memories.length})`, onClick: () => { state.albumFilter = "__ALL__"; state.albumVisibleCount = ALBUM_PAGE_SIZE; render(); } }),
    el("button", { type: "button", class: `chip ${state.albumFilter === "__FAV__" ? "active" : ""}`, text: `♥ Favoriler (${favCount})`, onClick: () => { state.albumFilter = "__FAV__"; state.albumVisibleCount = ALBUM_PAGE_SIZE; render(); } }),
    ...activeLvls.map((lvl) => el("button", {
      type: "button",
      class: `chip ${state.albumFilter === lvl.level.id ? "active" : ""}`,
      text: `Sv. ${lvl.level.levelNumber}`,
      onClick: () => { state.albumFilter = lvl.level.id; state.albumVisibleCount = ALBUM_PAGE_SIZE; render(); },
    })),
  ]));

  const list = state.albumFilter === "__ALL__"
    ? state.memories
    : state.albumFilter === "__FAV__"
      ? state.memories.filter((m) => m.isFavorite)
      : state.memories.filter((m) => m.levelId === state.albumFilter);

  if (list.length === 0) {
    root.appendChild(el("section", { class: "card empty-album-card" }, [
      el("img", { src: "./assets/img_album_empty.jpg", alt: "Anı albümü" }),
      el("h2", { class: "section-title", style: "margin-top:16px", text: state.albumFilter === "__ALL__" ? "Albümünüz ilk karesini bekliyor" : "Bu filtrede henüz fotoğraf yok" }),
      el("p", { style: "color:var(--text-muted);font-size:13px", text: "Galerinizden fotoğraf seçip notunuzu yazın. Tüm fotoğraflar sevgilinizle anında senkronize olur." }),
      el("button", { type: "button", class: "btn-primary btn-pill", text: "İlk Fotoğrafı Ekle", onClick: () => triggerAddPhoto(null) }),
    ]));
  } else {
    const visibleList = list.slice(0, state.albumVisibleCount);
    const remaining = list.length - visibleList.length;
    const grid = el("div", { class: "polaroid-grid" });
    visibleList.forEach((mem, idx) => {
      const lbl = mem.levelId && byId[mem.levelId] ? `Sv. ${byId[mem.levelId].level.levelNumber}` : null;
      grid.appendChild(createPolaroid(mem, lbl, idx, (m) => openMemoryViewer(m, byId)));
    });
    root.appendChild(grid);

    if (remaining > 0) {
      root.appendChild(el("div", { style: "display:flex;justify-content:center;padding:8px 0 4px" }, [
        el("button", {
          type: "button",
          class: "btn-outline btn-pill",
          style: "min-height:48px;padding:0 22px;font-weight:700",
          text: `Daha Fazla Göster (${remaining} kaldı)`,
          onClick: () => {
            state.albumVisibleCount += ALBUM_PAGE_SIZE;
            render();
          },
        }),
      ]));
    }
  }

  document.body.appendChild(el("button", {
    type: "button",
    class: "fab",
    "aria-label": "Fotoğraf ekle",
    text: "+",
    onClick: () => triggerAddPhoto(null),
  }));
}

function renderSettings(root, elapsed, unlockedCount, totalLevels) {
  const p1 = el("input", { type: "text", value: state.settings.partnerOne });
  const p2 = el("input", { type: "text", value: state.settings.partnerTwo });
  const motto = el("input", { type: "text", value: state.settings.motto });
  const dateInput = el("input", { type: "date", value: toDateInputValue(state.settings.startMillis) });
  const timeInput = el("input", { type: "time", value: toTimeInputValue(state.settings.startMillis) });
  const partnerCodeInput = el("input", {
    type: "text",
    maxlength: "6",
    placeholder: "Örn. AB12CD",
  });
  partnerCodeInput.addEventListener("input", () => {
    partnerCodeInput.value = partnerCodeInput.value.toUpperCase().replace(/[^A-Z0-9]/g, "").slice(0, 6);
  });

  const paired = state.memberUids.length >= 2;

  root.appendChild(el("header", { class: "top-header" }, [
    el("div", { style: "display:flex;align-items:center;gap:10px" }, [
      el("button", {
        type: "button",
        class: "icon-btn",
        "aria-label": "Geri",
        text: "←",
        onClick: () => { state.showSettings = false; render(); },
      }),
      el("div", {}, [
        el("h1", { class: "brand-title", text: "Hikaye Ayarları" }),
        el("p", { class: "brand-sub", text: "Ortak eşleşme, tarih, isimler ve görünüm" }),
      ]),
    ]),
  ]));

  // Shared Couple Sync Card
  root.appendChild(el("section", { class: "card" }, [
    el("div", { class: "pair-header" }, [
      el("h2", { class: "section-title", text: "Ortak Eşleşme" }),
      el("span", {
        class: `pair-badge ${paired ? "connected" : ""}`,
        text: paired ? "✓ Eşleşti (2/2)" : "⏳ Partner Bekleniyor (1/2)",
      }),
    ]),
    el("div", { class: "code-box" }, [
      el("div", { class: "code-eyebrow", text: "ORTAK EŞLEŞME KODUNUZ" }),
      el("div", { class: "code-value tnum", text: state.coupleId || "······" }),
      el("div", { class: "two-col" }, [
        el("button", {
          type: "button",
          class: "btn-outline",
          disabled: !state.coupleId ? "disabled" : null,
          text: "Kopyala",
          onClick: async () => {
            try {
              await navigator.clipboard.writeText(state.coupleId);
              showToast("Kod kopyalandı");
            } catch (_) {
              showToast(`Kodunuz: ${state.coupleId}`);
            }
          },
        }),
        el("button", {
          type: "button",
          class: "btn-primary",
          disabled: !state.coupleId ? "disabled" : null,
          text: "Paylaş",
          onClick: async () => {
            const text = `Bizim Hikaye ortak alanımıza katılmak için kodumuz: ${state.coupleId}`;
            if (navigator.share) {
              try { await navigator.share({ text }); return; } catch (_) { /* fallback */ }
            }
            try {
              await navigator.clipboard.writeText(text);
              showToast("Paylaşım mesajı kopyalandı");
            } catch (_) {
              showToast(text);
            }
          },
        }),
      ]),
    ]),
    el("p", {
      style: "margin:0;font-size:12.5px;color:var(--text-muted)",
      text: paired
        ? "Sevgilinizle eşleştiniz! İkinizin eklediği fotoğraflar, notlar ve tarih değişiklikleri anında senkronize olur."
        : "Bu kodu sevgilinize gönderin veya aşağıya onun kodunu girerek ortak hikayenize bağlanın.",
    }),
    el("div", { class: "pair-divider" }),
    el("div", { class: "join-row" }, [
      partnerCodeInput,
      el("button", {
        type: "button",
        class: "btn-primary",
        disabled: state.isJoining ? "disabled" : null,
        text: state.isJoining ? "..." : "Bağlan",
        onClick: () => joinCoupleByCode(partnerCodeInput.value),
      }),
    ]),
    state.syncError ? el("div", { class: "sync-error-box", text: `Senkronizasyon uyarısı: ${state.syncError}` }) : null,
  ]));

  // iPhone Install Guide
  root.appendChild(el("div", { class: "guide-box" }, [
    el("strong", { text: "iPhone'a Uygulama Gibi Ekleme" }),
    el("span", { text: "Safari'de alttaki Paylaş (↑) simgesine dokunup “Ana Ekrana Ekle” seçeneğini seçerseniz Bizim Hikaye tam ekran uygulama olarak çalışır." }),
  ]));

  // Cover photo card
  root.appendChild(el("section", { class: "card" }, [
    el("h2", { class: "section-title", style: "margin-bottom:10px", text: "Kapak Fotoğrafı" }),
    el("div", { class: "hero-card", style: "aspect-ratio:16/9", onClick: () => document.getElementById("cover-file-input").click() }, [
      el("img", { src: state.coverDataUrl || "./assets/img_couple_hero.jpg", alt: "Kapak" }),
      el("div", { class: "hero-scrim" }),
      el("div", { class: "hero-bottom", style: "display:flex;gap:8px;align-items:center" }, [
        el("span", { class: "hero-edit-chip", style: "padding:7px 14px;font-size:12px;background:rgba(36,11,20,0.8)", text: "📷 Fotoğraf Seç" }),
        state.coverDataUrl ? el("button", {
          type: "button",
          class: "hero-edit-chip",
          style: "padding:7px 12px;font-size:12px;border:none;color:#fff;background:rgba(36,11,20,0.6)",
          text: "Varsayılana Dön",
          onClick: async (e) => {
            e.stopPropagation();
            if (!state.coupleId) return;
            try {
              await updateDoc(doc(db, "couples", state.coupleId), {
                coverPhotoDataUrl: deleteField(),
                updatedAt: serverTimestamp(),
              });
              showToast("Varsayılan kapak görseline dönüldü");
            } catch (_) {
              showToast("Kapak güncellenemedi");
            }
          },
        }) : null,
      ]),
    ]),
  ]));

  // Profile & Start Date
  root.appendChild(el("section", { class: "card" }, [
    el("h2", { class: "section-title", style: "margin-bottom:12px", text: "Çift Bilgileri & Tarih" }),
    el("div", { class: "two-col" }, [
      el("div", { class: "field" }, [el("label", { text: "1. İsim" }), p1]),
      el("div", { class: "field" }, [el("label", { text: "2. İsim" }), p2]),
    ]),
    el("div", { class: "field" }, [el("label", { text: "Kısa sözünüz" }), motto]),
    el("div", { class: "two-col" }, [
      el("div", { class: "field" }, [el("label", { text: "Başlangıç Tarihi" }), dateInput]),
      el("div", { class: "field" }, [el("label", { text: "Saat" }), timeInput]),
    ]),
    el("button", {
      type: "button",
      class: "btn-primary btn-block",
      disabled: !state.coupleId ? "disabled" : null,
      text: "Değişiklikleri Kaydet",
      onClick: async () => {
        if (!state.coupleId) return;
        const [y, mo, d] = (dateInput.value || "").split("-").map(Number);
        const [hh, mm] = (timeInput.value || "00:00").split(":").map(Number);
        const startEpochMillis = y && mo && d
          ? new Date(y, mo - 1, d, hh || 0, mm || 0, 0, 0).getTime()
          : state.settings.startMillis;
        try {
          await updateDoc(doc(db, "couples", state.coupleId), {
            partnerOne: (p1.value.trim() || "Sen").slice(0, 40),
            partnerTwo: (p2.value.trim() || "Ben").slice(0, 40),
            motto: (motto.value.trim() || "Seni çok seviyorum sevgilim").slice(0, 160),
            startEpochMillis: Math.max(0, Math.round(startEpochMillis)),
            updatedAt: serverTimestamp(),
          });
          showToast("Ortak hikaye bilgileriniz kaydedildi");
          state.showSettings = false;
          render();
        } catch (_) {
          showToast("Kaydedilemedi, bağlantınızı kontrol edin");
        }
      },
    }),
  ]));

  // Theme selector
  root.appendChild(el("section", { class: "card" }, [
    el("h2", { class: "section-title", style: "margin-bottom:10px", text: "Tema Görünümü" }),
    el("div", { class: "chips-row" }, [
      { id: "system", label: "Sistem" },
      { id: "light", label: "Aydınlık" },
      { id: "dark", label: "Karanlık" },
    ].map((m) => el("button", {
      type: "button",
      class: `chip ${state.themeMode === m.id ? "active" : ""}`,
      text: m.label,
      onClick: () => {
        state.themeMode = m.id;
        saveThemeMode(m.id);
        applyTheme();
        render();
      },
    }))),
  ]));

  // Summary stats
  root.appendChild(el("section", { class: "card-subtle" }, [
    el("div", { style: "display:flex;justify-content:space-around;text-align:center" }, [
      el("div", {}, [el("strong", { class: "tnum", style: "color:var(--primary);display:block", text: fmtNum(elapsed.totalDays) }), el("span", { style: "font-size:11px;color:var(--text-muted)", text: "Gün" })]),
      el("div", {}, [el("strong", { class: "tnum", style: "color:var(--primary);display:block", text: `${unlockedCount}/${totalLevels}` }), el("span", { style: "font-size:11px;color:var(--text-muted)", text: "Seviye" })]),
      el("div", {}, [el("strong", { class: "tnum", style: "color:var(--primary);display:block", text: String(state.memories.length) }), el("span", { style: "font-size:11px;color:var(--text-muted)", text: "Fotoğraf" })]),
      el("div", {}, [el("strong", { class: "tnum", style: "color:var(--primary);display:block", text: String(state.memories.filter((m) => m.isFavorite).length) }), el("span", { style: "font-size:11px;color:var(--text-muted)", text: "Favori" })]),
    ]),
  ]));

  root.appendChild(el("p", {
    style: "text-align:center;font-size:12px;color:var(--text-muted);margin:0",
    text: "☁ Tüm fotoğraflarınız, notlarınız ve tarihleriniz yalnızca siz ve eşleştiğiniz sevgiliniz arasında güvenle senkronize edilir.",
  }));

  root.appendChild(el("button", {
    type: "button",
    class: "btn-outline-danger",
    text: "Çıkış Yap",
    onClick: handleSignOut,
  }));
}

// Modals
function showModal(cardNode, extraOverlayNode = null) {
  const root = document.getElementById("modal-root");
  root.innerHTML = "";
  if (extraOverlayNode) root.appendChild(extraOverlayNode);
  root.appendChild(cardNode);
  root.classList.remove("hidden");
  root.onclick = (e) => { if (e.target === root) closeModal(); };
}

function closeModal() {
  const root = document.getElementById("modal-root");
  root.innerHTML = "";
  root.classList.add("hidden");
  root.onclick = null;
}

async function claimLevel(item) {
  if (!state.coupleId) return;
  try {
    await updateDoc(doc(db, "couples", state.coupleId, "levels", item.level.id), {
      claimed: true,
      updatedAt: serverTimestamp(),
    });
    openCelebrationModal(item);
  } catch (_) {
    showToast("Seviye açılamadı, bağlantınızı kontrol edin");
  }
}

function openCelebrationModal(item) {
  const canvas = el("canvas", { class: "celebration-canvas" });
  const card = el("div", { class: "modal-card flush" }, [
    el("div", { class: "celebration-hero" }, [
      el("img", { src: "./assets/img_level_capsule.jpg", alt: "Mühürlü seviye zarfı" }),
      el("div", { class: "celebration-hero-overlay" }, [
        el("div", { class: "medallion lg unlocked", text: ICON_MAP[item.level.iconKey] || "♥" }),
        el("span", { class: "level-tag", style: "background:var(--gold);color:#fff", text: `SEVİYE ${item.level.levelNumber} AÇILDI` }),
      ]),
    ]),
    el("div", { style: "padding:18px 20px 0;text-align:center" }, [
      el("h2", { style: "margin:0;font-family:var(--font-display);font-size:28px", text: item.level.title }),
      el("div", { style: "margin-top:4px;font-size:13px;font-weight:600;color:var(--primary)", text: item.level.subtitle }),
      el("div", { class: "letter-box", text: `“${item.level.loveLetter}”` }),
      el("button", {
        type: "button",
        class: "btn-primary btn-block",
        style: "margin-bottom:10px",
        text: "Bu Seviyeye Fotoğraf Ekle",
        onClick: () => { closeModal(); triggerAddPhoto(item.level.id); },
      }),
      el("button", { type: "button", class: "btn-outline btn-block", text: "Devam Et", onClick: closeModal }),
    ]),
  ]);
  showModal(card, canvas);
  runConfettiHearts(canvas);
}

function runConfettiHearts(canvas) {
  const ctx = canvas.getContext("2d");
  const w = (canvas.width = window.innerWidth);
  const h = (canvas.height = window.innerHeight);
  const cx = w / 2;
  const cy = h * 0.42;
  const particles = Array.from({ length: 28 }, (_, i) => ({
    angle: (i * (Math.PI * 2)) / 28,
    speed: 2.2 + (i % 4) * 1.4,
    r: 5 + (i % 3) * 3,
    color: i % 3 === 0 ? "#F2D49B" : i % 3 === 1 ? "#D63B5E" : "#FFD9E1",
    heart: i % 2 === 1,
  }));
  let frame = 0;
  function tick() {
    frame += 1;
    const p = frame / 90;
    if (p >= 1 || !canvas.isConnected) return;
    ctx.clearRect(0, 0, w, h);
    ctx.globalAlpha = Math.max(0, 1 - p);
    for (const pt of particles) {
      const x = cx + Math.cos(pt.angle) * pt.speed * frame * 2.1;
      const y = cy + Math.sin(pt.angle) * pt.speed * frame * 2.1 + frame * frame * 0.03;
      ctx.fillStyle = pt.color;
      if (pt.heart) {
        ctx.font = `${pt.r * 2.5}px sans-serif`;
        ctx.fillText("♥", x - pt.r, y + pt.r);
      } else {
        ctx.beginPath();
        ctx.arc(x, y, pt.r, 0, Math.PI * 2);
        ctx.fill();
      }
    }
    requestAnimationFrame(tick);
  }
  requestAnimationFrame(tick);
}

function openLevelDetailModal(item) {
  const noteArea = el("textarea", { rows: 3, placeholder: "Bu dönüm noktası için kendi notunuzu yazın..." });
  noteArea.value = item.level.customNote || "";

  const levelMems = state.memories.filter((m) => m.levelId === item.level.id);
  const body = el("div", { class: "modal-card" }, [
    el("div", { style: "display:flex;align-items:center;gap:12px;margin-bottom:14px" }, [
      el("div", { class: `medallion ${item.status}`, text: item.status === "locked" ? "🔒" : (ICON_MAP[item.level.iconKey] || "♥") }),
      el("div", { style: "flex:1" }, [
        el("div", { style: "font-size:11px;font-weight:700;color:var(--gold)", text: `SEVİYE ${item.level.levelNumber} · ${fmtDurationLabel(item.level.requiredSeconds)}` }),
        el("h2", { style: "margin:0;font-family:var(--font-display);font-size:22px", text: item.level.title }),
      ]),
      item.level.isCustom ? el("button", {
        type: "button",
        class: "icon-btn danger",
        "aria-label": "Sil",
        text: "🗑",
        onClick: async () => {
          if (!state.coupleId) return;
          try {
            await deleteDoc(doc(db, "couples", state.coupleId, "levels", item.level.id));
            closeModal();
            showToast("Özel seviye silindi");
          } catch (_) {
            showToast("Seviye silinemedi");
          }
        },
      }) : null,
    ]),
    item.status === "locked" ? el("div", {}, [
      el("div", { class: "celebration-hero", style: "border-radius:18px;overflow:hidden;margin-bottom:12px" }, [
        el("img", { src: "./assets/img_level_capsule.jpg", alt: "Kilitli zarf" }),
        el("div", { class: "celebration-hero-overlay" }, [
          el("div", { style: "font-size:26px", text: "🔒" }),
          el("div", { class: "tnum", style: "color:#fff;font-weight:700;font-size:17px", text: fmtRemaining(item.remainingSeconds) }),
          el("div", { style: "color:var(--gold-light);font-size:12px", text: `Açılış: ${fmtDate(item.unlockMillis)}` }),
        ]),
      ]),
      el("div", { class: "progress-track", style: "margin-bottom:10px" }, el("div", { class: "progress-fill", style: `width:${Math.max(3, Math.round(item.progress * 100))}%` })),
      el("p", { style: "text-align:center;font-size:13px;color:var(--text-muted);margin:0 0 14px", text: "Bu seviyedeki gizli mektup süresi dolduğunda açılacak." }),
      el("button", { type: "button", class: "btn-outline btn-block", text: "Kapat", onClick: closeModal }),
    ]) : el("div", {}, [
      el("div", { class: "letter-box", text: `“${item.level.loveLetter}”` }),
      el("div", { class: "field" }, [el("label", { text: "Bu Seviyeye Özel Notumuz" }), noteArea]),
      el("div", { style: "display:flex;gap:8px;margin-bottom:12px" }, [
        el("button", {
          type: "button",
          class: "btn-outline",
          style: "flex:1",
          text: "Notu Kaydet",
          onClick: async () => {
            if (!state.coupleId) return;
            try {
              await updateDoc(doc(db, "couples", state.coupleId, "levels", item.level.id), {
                customNote: noteArea.value.trim().slice(0, 1000),
                updatedAt: serverTimestamp(),
              });
              showToast("Ortak seviye notu kaydedildi");
            } catch (_) {
              showToast("Not kaydedilemedi");
            }
          },
        }),
        el("button", {
          type: "button",
          class: "btn-primary",
          style: "flex:1",
          text: "📷 Fotoğraf Ekle",
          onClick: () => { closeModal(); triggerAddPhoto(item.level.id); },
        }),
      ]),
      levelMems.length > 0 ? el("div", { class: "polaroid-strip" }, levelMems.map((m, i) =>
        createPolaroid(m, null, i, (mem) => { closeModal(); openMemoryViewer(mem, {}); })
      )) : null,
      el("button", { type: "button", class: "btn-outline btn-block", style: "margin-top:8px", text: "Kapat", onClick: closeModal }),
    ]),
  ]);
  showModal(body);
}

function openAddCustomLevelModal() {
  const titleIn = el("input", { type: "text", placeholder: "Örn. İlk Tatilimiz" });
  const daysIn = el("input", { type: "number", value: "150", min: "0" });
  const subIn = el("input", { type: "text", placeholder: "Kısa alt başlık" });
  const letterIn = el("textarea", { rows: 3, placeholder: "Bu seviye için mesajınız..." });
  const iconSel = el("select", {}, [
    ["star", "★ Yıldız"], ["petal", "♥ Kalp"], ["spark", "✨ Işıltı"],
    ["flower", "❀ Çiçek"], ["moon", "🌙 Ay"], ["music", "♪ Şarkı"], ["crown", "♛ Taç"],
  ].map(([v, t]) => el("option", { value: v, text: t })));

  showModal(el("div", { class: "modal-card" }, [
    el("h2", { style: "margin:0 0 14px;font-family:var(--font-display)", text: "Özel Seviye Ekle" }),
    el("div", { class: "field" }, [el("label", { text: "Seviye Adı" }), titleIn]),
    el("div", { class: "two-col" }, [
      el("div", { class: "field" }, [el("label", { text: "Gün Sayısı" }), daysIn]),
      el("div", { class: "field" }, [el("label", { text: "Simge" }), iconSel]),
    ]),
    el("div", { class: "field" }, [el("label", { text: "Alt Başlık" }), subIn]),
    el("div", { class: "field" }, [el("label", { text: "Mesajın" }), letterIn]),
    el("div", { class: "two-col" }, [
      el("button", { type: "button", class: "btn-outline", text: "Vazgeç", onClick: closeModal }),
      el("button", {
        type: "button",
        class: "btn-primary",
        text: "Ekle",
        onClick: async () => {
          const title = titleIn.value.trim();
          if (!title) { showToast("Lütfen seviye adı girin"); return; }
          if (!state.coupleId || !state.user) return;
          const days = Math.max(0, Math.round(Number(daysIn.value) || 0));
          const members = state.memberUids.length > 0 ? state.memberUids : [state.user.uid];
          const lvlId = randomDocId("custom");
          try {
            await setDoc(doc(db, "couples", state.coupleId, "levels", lvlId), {
              memberUids: members,
              levelNumber: Math.min(500, state.levels.length + 1),
              title: title.slice(0, 80),
              requiredSeconds: days * DAY,
              subtitle: (subIn.value.trim() || `${days}. gün özel anımız`).slice(0, 160),
              loveLetter: (letterIn.value.trim() || "Bu özel günü birlikte kutlamak için sabırsızlanıyorum.").slice(0, 1200),
              iconKey: iconSel.value || "star",
              custom: true,
              claimed: false,
              customNote: "",
              createdAt: serverTimestamp(),
              updatedAt: serverTimestamp(),
            });
            closeModal();
            showToast("Yeni ortak seviye eklendi");
          } catch (_) {
            showToast("Seviye eklenemedi");
          }
        },
      }),
    ]),
  ]));
}

function openAddEditMemoryModal(dataUrl, existing) {
  const captionIn = el("input", { type: "text", placeholder: "Örn. Sahilde gün batımı...", value: existing ? existing.caption : "" });
  const locIn = el("input", { type: "text", placeholder: "Örn. Moda Sahili", value: existing ? existing.location : "" });
  const dateIn = el("input", { type: "date", value: toDateInputValue(existing ? existing.dateMillis : Date.now()) });
  const lvlOptions = [
    el("option", { value: "", text: "Genel (Seviye bağımsız)" }),
    ...evaluateLevels(Date.now()).map((e) => el("option", {
      value: e.level.id,
      text: `Sv. ${e.level.levelNumber} · ${e.level.title}`,
      selected: (existing ? existing.levelId : state.pendingLevelId) === e.level.id ? "selected" : null,
    })),
  ];
  const lvlSel = el("select", {}, lvlOptions);
  let isFav = existing ? existing.isFavorite : false;
  const favBtn = el("button", {
    type: "button",
    class: `chip ${isFav ? "active" : ""}`,
    text: isFav ? "♥ Favori" : "♡ Favoriye Ekle",
    onClick: () => {
      isFav = !isFav;
      favBtn.classList.toggle("active", isFav);
      favBtn.textContent = isFav ? "♥ Favori" : "♡ Favoriye Ekle";
    },
  });

  showModal(el("div", { class: "modal-card" }, [
    el("h2", { style: "margin:0 0 12px;font-family:var(--font-display)", text: existing ? "Anıyı Düzenle" : "Yeni Anı Ekle" }),
    el("img", { src: dataUrl || existing.dataUrl, alt: "Seçilen fotoğraf", class: "viewer-photo", style: "aspect-ratio:4/3;margin-bottom:12px" }),
    el("div", { class: "field" }, [el("label", { text: "Bu anıya bir not" }), captionIn]),
    el("div", { class: "two-col" }, [
      el("div", { class: "field" }, [el("label", { text: "Yer" }), locIn]),
      el("div", { class: "field" }, [el("label", { text: "Tarih" }), dateIn]),
    ]),
    el("div", { class: "field" }, [el("label", { text: "Seviyeye Bağla" }), lvlSel]),
    el("div", { style: "margin-bottom:14px" }, favBtn),
    el("div", { class: "two-col" }, [
      el("button", { type: "button", class: "btn-outline", text: "Vazgeç", onClick: closeModal }),
      el("button", {
        type: "button",
        class: "btn-primary",
        text: "Kaydet",
        onClick: async () => {
          if (!state.coupleId || !state.user) return;
          const [y, mo, d] = (dateIn.value || "").split("-").map(Number);
          const dateMillis = y && mo && d ? new Date(y, mo - 1, d, 12, 0, 0).getTime() : Date.now();
          const chosenLevelId = lvlSel.value || "";
          try {
            if (existing) {
              const payload = {
                caption: captionIn.value.trim().slice(0, 240),
                location: locIn.value.trim().slice(0, 120),
                dateEpochMillis: Math.max(0, Math.round(dateMillis)),
                favorite: isFav,
                levelId: chosenLevelId ? chosenLevelId : deleteField(),
                updatedAt: serverTimestamp(),
              };
              await updateDoc(doc(db, "couples", state.coupleId, "memories", existing.id), payload);
            } else {
              const members = state.memberUids.length > 0 ? state.memberUids : [state.user.uid];
              const memId = randomDocId("mem");
              const payload = {
                memberUids: members,
                authorId: state.user.uid,
                photoDataUrl: dataUrl,
                caption: captionIn.value.trim().slice(0, 240),
                location: locIn.value.trim().slice(0, 120),
                dateEpochMillis: Math.max(0, Math.round(dateMillis)),
                favorite: isFav,
                createdAt: serverTimestamp(),
                updatedAt: serverTimestamp(),
              };
              if (chosenLevelId) payload.levelId = chosenLevelId;
              await setDoc(doc(db, "couples", state.coupleId, "memories", memId), payload);
            }
            state.pendingLevelId = null;
            closeModal();
            showToast(existing ? "Anı güncellendi" : "Anı ortak albüme eklendi");
          } catch (_) {
            showToast("Fotoğraf kaydedilemedi");
          }
        },
      }),
    ]),
  ]));
}

function dataUrlToBlob(dataUrl) {
  const parts = String(dataUrl || "").split(",");
  if (parts.length < 2) return null;
  const mimeMatch = parts[0].match(/:(.*?);/);
  const mime = mimeMatch ? mimeMatch[1] : "image/jpeg";
  const binary = atob(parts[1]);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) bytes[i] = binary.charCodeAt(i);
  return new Blob([bytes], { type: mime });
}

function buildPhotoFilename(mem) {
  const datePart = new Date(mem.dateMillis || Date.now()).toISOString().slice(0, 10);
  const slug = String(mem.caption || "")
    .toLowerCase()
    .replace(/[^a-z0-9çğıöşü]+/g, "-")
    .replace(/^-+|-+$/g, "")
    .slice(0, 28);
  return `bizim_hikayemiz_${datePart}${slug ? `_${slug}` : ""}.jpg`;
}

async function downloadMemoryPhoto(mem) {
  try {
    const blob = dataUrlToBlob(mem.dataUrl);
    if (!blob) {
      showToast("Fotoğraf indirilemedi");
      return;
    }
    const filename = buildPhotoFilename(mem);
    // On iOS Safari / standalone PWA, native share sheet lets the user tap "Görüntüyü Kaydet" directly to Photos
    const isIOS = /iP(hone|ad|od)/.test(navigator.userAgent) ||
      (navigator.platform === "MacIntel" && navigator.maxTouchPoints > 1);
    if (isIOS && typeof File === "function" && navigator.canShare) {
      const file = new File([blob], filename, { type: blob.type || "image/jpeg" });
      if (navigator.canShare({ files: [file] })) {
        try {
          await navigator.share({ files: [file], title: mem.caption || "Bizim Hikayemiz" });
          return;
        } catch (err) {
          if (err && err.name === "AbortError") return;
        }
      }
    }
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    a.remove();
    setTimeout(() => URL.revokeObjectURL(url), 1500);
    showToast("Fotoğraf indirildi");
  } catch (err) {
    console.warn("downloadMemoryPhoto error:", err);
    showToast("Fotoğraf indirilemedi");
  }
}

function openMemoryViewer(mem, byId) {
  const lbl = mem.levelId && byId[mem.levelId] ? `Seviye ${byId[mem.levelId].level.levelNumber} · ${byId[mem.levelId].level.title}` : null;
  const meta = mem.location ? `${fmtDate(mem.dateMillis)} · ${mem.location}` : fmtDate(mem.dateMillis);
  const favBtn = el("button", {
    type: "button",
    class: "icon-btn",
    "aria-label": mem.isFavorite ? "Favorilerden çıkar" : "Favorilere ekle",
    style: mem.isFavorite ? "color:var(--heart)" : "",
    text: mem.isFavorite ? "♥" : "♡",
    onClick: async () => {
      await toggleFavoriteCloud(mem);
      const next = !mem.isFavorite;
      mem.isFavorite = next;
      favBtn.textContent = next ? "♥" : "♡";
      favBtn.style.color = next ? "var(--heart)" : "";
    },
  });
  const downloadBtn = el("button", {
    type: "button",
    class: "icon-btn",
    "aria-label": "Fotoğrafı indir",
    title: "Fotoğrafı indir",
    onClick: () => downloadMemoryPhoto(mem),
  });
  downloadBtn.innerHTML = `<svg viewBox="0 0 24 24" width="22" height="22" fill="currentColor" aria-hidden="true"><path d="M5 20h14v-2H5v2zM19 9h-4V3H9v6H5l7 7 7-7z"/></svg>`;

  showModal(el("div", { class: "modal-card" }, [
    el("img", { src: mem.dataUrl, alt: mem.caption || "Anı fotoğrafı", class: "viewer-photo" }),
    lbl ? el("div", { style: "margin-top:10px" }, el("span", { class: "level-tag", style: "background:var(--gold-container);color:var(--on-gold-container)", text: lbl })) : null,
    el("h2", { style: "margin:10px 0 4px;font-family:var(--font-display);font-size:22px", text: mem.caption || "Güzel bir anımız" }),
    el("p", { style: "margin:0 0 14px;font-size:13px;color:var(--text-muted)", text: meta }),
    el("div", { style: "display:flex;justify-content:space-around;align-items:center" }, [
      favBtn,
      downloadBtn,
      el("button", { type: "button", class: "btn-outline", text: "Düzenle", onClick: () => openAddEditMemoryModal(null, mem) }),
      el("button", {
        type: "button",
        class: "icon-btn danger",
        "aria-label": "Sil",
        text: "🗑",
        onClick: async () => {
          if (!state.coupleId) return;
          try {
            await deleteDoc(doc(db, "couples", state.coupleId, "memories", mem.id));
            closeModal();
            showToast("Fotoğraf ortak albümden kaldırıldı");
          } catch (_) {
            showToast("Fotoğraf silinemedi");
          }
        },
      }),
      el("button", { type: "button", class: "icon-btn", "aria-label": "Kapat", text: "✕", onClick: closeModal }),
    ]),
  ]));
}

function triggerAddPhoto(levelId) {
  state.pendingLevelId = levelId || null;
  const input = document.getElementById("memory-file-input");
  input.value = "";
  input.click();
}

function tickCounter() {
  if (!state.user || state.showSettings) return;
  const now = Date.now();
  const elapsed = calculateElapsed(state.settings.startMillis, now);
  const set = (id, val) => { const n = document.getElementById(id); if (n) n.textContent = String(val); };
  set("cnt-total-days", fmtNum(elapsed.totalDays));
  set("cnt-y", elapsed.years);
  set("cnt-mo", elapsed.months);
  set("cnt-d", elapsed.days);
  set("cnt-h", String(elapsed.hours).padStart(2, "0"));
  set("cnt-m", String(elapsed.minutes).padStart(2, "0"));
  set("cnt-s", String(elapsed.seconds).padStart(2, "0"));
  set("cnt-weeks", fmtNum(elapsed.totalWeeks));
  set("cnt-hours", fmtNum(elapsed.totalHours));

  const evaluated = evaluateLevels(now);
  const next = evaluated.find((l) => l.status === "locked");
  if (next) set("cnt-next-rem", fmtRemaining(next.remainingSeconds));
  document.querySelectorAll("[data-rem-id]").forEach((elNode) => {
    const target = evaluated.find((e) => e.level.id === elNode.getAttribute("data-rem-id"));
    if (target) elNode.textContent = fmtRemaining(target.remainingSeconds);
  });

  // Update active partner notes badge & live note countdowns/bars
  const activeNotes = getActiveNotes(now);
  const partnerActiveCount = activeNotes.filter((n) => n.authorId !== state.user.uid).length;
  const notesBadge = document.getElementById("nav-notes-badge");
  if (notesBadge) {
    if (partnerActiveCount > 0) {
      notesBadge.textContent = String(partnerActiveCount);
      notesBadge.classList.remove("hidden");
    } else {
      notesBadge.classList.add("hidden");
    }
  }

  let expiredVisible = false;
  document.querySelectorAll("[data-note-rem-id]").forEach((elNode) => {
    const noteId = elNode.getAttribute("data-note-rem-id");
    const note = state.notes.find((n) => n.id === noteId);
    if (!note || isNoteExpired(note, now)) {
      expiredVisible = true;
      return;
    }
    if (!isNotePermanent(note)) {
      const remSec = noteRemainingSeconds(note, now);
      const urgent = remSec <= 300;
      elNode.textContent = formatNoteCountdown(remSec);
      elNode.classList.toggle("urgent", urgent);
      const bar = document.querySelector(`[data-note-bar-id="${noteId}"]`);
      if (bar) {
        bar.style.width = `${noteProgressPct(note, now).toFixed(1)}%`;
        bar.classList.toggle("urgent", urgent);
      }
    }
  });
  if (expiredVisible && state.tab === "notes") {
    sweepExpiredNotes(now, true);
    render();
  } else {
    sweepExpiredNotes(now, false);
  }
}

// Listeners
document.querySelectorAll(".nav-item").forEach((btn) => {
  btn.addEventListener("click", () => {
    state.tab = btn.dataset.tab;
    state.showSettings = false;
    render();
    window.scrollTo({ top: 0, behavior: "smooth" });
  });
});

document.getElementById("memory-file-input").addEventListener("change", async (e) => {
  const file = e.target.files && e.target.files[0];
  e.target.value = "";
  if (!file) return;
  try {
    const dataUrl = await compressImageToLimit(file, 920, 0.74, 620000);
    openAddEditMemoryModal(dataUrl, null);
  } catch (err) {
    console.warn("Memory image error:", file.type, file.size, err);
    showToast((err && err.message) || "Fotoğraf işlenemedi");
  }
});

document.getElementById("cover-file-input").addEventListener("change", async (e) => {
  const file = e.target.files && e.target.files[0];
  e.target.value = "";
  if (!file || !state.coupleId) return;
  try {
    const dataUrl = await compressImageToLimit(file, 960, 0.72, 500000);
    await updateDoc(doc(db, "couples", state.coupleId), {
      coverPhotoDataUrl: dataUrl,
      updatedAt: serverTimestamp(),
    });
    showToast("Ortak kapak fotoğrafı güncellendi");
  } catch (err) {
    console.warn("Cover image error:", file.type, file.size, err);
    showToast((err && err.message) || "Kapak fotoğrafı yüklenemedi");
  }
});

async function init() {
  applyTheme();
  if (window.location.hash === "#notes") {
    state.tab = "notes";
  }
  window.addEventListener("hashchange", () => {
    if (window.location.hash === "#notes") {
      state.tab = "notes";
      state.showSettings = false;
      render();
    }
  });
  render();
  setInterval(tickCounter, 1000);

  try {
    await getRedirectResult(auth);
  } catch (err) {
    state.authError = mapAuthError(err);
  }

  onAuthStateChanged(auth, (user) => {
    state.authReady = true;
    if (user) {
      if (!state.user || state.user.uid !== user.uid) {
        startUserSession(user);
      } else {
        render();
      }
    } else {
      clearAllListeners();
      state.user = null;
      state.coupleId = "";
      state.memberUids = [];
      state.levels = [];
      state.memories = [];
      state.notes = [];
      state.noteReplies = [];
      state.openReplyNoteIds = {};
      state.coverDataUrl = null;
      render();
    }
  });

  if ("serviceWorker" in navigator) {
    navigator.serviceWorker.register("./sw.js").catch(() => {});
    navigator.serviceWorker.addEventListener("message", (event) => {
      if (event.data && event.data.type === "OPEN_TAB" && event.data.tab === "notes") {
        state.tab = "notes";
        state.showSettings = false;
        render();
      }
    });
  }
}

init();
