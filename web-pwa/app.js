(() => {
  "use strict";

  const DAY = 86400;
  const DB_NAME = "bizim_hikaye_pwa_db";
  const DB_VERSION = 1;
  const SETTINGS_KEY = "bizim_hikaye_settings_v1";
  const LEVELS_KEY = "bizim_hikaye_levels_v1";
  const TR = "tr-TR";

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

  function defaultStartMillis() {
    const d = new Date();
    d.setDate(d.getDate() - 45);
    d.setHours(20, 0, 0, 0);
    return d.getTime();
  }

  function defaultLevels() {
    return [
      { id: "lvl_spark", levelNumber: 1, title: "İlk Kıvılcım", requiredSeconds: 0, subtitle: "Hikayemizin başladığı o büyülü an", loveLetter: "Her güzel hikaye tek bir gülüşle, tek bir bakışla başlar. Bu uygulama seninle geçen her saniyeyi kutlamak ve biriktirdiğimiz anıları sonsuza dek saklamak için hazırlandı.", iconKey: "spark", isCustom: false, isClaimed: true, customNote: "" },
      { id: "lvl_day1", levelNumber: 2, title: "İlk Gün", requiredSeconds: 1 * DAY, subtitle: "Birlikte ilk 24 saatimiz", loveLetter: "İlk günümüzün heyecanı hâlâ aklımda. Dünyanın en sıradan anları bile seninle birlikte birden bire özel ve unutulmaz oldu.", iconKey: "sun", isCustom: false, isClaimed: true, customNote: "" },
      { id: "lvl_week1", levelNumber: 3, title: "İlk Hafta", requiredSeconds: 7 * DAY, subtitle: "Yedi gün boyunca hep aklımda", loveLetter: "Koskoca bir hafta geçti; ama sanki seni hep tanıyormuşum gibi. Her günüm senin mesajınla, sesinle ve sıcaklığınla güzelleşti.", iconKey: "petal", isCustom: false, isClaimed: true, customNote: "" },
      { id: "lvl_month1", levelNumber: 4, title: "İlk Ay", requiredSeconds: 30 * DAY, subtitle: "İlk 30 günlük tatlı alışkanlığım", loveLetter: "Bir ay oldu sevgilim. Bu kısacık sürede bile en sevdiğim alışkanlık, en güzel gülüş sebebi ve en huzurlu limanım olmayı başardın. İyi ki varsın!", iconKey: "moon", isCustom: false, isClaimed: false, customNote: "" },
      { id: "lvl_month2", levelNumber: 5, title: "İki Ay", requiredSeconds: 60 * DAY, subtitle: "İkimiz bir arada, ritmimiz aynı", loveLetter: "Altmış gün boyunca birbirimizi daha da yakından tanıdık. Şakalarımız, şarkılarımız ve sadece ikimizin anladığı küçük detaylar büyümeye başladı.", iconKey: "music", isCustom: false, isClaimed: false, customNote: "" },
      { id: "lvl_day100", levelNumber: 6, title: "100 Gün", requiredSeconds: 100 * DAY, subtitle: "Üç haneli ilk büyük dönüm noktası", loveLetter: "Tam yüz gün! Binlercesinin en tatlı provası. Bugüne kadar biriktirdiğimiz her fotoğraf, her kahkaha ve her sarılma kalbimin en özel yerinde.", iconKey: "crown", isCustom: false, isClaimed: false, customNote: "" },
      { id: "lvl_half_year", levelNumber: 7, title: "Yarım Yıl", requiredSeconds: 180 * DAY, subtitle: "Altı ay, iki mevsim, tek kalp", loveLetter: "Mevsimler değişti ama gözlerindeki ışık hiç değişmedi. Altı aydır en yakın arkadaşım, sırdaşım ve en güzel sevdam olduğun için teşekkür ederim.", iconKey: "flower", isCustom: false, isClaimed: false, customNote: "" },
      { id: "lvl_year1", levelNumber: 8, title: "İlk Yıldönümü", requiredSeconds: 365 * DAY, subtitle: "Dört mevsim boyunca el ele", loveLetter: "Bir tam yıl devirdik! İlk baharımız, yazımız, sonbaharımız ve kışımız seninle geçti. Her mevsimde en sevdiğim manzara hep senin gülüşündü.", iconKey: "star", isCustom: false, isClaimed: false, customNote: "" },
      { id: "lvl_day500", levelNumber: 9, title: "500 Gün", requiredSeconds: 500 * DAY, subtitle: "Beş yüz günün altın hatırası", loveLetter: "Beş yüz gündür her sabahıma anlam katan o güzel insanla aynı hikayeyi yazıyorum. Nice beş yüzlere, el ele ve hep gülümseyerek.", iconKey: "diamond", isCustom: false, isClaimed: false, customNote: "" },
      { id: "lvl_year2", levelNumber: 10, title: "İkinci Yıl", requiredSeconds: 730 * DAY, subtitle: "İki yılın sıcaklığı ve güveni", loveLetter: "İki yıl önce başlayan o kıvılcım artık koskoca bir yuva gibi sıcak. Seninle büyümek, gülmek ve geleceğe bakmak dünyanın en güzel duygusu.", iconKey: "ring", isCustom: false, isClaimed: false, customNote: "" },
      { id: "lvl_day1000", levelNumber: 11, title: "1000 Gün", requiredSeconds: 1000 * DAY, subtitle: "Dört haneli efsanevi yolculuk", loveLetter: "Bin günü geride bıraktık! Yüz binlerce mesaj, sayısız anı ve hâlâ ilk günkü gibi çarpan iki kalp. İyi ki benim hikayem sensin.", iconKey: "infinity", isCustom: false, isClaimed: false, customNote: "" },
      { id: "lvl_year5", levelNumber: 12, title: "Sonsuzluk", requiredSeconds: 1825 * DAY, subtitle: "Beş yıl ve ömürlük bir söz", loveLetter: "Beş yılın ardından geriye dönüp baktığımda gördüğüm tek şey sevgi, emek ve huzur. Bundan sonraki tüm seviyelerimiz sonsuzluğa açılsın.", iconKey: "trophy", isCustom: false, isClaimed: false, customNote: "" },
    ];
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

  // IndexedDB helpers for durable photo storage (far larger than localStorage)
  function openDb() {
    return new Promise((resolve, reject) => {
      const req = indexedDB.open(DB_NAME, DB_VERSION);
      req.onupgradeneeded = () => {
        const db = req.result;
        if (!db.objectStoreNames.contains("memories")) {
          db.createObjectStore("memories", { keyPath: "id", autoIncrement: true });
        }
        if (!db.objectStoreNames.contains("assets")) {
          db.createObjectStore("assets", { keyPath: "key" });
        }
      };
      req.onsuccess = () => resolve(req.result);
      req.onerror = () => reject(req.error);
    });
  }

  async function dbGetAllMemories() {
    const db = await openDb();
    return new Promise((resolve, reject) => {
      const tx = db.transaction("memories", "readonly");
      const req = tx.objectStore("memories").getAll();
      req.onsuccess = () => resolve((req.result || []).sort((a, b) => b.dateMillis - a.dateMillis));
      req.onerror = () => reject(req.error);
    });
  }

  async function dbSaveMemory(mem) {
    const db = await openDb();
    return new Promise((resolve, reject) => {
      const tx = db.transaction("memories", "readwrite");
      const store = tx.objectStore("memories");
      const req = mem.id ? store.put(mem) : store.add(mem);
      req.onsuccess = () => resolve(req.result);
      req.onerror = () => reject(req.error);
    });
  }

  async function dbDeleteMemory(id) {
    const db = await openDb();
    return new Promise((resolve, reject) => {
      const tx = db.transaction("memories", "readwrite");
      tx.objectStore("memories").delete(id);
      tx.oncomplete = () => resolve();
      tx.onerror = () => reject(tx.error);
    });
  }

  async function dbGetAsset(key) {
    const db = await openDb();
    return new Promise((resolve) => {
      const tx = db.transaction("assets", "readonly");
      const req = tx.objectStore("assets").get(key);
      req.onsuccess = () => resolve(req.result ? req.result.value : null);
      req.onerror = () => resolve(null);
    });
  }

  async function dbSetAsset(key, value) {
    const db = await openDb();
    return new Promise((resolve, reject) => {
      const tx = db.transaction("assets", "readwrite");
      const store = tx.objectStore("assets");
      if (value) store.put({ key, value });
      else store.delete(key);
      tx.oncomplete = () => resolve();
      tx.onerror = () => reject(tx.error);
    });
  }

  function compressImageFile(file, maxDim = 1400, quality = 0.85) {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onerror = () => reject(reader.error);
      reader.onload = () => {
        const img = new Image();
        img.onerror = () => reject(new Error("Görsel okunamadı"));
        img.onload = () => {
          let { width, height } = img;
          const scale = Math.min(1, maxDim / Math.max(width, height));
          width = Math.round(width * scale);
          height = Math.round(height * scale);
          const canvas = document.createElement("canvas");
          canvas.width = width;
          canvas.height = height;
          const ctx = canvas.getContext("2d");
          ctx.drawImage(img, 0, 0, width, height);
          resolve(canvas.toDataURL("image/jpeg", quality));
        };
        img.src = reader.result;
      };
      reader.readAsDataURL(file);
    });
  }

  // State
  const state = {
    tab: "home",
    showSettings: false,
    levelFilter: "all",
    albumFilter: "__ALL__",
    settings: loadSettings(),
    levels: loadLevels(),
    memories: [],
    coverDataUrl: null,
    pendingLevelId: null,
  };

  function loadSettings() {
    try {
      const raw = localStorage.getItem(SETTINGS_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        return {
          partnerOne: parsed.partnerOne || "Sen",
          partnerTwo: parsed.partnerTwo || "Ben",
          motto: parsed.motto || "Her geçen saniye, seninle daha güzel.",
          startMillis: Number(parsed.startMillis) || defaultStartMillis(),
          themeMode: parsed.themeMode || "system",
          hasCustomizedDate: Boolean(parsed.hasCustomizedDate),
        };
      }
    } catch (_) { /* ignore */ }
    return {
      partnerOne: "Sen",
      partnerTwo: "Ben",
      motto: "Her geçen saniye, seninle daha güzel.",
      startMillis: defaultStartMillis(),
      themeMode: "system",
      hasCustomizedDate: false,
    };
  }

  function saveSettings() {
    localStorage.setItem(SETTINGS_KEY, JSON.stringify(state.settings));
  }

  function loadLevels() {
    try {
      const raw = localStorage.getItem(LEVELS_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        if (Array.isArray(parsed) && parsed.length > 0) return parsed;
      }
    } catch (_) { /* ignore */ }
    const seed = defaultLevels();
    localStorage.setItem(LEVELS_KEY, JSON.stringify(seed));
    return seed;
  }

  function saveLevels() {
    localStorage.setItem(LEVELS_KEY, JSON.stringify(state.levels));
  }

  function applyTheme() {
    const mode = state.settings.themeMode;
    const prefersDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
    const isDark = mode === "dark" || (mode === "system" && prefersDark);
    document.documentElement.setAttribute("data-theme", isDark ? "dark" : "light");
    const themeMeta = document.querySelector('meta[name="theme-color"]');
    if (themeMeta) themeMeta.setAttribute("content", isDark ? "#1A1113" : "#822841");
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
    return new Date(ms).toLocaleDateString(TR, {
      day: "numeric",
      month: short ? "short" : "long",
      year: "numeric",
    });
  }

  function fmtTime(ms) {
    return new Date(ms).toLocaleTimeString(TR, { hour: "2-digit", minute: "2-digit" });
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

  function fmtNum(n) {
    return n.toLocaleString(TR);
  }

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
    toastTimer = setTimeout(() => t.classList.add("hidden"), 2500);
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
          onClick: async (e) => {
            e.stopPropagation();
            mem.isFavorite = !mem.isFavorite;
            await dbSaveMemory(mem);
            render();
          },
        }, el("span", { text: mem.isFavorite ? "♥" : "♡" })),
      ]),
      el("p", { class: "polaroid-caption", text: mem.caption || "Güzel bir anımız" }),
      el("p", { class: "polaroid-meta", text: meta }),
    ]);
  }

  function render() {
    const now = Date.now();
    const evaluated = evaluateLevels(now);
    const elapsed = calculateElapsed(state.settings.startMillis, now);
    const readyLevels = evaluated.filter((l) => l.status === "ready");
    const unlockedCount = evaluated.filter((l) => l.status === "unlocked").length;
    const current = [...evaluated].filter((l) => l.status !== "locked").pop() || evaluated[0];
    const nextLocked = evaluated.find((l) => l.status === "locked") || null;

    // Update bottom nav badge & active states
    const badge = document.getElementById("nav-ready-badge");
    if (readyLevels.length > 0) {
      badge.textContent = String(readyLevels.length);
      badge.classList.remove("hidden");
    } else {
      badge.classList.add("hidden");
    }
    const bottomNav = document.getElementById("bottom-nav");
    bottomNav.classList.toggle("hidden", state.showSettings);
    document.querySelectorAll(".nav-item").forEach((btn) => {
      btn.classList.toggle("active", btn.dataset.tab === state.tab);
    });

    const main = document.getElementById("main-content");
    main.innerHTML = "";

    // Remove existing FAB if present
    document.querySelectorAll(".fab").forEach((f) => f.remove());

    if (state.showSettings) {
      renderSettings(main, elapsed, unlockedCount, evaluated.length);
      return;
    }

    if (state.tab === "home") {
      renderHome(main, elapsed, evaluated, current, nextLocked, readyLevels, unlockedCount);
    } else if (state.tab === "levels") {
      renderLevels(main, evaluated);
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
    settingsBtn.innerHTML = '<svg viewBox="0 0 24 24"><path d="M19.14 12.94c.04-.31.06-.63.06-.94s-.02-.63-.06-.94l2.03-1.58a.49.49 0 00.12-.61l-1.92-3.32a.49.49 0 00-.59-.22l-2.39.96a7.02 7.02 0 00-1.62-.94l-.36-2.54a.484.484 0 00-.48-.41h-3.84a.484.484 0 00-.48.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96a.49.49 0 00-.59.22L2.74 8.87a.48.48 0 00.12.61l2.03 1.58c-.04.31-.06.63-.06.94s.02.63.06.94l-2.03 1.58a.49.49 0 00-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.48-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32a.48.48 0 00-.12-.61l-2.01-1.58zM12 15.6A3.6 3.6 0 1112 8.4a3.6 3.6 0 010 7.2z"/></svg>';

    root.appendChild(el("header", { class: "top-header" }, [
      el("div", {}, [
        el("h1", { class: "brand-title", text: "Bizim Hikaye" }),
        el("p", {
          class: "brand-sub",
          text: state.settings.hasCustomizedDate ? state.settings.motto : "Tarihinizi ayarlayıp hikayenizi başlatın",
        }),
      ]),
      settingsBtn,
    ]));

    // Hero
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

    // Live Counter Card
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

    // Ready-to-Claim Banner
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

    // Active Level Progress Card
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

    // Memories Strip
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

    // Filters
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
      el("button", { type: "button", class: `chip ${state.albumFilter === "__ALL__" ? "active" : ""}`, text: `Tümü (${state.memories.length})`, onClick: () => { state.albumFilter = "__ALL__"; render(); } }),
      el("button", { type: "button", class: `chip ${state.albumFilter === "__FAV__" ? "active" : ""}`, text: `♥ Favoriler (${favCount})`, onClick: () => { state.albumFilter = "__FAV__"; render(); } }),
      ...activeLvls.map((lvl) => el("button", {
        type: "button",
        class: `chip ${state.albumFilter === lvl.level.id ? "active" : ""}`,
        text: `Sv. ${lvl.level.levelNumber}`,
        onClick: () => { state.albumFilter = lvl.level.id; render(); },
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
        el("p", { style: "color:var(--text-muted);font-size:13px", text: "Galerinizden fotoğraf seçip notunuzu yazın. Tüm fotoğraflar Polaroid kartları gibi cihazınızda saklanır." }),
        el("button", { type: "button", class: "btn-primary btn-pill", text: "İlk Fotoğrafı Ekle", onClick: () => triggerAddPhoto(null) }),
      ]));
    } else {
      const grid = el("div", { class: "polaroid-grid" });
      list.forEach((mem, idx) => {
        const lbl = mem.levelId && byId[mem.levelId] ? `Sv. ${byId[mem.levelId].level.levelNumber}` : null;
        grid.appendChild(createPolaroid(mem, lbl, idx, (m) => openMemoryViewer(m, byId)));
      });
      root.appendChild(grid);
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
          el("p", { class: "brand-sub", text: "Tarih, isimler, kapak fotoğrafı ve görünüm" }),
        ]),
      ]),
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
              state.coverDataUrl = null;
              await dbSetAsset("cover", null);
              showToast("Varsayılan kapak görseline dönüldü");
              render();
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
        text: "Değişiklikleri Kaydet",
        onClick: () => {
          const [y, mo, d] = (dateInput.value || "").split("-").map(Number);
          const [hh, mm] = (timeInput.value || "00:00").split(":").map(Number);
          if (y && mo && d) {
            state.settings.startMillis = new Date(y, mo - 1, d, hh || 0, mm || 0, 0, 0).getTime();
          }
          state.settings.partnerOne = p1.value.trim() || "Sen";
          state.settings.partnerTwo = p2.value.trim() || "Ben";
          state.settings.motto = motto.value.trim() || "Her geçen saniye, seninle daha güzel.";
          state.settings.hasCustomizedDate = true;
          saveSettings();
          showToast("Hikaye bilgileriniz kaydedildi");
          state.showSettings = false;
          render();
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
        class: `chip ${state.settings.themeMode === m.id ? "active" : ""}`,
        text: m.label,
        onClick: () => {
          state.settings.themeMode = m.id;
          saveSettings();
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
    root.appendChild(el("p", { style: "text-align:center;font-size:12px;color:var(--text-muted);margin:0", text: "🔒 Tüm fotoğraflarınız ve notlarınız yalnızca bu cihazın tarayıcı hafızasında güvenle saklanır." }));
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

  function claimLevel(item) {
    const idx = state.levels.findIndex((l) => l.id === item.level.id);
    if (idx !== -1) {
      state.levels[idx].isClaimed = true;
      saveLevels();
    }
    render();
    openCelebrationModal(item);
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
      const alpha = Math.max(0, 1 - p);
      ctx.globalAlpha = alpha;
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
            state.levels = state.levels.filter((l) => l.id !== item.level.id);
            saveLevels();
            for (const m of state.memories) {
              if (m.levelId === item.level.id) {
                m.levelId = null;
                await dbSaveMemory(m);
              }
            }
            closeModal();
            showToast("Özel seviye silindi");
            render();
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
            onClick: () => {
              const target = state.levels.find((l) => l.id === item.level.id);
              if (target) { target.customNote = noteArea.value.trim(); saveLevels(); }
              showToast("Seviye notu kaydedildi");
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
          onClick: () => {
            const title = titleIn.value.trim();
            if (!title) { showToast("Lütfen seviye adı girin"); return; }
            const days = Math.max(0, Number(daysIn.value) || 0);
            state.levels.push({
              id: `custom_${Date.now()}`,
              levelNumber: state.levels.length + 1,
              title,
              requiredSeconds: days * DAY,
              subtitle: subIn.value.trim() || `${days}. gün özel anımız`,
              loveLetter: letterIn.value.trim() || "Bu özel günü birlikte kutlamak için sabırsızlanıyorum.",
              iconKey: iconSel.value,
              isCustom: true,
              isClaimed: false,
              customNote: "",
            });
            saveLevels();
            closeModal();
            showToast("Yeni özel seviye eklendi");
            render();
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
            const [y, mo, d] = (dateIn.value || "").split("-").map(Number);
            const dateMillis = y && mo && d ? new Date(y, mo - 1, d, 12, 0, 0).getTime() : Date.now();
            const record = {
              ...(existing ? { id: existing.id } : {}),
              dataUrl: dataUrl || existing.dataUrl,
              caption: captionIn.value.trim(),
              location: locIn.value.trim(),
              dateMillis,
              levelId: lvlSel.value || null,
              isFavorite: isFav,
            };
            await dbSaveMemory(record);
            state.memories = await dbGetAllMemories();
            state.pendingLevelId = null;
            closeModal();
            showToast(existing ? "Anı güncellendi" : "Anı albüme eklendi");
            render();
          },
        }),
      ]),
    ]));
  }

  function openMemoryViewer(mem, byId) {
    const lbl = mem.levelId && byId[mem.levelId] ? `Seviye ${byId[mem.levelId].level.levelNumber} · ${byId[mem.levelId].level.title}` : null;
    const meta = mem.location ? `${fmtDate(mem.dateMillis)} · ${mem.location}` : fmtDate(mem.dateMillis);
    const favBtn = el("button", {
      type: "button",
      class: "icon-btn",
      style: mem.isFavorite ? "color:var(--heart)" : "",
      text: mem.isFavorite ? "♥" : "♡",
      onClick: async () => {
        mem.isFavorite = !mem.isFavorite;
        await dbSaveMemory(mem);
        favBtn.textContent = mem.isFavorite ? "♥" : "♡";
        favBtn.style.color = mem.isFavorite ? "var(--heart)" : "";
        render();
      },
    });
    showModal(el("div", { class: "modal-card" }, [
      el("img", { src: mem.dataUrl, alt: mem.caption || "Anı fotoğrafı", class: "viewer-photo" }),
      lbl ? el("div", { style: "margin-top:10px" }, el("span", { class: "level-tag", style: "background:var(--gold-container);color:var(--on-gold-container)", text: lbl })) : null,
      el("h2", { style: "margin:10px 0 4px;font-family:var(--font-display);font-size:22px", text: mem.caption || "Güzel bir anımız" }),
      el("p", { style: "margin:0 0 14px;font-size:13px;color:var(--text-muted)", text: meta }),
      el("div", { style: "display:flex;justify-content:space-around;align-items:center" }, [
        favBtn,
        el("button", { type: "button", class: "btn-outline", text: "Düzenle", onClick: () => openAddEditMemoryModal(null, mem) }),
        el("button", {
          type: "button",
          class: "icon-btn danger",
          "aria-label": "Sil",
          text: "🗑",
          onClick: async () => {
            await dbDeleteMemory(mem.id);
            state.memories = await dbGetAllMemories();
            closeModal();
            showToast("Fotoğraf albümden kaldırıldı");
            render();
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

  // Live 1-second lightweight DOM ticker (no flicker!)
  function tickCounter() {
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
  }

  // Wire listeners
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
    if (!file) return;
    try {
      const dataUrl = await compressImageFile(file);
      openAddEditMemoryModal(dataUrl, null);
    } catch (_) {
      showToast("Fotoğraf yüklenemedi");
    }
  });

  document.getElementById("cover-file-input").addEventListener("change", async (e) => {
    const file = e.target.files && e.target.files[0];
    if (!file) return;
    try {
      const dataUrl = await compressImageFile(file, 1600, 0.86);
      state.coverDataUrl = dataUrl;
      await dbSetAsset("cover", dataUrl);
      showToast("Kapak fotoğrafı güncellendi");
      render();
    } catch (_) {
      showToast("Kapak fotoğrafı yüklenemedi");
    }
  });

  // Boot
  async function init() {
    applyTheme();
    try {
      state.memories = await dbGetAllMemories();
      state.coverDataUrl = await dbGetAsset("cover");
    } catch (_) {
      state.memories = [];
    }
    render();
    setInterval(tickCounter, 1000);

    if ("serviceWorker" in navigator) {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    }
  }

  init();
})();
