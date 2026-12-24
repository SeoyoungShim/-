(() => {
  "use strict";

  const STORAGE_PREFIX = "forest_of_hope_v1_";
  const PROFILE_KEY = STORAGE_PREFIX + "profile";
  const WORLD_W = 1480;
  const WORLD_H = 1040;

  const STAMP_LABELS = { STAR: "별빛", FLOWER: "들꽃", MOON: "초승달", HEART: "마음" };
  const STAMP_SYMBOLS = { STAR: "★", FLOWER: "❀", MOON: "☾", HEART: "♥" };
  const DOODLE_GLYPHS = { CAT: "(=^･ω･^=)", STAR: "✦", FLOWER: "✿", NONE: "" };

  const LANDMARKS = [
    { id: "signpost", title: "이정표", x: 690, y: 755, r: 85, dialogue: "빛나는 발자국을 따라 다리를 건너면 우체국이 나와요!", secret: false },
    { id: "lavender_patch", title: "빛나는 라벤더 꽃밭", x: 390, y: 665, r: 96, dialogue: "은은한 라벤더 향기가 나요. 오늘 하루도 정말 수고 많았어요.", secret: true },
    { id: "starlight_mushroom", title: "별빛 버섯", x: 1060, y: 690, r: 88, dialogue: "반짝이는 버섯을 발견했어요! 작은 행운이 찾아올 거예요.", secret: true },
    { id: "bridge", title: "달빛 나무다리", x: 760, y: 545, r: 105, dialogue: "달빛이 연못에 별처럼 흔들려요. 우체국이 아주 가까워요!", secret: false },
    { id: "wish_tree", title: "추억의 소원나무", x: 340, y: 355, r: 115, dialogue: "나뭇가지마다 친구와의 소중한 추억이 별빛처럼 걸려 있어요.", secret: true },
    { id: "firefly_grove", title: "숨겨진 반딧불이 동산", x: 1185, y: 385, r: 100, dialogue: "와…! 비밀의 반딧불이 동산을 찾았어요! 소원을 빌어볼까요?", secret: true },
    { id: "mailbox", title: "편지 우체통", x: 875, y: 310, r: 135, dialogue: "우체국 앞에 도착했어요! 빨간 우체통이 따뜻하게 빛나네요.", mailbox: true },
  ];

  // --- Safe helpers ---
  function randomCode() {
    const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    let out = "";
    const arr = new Uint8Array(8);
    if (window.crypto && crypto.getRandomValues) {
      crypto.getRandomValues(arr);
      for (let i = 0; i < 8; i++) out += chars[arr[i] % chars.length];
    } else {
      for (let i = 0; i < 8; i++) out += chars[Math.floor(Math.random() * chars.length)];
    }
    return out;
  }

  function encodePayload(obj) {
    const json = JSON.stringify(obj);
    const bytes = new TextEncoder().encode(json);
    let bin = "";
    bytes.forEach((b) => (bin += String.fromCharCode(b)));
    return btoa(bin).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
  }

  function decodePayload(str) {
    try {
      const b64 = str.replace(/-/g, "+").replace(/_/g, "/");
      const bin = atob(b64);
      const bytes = Uint8Array.from(bin, (c) => c.charCodeAt(0));
      return JSON.parse(new TextDecoder().decode(bytes));
    } catch {
      return null;
    }
  }

  function parseInviteCode(raw) {
    const trimmed = String(raw || "").trim();
    if (!trimmed) return "";
    const match = trimmed.match(/code=([A-Za-z0-9_-]+)/i);
    if (match) return match[1].toUpperCase();
    return trimmed.toUpperCase().replace(/[^A-Z0-9_-]/g, "").slice(0, 24);
  }

  function loadJson(key, fallback) {
    try {
      const val = localStorage.getItem(key);
      return val ? JSON.parse(val) : fallback;
    } catch {
      return fallback;
    }
  }

  function saveJson(key, value) {
    try {
      localStorage.setItem(key, JSON.stringify(value));
    } catch { /* ignore storage quota */ }
  }

  // --- Soft Web Audio Music Box ---
  class MusicBox {
    constructor() {
      this.ctx = null;
      this.enabled = true;
      this.timer = null;
      this.step = 0;
      this.melody = [523.25, 659.25, 783.99, 659.25, 587.33, 739.99, 880.0, 659.25];
    }

    ensureContext() {
      if (!this.ctx) {
        const AudioCtx = window.AudioContext || window.webkitAudioContext;
        if (AudioCtx) this.ctx = new AudioCtx();
      }
      if (this.ctx && this.ctx.state === "suspended") {
        this.ctx.resume().catch(() => {});
      }
    }

    playTone(freq, duration = 0.55, volume = 0.045) {
      if (!this.enabled) return;
      this.ensureContext();
      if (!this.ctx) return;
      const now = this.ctx.currentTime;
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = "sine";
      osc.frequency.setValueAtTime(freq, now);
      gain.gain.setValueAtTime(0.0001, now);
      gain.gain.exponentialRampToValueAtTime(volume, now + 0.025);
      gain.gain.exponentialRampToValueAtTime(0.0001, now + duration);
      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(now);
      osc.stop(now + duration + 0.04);
    }

    start() {
      if (this.timer || !this.enabled) return;
      this.timer = setInterval(() => {
        if (!this.enabled || document.hidden) return;
        this.playTone(this.melody[this.step % this.melody.length], 0.72, 0.032);
        this.step++;
      }, 1900);
    }

    setEnabled(val) {
      this.enabled = val;
      if (val) {
        this.start();
        this.playTone(783.99, 0.35, 0.05);
      } else if (this.timer) {
        clearInterval(this.timer);
        this.timer = null;
      }
    }

    sparkle() {
      this.playTone(783.99, 0.25, 0.055);
      setTimeout(() => this.playTone(1046.5, 0.38, 0.05), 95);
    }

    unfold() {
      this.playTone(523.25, 0.25, 0.05);
      setTimeout(() => this.playTone(659.25, 0.28, 0.05), 80);
      setTimeout(() => this.playTone(987.77, 0.5, 0.06), 160);
    }
  }

  const audio = new MusicBox();

  // --- App State ---
  const profile = loadJson(PROFILE_KEY, {
    myName: "숲속 친구",
    soundEnabled: true,
    activeCode: "HOPE7K3M",
  });
  audio.enabled = profile.soundEnabled !== false;

  const urlParams = new URLSearchParams(window.location.search);
  const urlCode = parseInviteCode(urlParams.get("code") || "");
  if (urlCode) {
    profile.activeCode = urlCode;
    saveJson(PROFILE_KEY, profile);
  }

  function loadForest(code) {
    const safeCode = parseInviteCode(code) || "HOPE7K3M";
    return loadJson(STORAGE_PREFIX + safeCode, {
      code: safeCode,
      title: "희망의 숲",
      letters: [],
      discovered: [],
    });
  }

  let forest = loadForest(profile.activeCode);

  // Merge letter/forest payload delivered via shareable URL hash (#data=...) — zero login!
  if (window.location.hash.startsWith("#data=")) {
    const payload = decodePayload(window.location.hash.slice(6));
    if (payload && payload.code) {
      forest = loadForest(payload.code);
      if (payload.title) forest.title = String(payload.title).slice(0, 60);
      if (Array.isArray(payload.letters)) {
        const existingIds = new Set(forest.letters.map((l) => l.id));
        payload.letters.forEach((l) => {
          if (l && l.id && !existingIds.has(l.id) && typeof l.body === "string") {
            forest.letters.push({
              id: String(l.id),
              senderName: String(l.senderName || "소중한 친구").slice(0, 40),
              recipientName: String(l.recipientName || profile.myName).slice(0, 40),
              body: String(l.body).slice(0, 2000),
              stampStyle: STAMP_LABELS[l.stampStyle] ? l.stampStyle : "STAR",
              paperTone: ["CREAM", "LAVENDER", "MOONLIGHT"].includes(l.paperTone) ? l.paperTone : "CREAM",
              doodleStyle: DOODLE_GLYPHS[l.doodleStyle] !== undefined ? l.doodleStyle : "CAT",
              createdAt: l.createdAt || Date.now(),
              isRead: false,
            });
          }
        });
      }
      profile.activeCode = forest.code;
      saveJson(PROFILE_KEY, profile);
      saveJson(STORAGE_PREFIX + forest.code, forest);
      try {
        history.replaceState(null, "", `?code=${encodeURIComponent(forest.code)}`);
      } catch { /* ignore on file:// origins */ }
    }
  }

  let currentScreen = "title";
  let currentLetter = null;
  let toastTimer = null;
  let draft = { stampStyle: "STAR", paperTone: "CREAM", doodleStyle: "CAT" };

  // --- DOM refs ---
  const $ = (id) => document.getElementById(id);
  const screens = {
    title: $("screen-title"),
    explore: $("screen-explore"),
    post: $("screen-post-office"),
    letter: $("screen-letter"),
    closing: $("screen-closing"),
  };

  function showToast(msg) {
    const el = $("toast");
    el.textContent = msg;
    el.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.add("hidden"), 3400);
  }

  function showScreen(name) {
    currentScreen = name;
    Object.entries(screens).forEach(([k, el]) => el.classList.toggle("active", k === name));
    if (name === "explore") {
      resizeWorldCanvas();
      $("forest-canvas").focus();
    }
    syncUiText();
  }

  function getUnreadLetters() {
    return forest.letters.filter((l) => !l.isRead);
  }

  function buildShareUrl() {
    const base = window.location.href.split(/[?#]/)[0];
    const sharePayload = {
      code: forest.code,
      title: forest.title,
      letters: forest.letters.slice(0, 6).map((l) => ({
        id: l.id,
        senderName: l.senderName,
        recipientName: l.recipientName,
        body: l.body,
        stampStyle: l.stampStyle,
        paperTone: l.paperTone,
        doodleStyle: l.doodleStyle,
        createdAt: l.createdAt,
      })),
    };
    const encoded = encodePayload(sharePayload);
    return `${base}?code=${encodeURIComponent(forest.code)}#data=${encoded}`;
  }

  function syncUiText() {
    const unread = getUnreadLetters();
    $("title-forest-label").textContent = `${forest.title} · ${forest.code}`;
    $("hud-forest-title").textContent = forest.title;
    $("post-forest-title").textContent = `${forest.title} 우체국`;
    $("invite-forest-name").textContent = forest.title;
    $("invite-code-display").textContent = forest.code;

    const secretTotal = LANDMARKS.filter((l) => l.secret).length;
    const secretFound = forest.discovered.filter((id) => LANDMARKS.some((l) => l.id === id && l.secret)).length;
    $("hud-secret-count").textContent = `비밀 ${secretFound}/${secretTotal}`;

    const chip = $("title-status-chip");
    if (unread.length > 0) {
      chip.textContent = "✦ 우체통에 친구의 편지가 도착해 있어요!";
      chip.classList.remove("hidden");
    } else if (urlCode) {
      chip.textContent = `✦ 초대장 도착 (${forest.code}) · 바로 숲속으로 들어가 볼까요?`;
      chip.classList.remove("hidden");
    } else {
      chip.classList.add("hidden");
    }

    $("explore-hint").classList.toggle("hidden", unread.length === 0);
    $("icon-sound-on").classList.toggle("hidden", !audio.enabled);
    $("icon-sound-off").classList.toggle("hidden", audio.enabled);
    $("checkbox-sound").checked = audio.enabled;

    renderPostOffice();
  }

  function renderPostOffice() {
    const unread = getUnreadLetters();
    const hero = $("post-hero-unread");
    if (unread.length > 0) {
      hero.classList.remove("hidden");
      $("post-hero-sender").textContent = `${unread[0].senderName}님의 따뜻한 마음이 도착했어요.`;
      hero.onclick = () => openLetter(unread[0]);
    } else {
      hero.classList.add("hidden");
    }

    $("archive-title").textContent = `우체통에 쌓인 마음 (${forest.letters.length})`;
    const unreadBadge = $("archive-unread-count");
    if (unread.length > 0) {
      unreadBadge.textContent = `새 편지 ${unread.length}통`;
      unreadBadge.classList.remove("hidden");
    } else {
      unreadBadge.classList.add("hidden");
    }

    const listEl = $("letter-list");
    listEl.textContent = "";

    if (forest.letters.length === 0) {
      const empty = document.createElement("div");
      empty.className = "empty-box";
      empty.textContent = "✦ 아직 도착한 새 편지가 없어요. 먼저 친구에게 따뜻한 마음을 남겨볼까요?";
      listEl.appendChild(empty);
      return;
    }

    const sorted = [...forest.letters].sort((a, b) => (b.createdAt || 0) - (a.createdAt || 0));
    sorted.forEach((letter) => {
      const item = document.createElement("div");
      item.className = "letter-item" + (letter.isRead ? "" : " unread");
      item.addEventListener("click", () => openLetter(letter));

      const main = document.createElement("div");
      main.className = "letter-item-main";

      const title = document.createElement("div");
      title.className = "letter-item-title";
      const label = document.createElement("span");
      label.textContent = `${letter.senderName}님의 편지 → ${letter.recipientName}`;
      title.appendChild(label);
      if (!letter.isRead) {
        const badge = document.createElement("span");
        badge.className = "new-pill";
        badge.textContent = "NEW";
        title.appendChild(badge);
      }

      const preview = document.createElement("div");
      preview.className = "letter-item-preview";
      preview.textContent = letter.isRead ? letter.body : "봉인을 열어 마음을 확인해 보세요.";

      const meta = document.createElement("div");
      meta.className = "letter-item-meta";
      const dateStr = new Date(letter.createdAt || Date.now()).toLocaleString("ko-KR", {
        month: "short", day: "numeric", hour: "2-digit", minute: "2-digit",
      });
      meta.textContent = `${dateStr} · ${STAMP_LABELS[letter.stampStyle] || "별빛"} 봉인`;

      main.appendChild(title);
      main.appendChild(preview);
      main.appendChild(meta);

      const seal = document.createElement("span");
      seal.textContent = STAMP_SYMBOLS[letter.stampStyle] || "★";
      seal.style.color = "#F6CE85";
      seal.style.fontSize = "20px";

      item.appendChild(main);
      item.appendChild(seal);
      listEl.appendChild(item);
    });
  }

  function openLetter(letter) {
    currentLetter = letter;
    if (!letter.isRead) {
      letter.isRead = true;
      saveJson(STORAGE_PREFIX + forest.code, forest);
    }
    audio.sparkle();
    $("letter-stage-sealed").classList.remove("hidden");
    $("letter-stage-open").classList.add("hidden");
    $("btn-letter-close").classList.add("hidden");
    $("reveal-seal").textContent = STAMP_SYMBOLS[letter.stampStyle] || "★";
    $("reveal-sender-hint").textContent = `보낸 친구: ${letter.senderName}`;

    const paper = $("letter-stage-open");
    paper.className = `parchment-card hidden paper-${letter.paperTone || "CREAM"}`;
    $("letter-doodle").textContent = DOODLE_GLYPHS[letter.doodleStyle] || "";
    $("letter-recipient").textContent = `${letter.recipientName}에게`;
    $("letter-body").textContent = letter.body;
    $("letter-stamp-label").textContent = `${forest.title} · ${STAMP_LABELS[letter.stampStyle] || "별빛"} 봉인`;
    $("letter-signature").textContent = `- 너의 친구, ${letter.senderName} - ♥`;

    showScreen("letter");
  }

  // --- Wire UI Events ---
  $("btn-enter-forest").addEventListener("click", () => {
    audio.start();
    audio.sparkle();
    showScreen("explore");
  });

  $("btn-sound-toggle").addEventListener("click", () => {
    profile.soundEnabled = !audio.enabled;
    audio.setEnabled(profile.soundEnabled);
    saveJson(PROFILE_KEY, profile);
    syncUiText();
  });

  $("btn-title-invite").addEventListener("click", () => openModal("modal-invite"));
  $("btn-post-invite").addEventListener("click", () => openModal("modal-invite"));
  $("btn-title-settings").addEventListener("click", () => openSettingsModal());
  $("btn-explore-menu").addEventListener("click", () => openSettingsModal());
  $("btn-settings-invite").addEventListener("click", () => { closeModal("modal-settings"); openModal("modal-invite"); });

  $("btn-post-back").addEventListener("click", () => showScreen("explore"));
  $("btn-post-explore").addEventListener("click", () => showScreen("explore"));
  $("btn-closing-confirm").addEventListener("click", () => { audio.sparkle(); showScreen("explore"); });

  const sealedStage = $("letter-stage-sealed");
  function unfoldLetter() {
    audio.unfold();
    sealedStage.classList.add("hidden");
    $("letter-stage-open").classList.remove("hidden");
    $("btn-letter-close").classList.remove("hidden");
  }
  sealedStage.addEventListener("click", unfoldLetter);
  sealedStage.addEventListener("keydown", (e) => {
    if (e.key === "Enter" || e.key === " ") { e.preventDefault(); unfoldLetter(); }
  });

  $("post-hero-unread").addEventListener("keydown", (e) => {
    if (e.key === "Enter" || e.key === " ") {
      e.preventDefault();
      const unread = getUnreadLetters();
      if (unread.length > 0) openLetter(unread[0]);
    }
  });

  $("btn-letter-close").addEventListener("click", () => { audio.sparkle(); showScreen("closing"); });
  $("btn-letter-close-top").addEventListener("click", () => showScreen("closing"));

  $("btn-open-write").addEventListener("click", () => openModal("modal-write"));

  document.querySelectorAll("[data-close]").forEach((el) => {
    el.addEventListener("click", () => closeModal(el.getAttribute("data-close")));
  });

  function openModal(id) { $(id).classList.remove("hidden"); }
  function closeModal(id) { $(id).classList.add("hidden"); }

  function openSettingsModal() {
    $("input-my-name").value = profile.myName;
    $("input-forest-title").value = forest.title;
    $("checkbox-sound").checked = audio.enabled;
    openModal("modal-settings");
  }

  $("btn-save-settings").addEventListener("click", () => {
    profile.myName = $("input-my-name").value.trim().slice(0, 40) || "숲속 친구";
    forest.title = $("input-forest-title").value.trim().slice(0, 60) || "희망의 숲";
    profile.soundEnabled = $("checkbox-sound").checked;
    audio.setEnabled(profile.soundEnabled);
    saveJson(PROFILE_KEY, profile);
    saveJson(STORAGE_PREFIX + forest.code, forest);
    closeModal("modal-settings");
    syncUiText();
    showToast("설정이 저장되었어요.");
  });

  function setupChips(containerId, key) {
    const container = $(containerId);
    container.querySelectorAll(".chip").forEach((btn) => {
      btn.addEventListener("click", () => {
        container.querySelectorAll(".chip").forEach((c) => c.classList.remove("active"));
        btn.classList.add("active");
        draft[key] = btn.getAttribute("data-value");
      });
    });
  }
  setupChips("chips-stamp", "stampStyle");
  setupChips("chips-paper", "paperTone");
  setupChips("chips-doodle", "doodleStyle");

  $("btn-send-letter").addEventListener("click", () => {
    const recipient = $("input-recipient").value.trim().slice(0, 40) || "소중한 친구";
    const body = $("input-body").value.trim().slice(0, 2000);
    if (!body) {
      showToast("편지 내용을 한 줄 이상 적어 주세요.");
      return;
    }
    const letter = {
      id: "ltr_" + Date.now() + "_" + Math.random().toString(36).slice(2, 6),
      senderName: profile.myName || "너의 친구",
      recipientName: recipient,
      body,
      stampStyle: draft.stampStyle,
      paperTone: draft.paperTone,
      doodleStyle: draft.doodleStyle,
      createdAt: Date.now(),
      isRead: false,
    };
    forest.letters.unshift(letter);
    saveJson(STORAGE_PREFIX + forest.code, forest);
    $("input-body").value = "";
    closeModal("modal-write");
    audio.sparkle();
    syncUiText();
    showToast("따뜻한 편지를 우체통에 넣었어요! 초대 링크를 복사해 친구에게 보내보세요.");
  });

  $("btn-copy-link").addEventListener("click", async () => {
    const link = buildShareUrl();
    try {
      await navigator.clipboard.writeText(link);
      showToast("초대 링크를 복사했어요! 친구에게 바로 보내보세요.");
    } catch {
      window.prompt("아래 초대 링크를 복사해 주세요:", link);
    }
  });

  $("btn-share-link").addEventListener("click", async () => {
    const link = buildShareUrl();
    if (navigator.share) {
      try {
        await navigator.share({
          title: `${forest.title} · FOREST OF HOPE`,
          text: `가장 소중한 마음이 머무는 '${forest.title}'으로 초대해요!`,
          url: link,
        });
        return;
      } catch { /* user cancelled */ }
    }
    $("btn-copy-link").click();
  });

  $("btn-join-code").addEventListener("click", () => {
    const raw = $("input-join-code").value;
    if (raw.includes("#data=")) {
      window.location.href = raw;
      return;
    }
    const code = parseInviteCode(raw);
    if (!code) {
      showToast("올바른 초대 코드를 입력해 주세요.");
      return;
    }
    profile.activeCode = code;
    forest = loadForest(code);
    saveJson(PROFILE_KEY, profile);
    closeModal("modal-invite");
    syncUiText();
    showToast(`초대 코드 ${code} 숲으로 이동했어요.`);
  });

  $("btn-new-forest").addEventListener("click", () => {
    const newCode = randomCode();
    profile.activeCode = newCode;
    forest = { code: newCode, title: "희망의 숲", letters: [], discovered: [] };
    saveJson(PROFILE_KEY, profile);
    saveJson(STORAGE_PREFIX + newCode, forest);
    syncUiText();
    showToast(`새로운 희망의 숲(${newCode})이 열렸어요!`);
  });

  // --- Ambient Firefly Canvases (Title, Post, Letter, Closing) ---
  const fxCanvases = Array.from(document.querySelectorAll(".fx-canvas")).map((canvas) => {
    const mode = canvas.getAttribute("data-fx");
    const count = mode === "letter" ? 28 : 22;
    const seeds = Array.from({ length: count }, (_, i) => ({
      x: ((i * 73 + 17) % 97) / 97,
      y: ((i * 41 + 29) % 89) / 89,
      r: 2 + ((i * 19 + 7) % 13) / 4,
      s: 0.6 + (i % 5) * 0.2,
      p: i * 1.37,
      petal: (mode === "title" || mode === "letter" || mode === "closing") && i % 4 === 0,
    }));
    return { canvas, ctx: canvas.getContext("2d"), seeds };
  });

  function renderFx(t) {
    for (const fx of fxCanvases) {
      const parent = fx.canvas.parentElement;
      if (!parent.classList.contains("active")) continue;
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      const w = parent.clientWidth;
      const h = parent.clientHeight;
      if (!w || !h) continue;
      if (fx.canvas.width !== Math.round(w * dpr) || fx.canvas.height !== Math.round(h * dpr)) {
        fx.canvas.width = Math.round(w * dpr);
        fx.canvas.height = Math.round(h * dpr);
      }
      const ctx = fx.ctx;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      ctx.clearRect(0, 0, w, h);

      for (const s of fx.seeds) {
        const cx = s.x * w + Math.sin(t * s.s + s.p) * 24;
        const cy = s.y * h + Math.cos(t * s.s * 0.8 + s.p) * 20;
        const pulse = 0.35 + 0.65 * ((Math.sin(t * (1.8 + s.s) + s.p) + 1) / 2);
        if (s.petal) {
          ctx.save();
          ctx.translate(cx, cy);
          ctx.rotate(t * 0.7 + s.p);
          ctx.fillStyle = `rgba(232, 165, 196, ${0.35 + pulse * 0.4})`;
          ctx.beginPath();
          ctx.ellipse(0, 0, s.r * 1.6, s.r * 0.8, 0, 0, Math.PI * 2);
          ctx.fill();
          ctx.restore();
        } else {
          const g = ctx.createRadialGradient(cx, cy, 0, cx, cy, s.r * 4.2);
          g.addColorStop(0, `rgba(246, 206, 133, ${0.72 * pulse})`);
          g.addColorStop(1, "rgba(246, 206, 133, 0)");
          ctx.fillStyle = g;
          ctx.beginPath();
          ctx.arc(cx, cy, s.r * 4.2, 0, Math.PI * 2);
          ctx.fill();
          ctx.fillStyle = `rgba(246, 235, 217, ${0.9 * pulse})`;
          ctx.beginPath();
          ctx.arc(cx, cy, s.r * 0.75, 0, Math.PI * 2);
          ctx.fill();
        }
      }
    }
  }

  // --- Playable 2D Forest Exploration Engine ---
  const worldCanvas = $("forest-canvas");
  const wctx = worldCanvas.getContext("2d");

  const player = { x: 720, y: 835, fx: 0, fy: -1, walk: 0, moving: false };
  const keys = new Set();
  const joy = { dx: 0, dy: 0, active: false };
  let isRunning = false;
  let nearby = null;
  let trail = [];
  let lastStepDist = 0;

  function resizeWorldCanvas() {
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    const w = worldCanvas.clientWidth || window.innerWidth;
    const h = worldCanvas.clientHeight || window.innerHeight;
    worldCanvas.width = Math.round(w * dpr);
    worldCanvas.height = Math.round(h * dpr);
    wctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  }
  window.addEventListener("resize", resizeWorldCanvas);

  function isAnyModalOpen() {
    return ["modal-write", "modal-invite", "modal-settings"].some((id) => !$(id).classList.contains("hidden"));
  }

  window.addEventListener("keydown", (e) => {
    if (currentScreen !== "explore" || isAnyModalOpen()) return;
    if (["ArrowUp", "ArrowDown", "ArrowLeft", "ArrowRight", " "].includes(e.key)) e.preventDefault();
    keys.add(e.key.toLowerCase());
    if ((e.key === "e" || e.key === "E" || e.key === "Enter" || e.key === " ") && nearby) {
      if (nearby.mailbox) showScreen("post");
      else {
        $("dialogue-content").textContent = nearby.dialogue;
        audio.sparkle();
      }
    }
  });
  window.addEventListener("keyup", (e) => keys.delete(e.key.toLowerCase()));

  // Mobile Virtual Joystick
  const joyEl = $("joystick");
  const joyKnob = $("joystick-knob");
  const MAX_JOY = 38;

  function updateJoy(clientX, clientY) {
    const rect = joyEl.getBoundingClientRect();
    const dx = clientX - (rect.left + rect.width / 2);
    const dy = clientY - (rect.top + rect.height / 2);
    const dist = Math.hypot(dx, dy);
    const cx = dist > MAX_JOY ? (dx / dist) * MAX_JOY : dx;
    const cy = dist > MAX_JOY ? (dy / dist) * MAX_JOY : dy;
    joyKnob.style.transform = `translate(${cx}px, ${cy}px)`;
    joy.dx = cx / MAX_JOY;
    joy.dy = cy / MAX_JOY;
  }

  joyEl.addEventListener("pointerdown", (e) => {
    joy.active = true;
    joyEl.setPointerCapture(e.pointerId);
    updateJoy(e.clientX, e.clientY);
  });
  joyEl.addEventListener("pointermove", (e) => {
    if (joy.active) updateJoy(e.clientX, e.clientY);
  });
  function resetJoy() {
    joy.active = false;
    joy.dx = 0;
    joy.dy = 0;
    joyKnob.style.transform = "translate(0px, 0px)";
  }
  joyEl.addEventListener("pointerup", resetJoy);
  joyEl.addEventListener("pointercancel", resetJoy);

  const runBtn = $("btn-run");
  runBtn.addEventListener("pointerdown", () => { isRunning = true; runBtn.classList.add("active"); });
  runBtn.addEventListener("pointerup", () => { isRunning = false; runBtn.classList.remove("active"); });
  runBtn.addEventListener("pointercancel", () => { isRunning = false; runBtn.classList.remove("active"); });

  $("btn-interact").addEventListener("click", () => {
    if (!nearby) return;
    if (nearby.mailbox) {
      audio.sparkle();
      showScreen("post");
    } else {
      $("dialogue-content").textContent = nearby.dialogue;
      audio.sparkle();
    }
  });

  function updateExplore(dt) {
    if (isAnyModalOpen()) {
      player.moving = false;
      return;
    }
    let dx = joy.dx;
    let dy = joy.dy;
    if (keys.has("w") || keys.has("arrowup")) dy -= 1;
    if (keys.has("s") || keys.has("arrowdown")) dy += 1;
    if (keys.has("a") || keys.has("arrowleft")) dx -= 1;
    if (keys.has("d") || keys.has("arrowright")) dx += 1;

    const mag = Math.hypot(dx, dy);
    player.moving = mag > 0.12;
    if (player.moving) {
      const nx = dx / Math.max(1, mag);
      const ny = dy / Math.max(1, mag);
      const speed = (isRunning || keys.has("shift")) ? 295 : 195;
      const tx = Math.max(135, Math.min(WORLD_W - 135, player.x + nx * speed * dt));
      const ty = Math.max(255, Math.min(WORLD_H - 95, player.y + ny * speed * dt));

      const inPondY = ty >= 495 && ty <= 600;
      const onBridge = tx >= 690 && tx <= 840;
      const blocked = inPondY && !onBridge && tx >= 430 && tx <= 1060;

      const px = player.x;
      const py = player.y;
      player.x = tx;
      if (!blocked) player.y = ty;
      player.fx = nx;
      player.fy = ny;
      player.walk += dt * (isRunning ? 13 : 9);

      lastStepDist += Math.hypot(player.x - px, player.y - py);
      if (lastStepDist >= 34) {
        lastStepDist = 0;
        trail.push({ x: player.x, y: player.y + 18, a: 0.9 });
        if (trail.length > 14) trail.shift();
      }
    }

    trail = trail.map((d) => ({ ...d, a: d.a - dt * 0.42 })).filter((d) => d.a > 0.05);

    let closest = null;
    let best = Infinity;
    for (const lm of LANDMARKS) {
      const d = Math.hypot(player.x - lm.x, player.y - lm.y);
      if (d <= lm.r && d < best) { closest = lm; best = d; }
    }

    const hasUnread = getUnreadLetters().length > 0;
    if (closest && (!nearby || nearby.id !== closest.id)) {
      $("dialogue-content").textContent = (closest.mailbox && hasUnread)
        ? "누군가 너에게 마음을 보냈어. 편지를 열어볼까?"
        : closest.dialogue;
      if (closest.secret && !forest.discovered.includes(closest.id)) {
        forest.discovered.push(closest.id);
        saveJson(STORAGE_PREFIX + forest.code, forest);
        audio.sparkle();
        syncUiText();
      }
    }
    nearby = closest;

    const promptEl = $("interact-prompt");
    if (nearby) {
      promptEl.classList.remove("hidden");
      if (nearby.mailbox) {
        $("interact-prompt-text").textContent = hasUnread ? "누군가 너에게 마음을 보냈어." : "우체국에 도착했어요!";
        $("btn-interact").textContent = hasUnread ? "편지를 열어볼까?" : "우체통 살펴보기";
      } else {
        $("interact-prompt-text").textContent = nearby.title;
        $("btn-interact").textContent = "살펴보기";
      }
    } else {
      promptEl.classList.add("hidden");
    }
  }

  function drawExplore(t) {
    const viewW = worldCanvas.clientWidth || window.innerWidth;
    const viewH = worldCanvas.clientHeight || window.innerHeight;
    const camX = Math.max(0, Math.min(Math.max(0, WORLD_W - viewW), player.x - viewW / 2));
    const camY = Math.max(0, Math.min(Math.max(0, WORLD_H - viewH), player.y - viewH / 2));
    const c = wctx;

    c.fillStyle = "#17182F";
    c.fillRect(0, 0, viewW, viewH);

    c.save();
    c.translate(-camX, -camY);

    // Sky gradient
    const sky = c.createLinearGradient(0, 0, 0, WORLD_H);
    sky.addColorStop(0, "#17182F");
    sky.addColorStop(0.24, "#51416F");
    sky.addColorStop(0.45, "#294B3C");
    sky.addColorStop(1, "#142921");
    c.fillStyle = sky;
    c.fillRect(0, 0, WORLD_W, WORLD_H);

    // Moon
    const mg = c.createRadialGradient(1120, 105, 20, 1120, 105, 160);
    mg.addColorStop(0, "rgba(196, 214, 232, 0.42)");
    mg.addColorStop(1, "rgba(196, 214, 232, 0)");
    c.fillStyle = mg;
    c.beginPath(); c.arc(1120, 105, 160, 0, Math.PI * 2); c.fill();
    c.fillStyle = "#F6EBD9";
    c.beginPath(); c.arc(1120, 105, 42, 0, Math.PI * 2); c.fill();

    // Distant castle silhouette
    c.fillStyle = "#28264A";
    c.fillRect(460, 130, 70, 95);
    c.beginPath(); c.moveTo(455, 132); c.lineTo(495, 75); c.lineTo(535, 132); c.closePath(); c.fill();
    c.fillRect(525, 152, 44, 75);
    c.beginPath(); c.moveTo(520, 154); c.lineTo(547, 106); c.lineTo(574, 154); c.closePath(); c.fill();

    // Twinkling stars
    for (let i = 0; i < 48; i++) {
      const sx = (i * 197 + 43) % WORLD_W;
      const sy = (i * 71 + 19) % 210;
      const tw = 0.35 + 0.65 * ((Math.sin(t * (1.5 + (i % 4) * 0.5) + i) + 1) / 2);
      c.fillStyle = i % 3 === 0 ? `rgba(246,206,133,${tw})` : `rgba(196,214,232,${tw})`;
      c.beginPath(); c.arc(sx, sy, i % 5 === 0 ? 3.2 : 2, 0, Math.PI * 2); c.fill();
    }

    // Winding path
    c.fillStyle = "#3E3B56";
    c.beginPath();
    c.moveTo(645, WORLD_H);
    c.bezierCurveTo(655, 845, 700, 675, 710, 540);
    c.bezierCurveTo(715, 445, 765, 385, 785, 285);
    c.lineTo(905, 285);
    c.bezierCurveTo(885, 395, 825, 460, 820, 540);
    c.bezierCurveTo(815, 695, 775, 860, 795, WORLD_H);
    c.closePath();
    c.fill();

    // Pond
    const pg = c.createLinearGradient(410, 0, 1080, 0);
    pg.addColorStop(0, "#1E375C"); pg.addColorStop(0.5, "#2E4D7A"); pg.addColorStop(1, "#1E375C");
    c.fillStyle = pg;
    c.beginPath(); c.ellipse(745, 549, 335, 54, 0, 0, Math.PI * 2); c.fill();

    // Wooden bridge
    c.fillStyle = "#5D3E32";
    c.fillRect(695, 488, 140, 122);
    c.strokeStyle = "#3D2720"; c.lineWidth = 2;
    for (let p = 0; p < 9; p++) { c.beginPath(); c.moveTo(698, 496 + p * 13); c.lineTo(832, 496 + p * 13); c.stroke(); }
    c.fillStyle = "#7D5747";
    c.fillRect(691, 482, 10, 134); c.fillRect(829, 482, 10, 134);

    // Guiding golden footsteps
    const steps = [[718,795],[742,742],[730,685],[758,628],[762,558],[785,462],[812,405],[842,355]];
    steps.forEach(([x, y], i) => {
      const pulse = 0.28 + 0.72 * ((Math.sin(t * 3 - i * 0.7) + 1) / 2);
      const sg = c.createRadialGradient(x, y, 0, x, y, 26);
      sg.addColorStop(0, `rgba(246,206,133,${0.6 * pulse})`);
      sg.addColorStop(1, "rgba(246,206,133,0)");
      c.fillStyle = sg; c.beginPath(); c.arc(x, y, 26, 0, Math.PI * 2); c.fill();
      c.fillStyle = `rgba(246,206,133,${0.85 * pulse})`;
      c.beginPath(); c.ellipse(x, y, 6, 9, 0, 0, Math.PI * 2); c.fill();
    });

    // Dynamic player trail
    for (const d of trail) {
      c.fillStyle = `rgba(246,206,133,${d.a * 0.65})`;
      c.beginPath(); c.arc(d.x, d.y, 6, 0, Math.PI * 2); c.fill();
    }

    // Trees
    const trees = [[180,310],[165,520],[185,760],[260,900],[1290,290],[1320,540],[1295,790],[1190,910],[535,285],[1080,275],[430,845],[980,840]];
    for (const [tx, ty] of trees) {
      c.fillStyle = "#47332A"; c.fillRect(tx - 10, ty - 24, 20, 52);
      c.fillStyle = "#142921"; c.beginPath(); c.arc(tx, ty - 42, 48, 0, Math.PI * 2); c.fill();
      c.fillStyle = "#294B3C"; c.beginPath(); c.arc(tx - 16, ty - 54, 42, 0, Math.PI * 2); c.fill();
      c.fillStyle = "#3E6F57"; c.beginPath(); c.arc(tx + 16, ty - 58, 36, 0, Math.PI * 2); c.fill();
    }

    // Landmarks
    // Wish tree
    c.fillStyle = "#543C32"; c.fillRect(322, 319, 36, 70);
    c.fillStyle = "#294B3C"; c.beginPath(); c.arc(340, 287, 68, 0, Math.PI * 2); c.fill();
    c.fillStyle = "rgba(168,155,203,0.45)"; c.beginPath(); c.arc(368, 269, 42, 0, Math.PI * 2); c.fill();
    [[-44,-34],[42,-44],[4,-18]].forEach(([ox, oy], idx) => {
      const ly = 355 + oy + Math.sin(t * 2 + idx) * 3;
      c.fillStyle = "rgba(242,166,73,0.45)"; c.beginPath(); c.arc(340 + ox, ly, 16, 0, Math.PI * 2); c.fill();
      c.fillStyle = "#F6CE85"; c.fillRect(335 + ox, ly - 7, 10, 14);
    });

    // Lavender patch
    for (let i = 0; i < 12; i++) {
      const fx = 390 + Math.cos(i * 1.1) * (20 + (i % 3) * 18);
      const fy = 665 + Math.sin(i * 1.3) * (12 + (i % 2) * 16);
      c.fillStyle = i % 2 === 0 ? "#A89BCB" : "#E8A5C4";
      c.beginPath(); c.arc(fx, fy, 8, 0, Math.PI * 2); c.fill();
      c.fillStyle = "#F6CE85"; c.beginPath(); c.arc(fx, fy, 2.5, 0, Math.PI * 2); c.fill();
    }

    // Starlight mushroom
    c.fillStyle = "#F6EBD9"; c.fillRect(1051, 686, 18, 34);
    c.fillStyle = "#E8A5C4"; c.beginPath(); c.arc(1060, 686, 30, Math.PI, 0); c.fill();
    c.fillStyle = "#F6CE85"; c.beginPath(); c.arc(1048, 675, 4, 0, Math.PI * 2); c.fill();

    // Firefly grove
    for (let i = 0; i < 6; i++) {
      const a = t * 1.4 + i * Math.PI / 3;
      c.fillStyle = "#F6CE85";
      c.beginPath(); c.arc(1185 + Math.cos(a) * 32, 371 + Math.sin(a * 1.5) * 18, 4.5, 0, Math.PI * 2); c.fill();
    }

    // Signpost
    c.fillStyle = "#5A3D31"; c.fillRect(685, 729, 10, 46);
    c.fillStyle = "#7C5544"; c.fillRect(662, 721, 56, 24);

    // Post Office cottage
    const cg = c.createRadialGradient(790, 260, 10, 790, 260, 220);
    cg.addColorStop(0, "rgba(242,166,73,0.42)"); cg.addColorStop(1, "rgba(242,166,73,0)");
    c.fillStyle = cg; c.beginPath(); c.arc(790, 260, 220, 0, Math.PI * 2); c.fill();
    c.fillStyle = "#6B4C3E"; c.fillRect(682, 196, 216, 118);
    c.fillStyle = "#473640";
    c.beginPath(); c.moveTo(656, 206); c.lineTo(790, 106); c.lineTo(924, 206); c.closePath(); c.fill();
    c.fillStyle = "#F6CE85";
    c.beginPath(); c.arc(790, 164, 18, 0, Math.PI * 2); c.fill();
    c.fillRect(708, 236, 30, 34); c.fillRect(842, 236, 30, 34);
    c.fillStyle = "#4F342A"; c.fillRect(764, 246, 52, 68);
    c.fillStyle = "#F6CE85"; c.fillRect(770, 216, 40, 26);

    // Vintage red mailbox
    c.fillStyle = "#473129"; c.fillRect(883, 301, 10, 40);
    c.fillStyle = "#C94A4A"; c.fillRect(868, 261, 40, 44);
    c.fillStyle = "#F6EBD9"; c.fillRect(877, 284, 22, 14);
    if (getUnreadLetters().length > 0) {
      const ey = 225 + Math.sin(t * 3.4) * 8;
      const eg = c.createRadialGradient(888, ey, 2, 888, ey, 36);
      eg.addColorStop(0, "rgba(246,206,133,0.75)"); eg.addColorStop(1, "rgba(246,206,133,0)");
      c.fillStyle = eg; c.beginPath(); c.arc(888, ey, 36, 0, Math.PI * 2); c.fill();
      c.fillStyle = "#F6EBD9"; c.fillRect(870, ey - 12, 36, 24);
      c.fillStyle = "#C94A4A"; c.beginPath(); c.arc(888, ey + 2, 4, 0, Math.PI * 2); c.fill();
    }

    // Explorer character
    const bob = player.moving ? Math.abs(Math.sin(player.walk)) * -6 : Math.sin(t * 2.5) * -2;
    const cx = player.x;
    const cy = player.y + bob;
    c.fillStyle = "rgba(9,11,23,0.45)";
    c.beginPath(); c.ellipse(player.x, player.y + 24, 20, 7, 0, 0, Math.PI * 2); c.fill();
    c.fillStyle = "#4A342F";
    c.fillRect(cx - 12, cy + 8, 10, 14); c.fillRect(cx + 2, cy + 8, 10, 14);
    c.fillStyle = "#F6EBD9";
    c.beginPath(); c.moveTo(cx - 15, cy - 18); c.lineTo(cx + 15, cy - 18); c.lineTo(cx + 21, cy + 12); c.lineTo(cx - 21, cy + 12); c.closePath(); c.fill();
    c.strokeStyle = "#6B422E"; c.lineWidth = 3;
    c.beginPath(); c.moveTo(cx - 13, cy - 16); c.lineTo(cx + 13, cy + 3); c.stroke();
    c.fillStyle = "#825036"; c.fillRect(cx + 5, cy - 2, 15, 12);
    c.fillStyle = "#33262A";
    c.beginPath(); c.arc(cx, cy - 36, 23, 0, Math.PI * 2); c.fill();
    if (player.fy >= -0.25) {
      c.fillStyle = "#FDE8DA"; c.beginPath(); c.arc(cx + player.fx * 2, cy - 34, 15, 0, Math.PI * 2); c.fill();
      c.fillStyle = "#3A2422";
      c.beginPath(); c.arc(cx - 5 + player.fx * 3, cy - 33, 2.8, 0, Math.PI * 2); c.fill();
      c.beginPath(); c.arc(cx + 5 + player.fx * 3, cy - 33, 2.8, 0, Math.PI * 2); c.fill();
      c.fillStyle = "rgba(232,165,196,0.7)";
      c.beginPath(); c.arc(cx - 9 + player.fx * 3, cy - 28, 3.6, 0, Math.PI * 2); c.fill();
      c.beginPath(); c.arc(cx + 9 + player.fx * 3, cy - 28, 3.6, 0, Math.PI * 2); c.fill();
    }
    c.fillStyle = "#F6CE85"; c.beginPath(); c.arc(cx + 13, cy - 46, 3.5, 0, Math.PI * 2); c.fill();

    // Ambient forest fireflies
    for (let i = 0; i < 24; i++) {
      const fx = ((i * 173 + 90) % WORLD_W) + Math.sin(t * 0.9 + i) * 32;
      const fy = ((i * 127 + 160) % WORLD_H) + Math.cos(t * 0.7 + i) * 26;
      const a = 0.25 + 0.75 * ((Math.sin(t * 2.2 + i * 1.3) + 1) / 2);
      c.fillStyle = `rgba(246,206,133,${a})`;
      c.beginPath(); c.arc(fx, fy, 3.2, 0, Math.PI * 2); c.fill();
    }

    c.restore();
  }

  // Main animation loop
  let lastTs = performance.now();
  function frame(now) {
    const dt = Math.min(0.05, (now - lastTs) / 1000);
    lastTs = now;
    const t = now / 1000;
    renderFx(t);
    if (currentScreen === "explore") {
      updateExplore(dt);
      drawExplore(t);
    }
    requestAnimationFrame(frame);
  }

  syncUiText();
  requestAnimationFrame(frame);
})();
