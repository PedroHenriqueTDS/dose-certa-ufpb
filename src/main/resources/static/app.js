const state = {
  userId: "",
  token: "",
  page: "overview",
  reminders: [],
  doses: [],
  pendingDoseActions: [],
  installPrompt: null,
  reminderPoll: null,
  prescriptionUrl: null,
};

const SESSION_STORAGE_KEY = "dosecerta.session.v1";

const pageMeta = {
  overview: { title: "Visão geral", kicker: "DoseCerta" },
  doses: { title: "Agenda de doses", kicker: "Sua rotina" },
  reminders: { title: "Lembretes", kicker: "Organização" },
  prescription: { title: "Receita fixada", kicker: "Documento privado" },
  profile: { title: "Perfil", kicker: "Minha conta" },
};

const $ = (selector, context = document) => context.querySelector(selector);
const $$ = (selector, context = document) => [...context.querySelectorAll(selector)];

const loginScreen = $("#login-screen");
const appShell = $("#app-shell");
const loginForm = $("#login-form");
const registerForm = $("#register-form");
const userInput = $("#user-id");
const pinInput = $("#pin");
const togglePin = $("#toggle-pin");
const sidebar = $("#sidebar");

function activateAuthTab(name) {
  const registerSelected = name === "register";
  const loginTab = $("#tab-login");
  const registerTab = $("#tab-register");
  loginTab.classList.toggle("active", !registerSelected);
  registerTab.classList.toggle("active", registerSelected);
  loginTab.setAttribute("aria-selected", String(!registerSelected));
  registerTab.setAttribute("aria-selected", String(registerSelected));
  loginTab.tabIndex = registerSelected ? -1 : 0;
  registerTab.tabIndex = registerSelected ? 0 : -1;
  $("#login-panel").hidden = registerSelected;
  $("#register-panel").hidden = !registerSelected;
  $("#login-title").textContent = registerSelected ? "Criar sua conta" : "Acesse sua conta";
  $("#login-description").textContent = registerSelected
    ? "Escolha um identificador e um PIN para acessar o DoseCerta."
    : "Entre ou crie uma conta para organizar sua rotina.";
  $("#login-message").classList.remove("visible");
  $("#register-message").classList.remove("visible");
}

[["#tab-login", "login"], ["#tab-register", "register"]].forEach(([selector, name]) => {
  $(selector).addEventListener("click", () => activateAuthTab(name));
  $(selector).addEventListener("keydown", (event) => {
    if (!["ArrowLeft", "ArrowRight", "Home", "End"].includes(event.key)) return;
    event.preventDefault();
    const next = event.key === "Home" ? "login" : event.key === "End" ? "register"
      : name === "login" ? "register" : "login";
    activateAuthTab(next);
    $(next === "login" ? "#tab-login" : "#tab-register").focus();
  });
});

async function requestApi(path, options = {}) {
  const { responseType, ...fetchOptions } = options;
  const headers = new Headers(options.headers || {});
  if (state.token) headers.set("Authorization", `Bearer ${state.token}`);
  if (fetchOptions.body && !(fetchOptions.body instanceof FormData)) headers.set("Content-Type", "application/json");

  let response;
  try {
    response = await fetch(`/api/v1${path}`, { ...fetchOptions, headers });
  } catch {
    throw new Error("Não foi possível conectar à API. Verifique se o DoseCerta está em execução.");
  }
  if (response.status === 204) return null;
  if (responseType === "blob" && response.ok) return response.blob();

  const contentType = response.headers.get("content-type") || "";
  const payload = contentType.includes("application/json") ? await response.json() : await response.text();
  if (!response.ok) {
    const message = typeof payload === "object" && payload !== null
      ? payload.erro || payload.message
      : payload;
    const error = new Error(message || `A solicitação falhou (${response.status}).`);
    error.status = response.status;
    throw error;
  }
  return payload;
}

function openOfflineDatabase() {
  return new Promise((resolve, reject) => {
    const request = indexedDB.open("dosecerta-offline", 1);
    request.onupgradeneeded = () => {
      const db = request.result;
      if (!db.objectStoreNames.contains("operations")) db.createObjectStore("operations", { keyPath: "id" });
      if (!db.objectStoreNames.contains("keys")) db.createObjectStore("keys");
    };
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error);
  });
}

function idbRequest(request) {
  return new Promise((resolve, reject) => {
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error);
  });
}

async function offlineEncryptionKey(db) {
  let key = await idbRequest(db.transaction("keys", "readonly").objectStore("keys").get("aes-gcm-key"));
  if (key) return key;
  const generatedKey = await crypto.subtle.generateKey({ name: "AES-GCM", length: 256 }, false, ["encrypt", "decrypt"]);
  const transaction = db.transaction("keys", "readwrite");
  const store = transaction.objectStore("keys");
  key = await idbRequest(store.get("aes-gcm-key"));
  if (!key) {
    store.put(generatedKey, "aes-gcm-key");
    key = generatedKey;
  }
  return key;
}

async function encryptOfflineOperation(operation, id) {
  const db = await openOfflineDatabase();
  const key = await offlineEncryptionKey(db);
  const iv = crypto.getRandomValues(new Uint8Array(12));
  const plaintext = new TextEncoder().encode(JSON.stringify(operation));
  const ciphertext = await crypto.subtle.encrypt({ name: "AES-GCM", iv }, key, plaintext);
  await idbRequest(db.transaction("operations", "readwrite").objectStore("operations").put({ id, iv, ciphertext }));
  db.close();
}

async function readOfflineOperations() {
  const db = await openOfflineDatabase();
  const transaction = db.transaction(["operations", "keys"], "readonly");
  const entriesRequest = idbRequest(transaction.objectStore("operations").getAll());
  const keyRequest = idbRequest(transaction.objectStore("keys").get("aes-gcm-key"));
  const [entries, key] = await Promise.all([entriesRequest, keyRequest]);
  if (!key) { db.close(); return []; }
  const operations = [];
  for (const entry of entries) {
    try {
      const plaintext = await crypto.subtle.decrypt({ name: "AES-GCM", iv: entry.iv }, key, entry.ciphertext);
      operations.push({ id: entry.id, ...JSON.parse(new TextDecoder().decode(plaintext)) });
    } catch { /* ignore unreadable entries and preserve them for investigation */ }
  }
  db.close();
  return operations;
}

async function removeOfflineOperation(id) {
  const db = await openOfflineDatabase();
  await idbRequest(db.transaction("operations", "readwrite").objectStore("operations").delete(id));
  db.close();
}

async function queueDoseCompletion(doseId) {
  const existing = await readOfflineOperations();
  const prior = existing.find((operation) => operation.patientId === state.userId && operation.doseId === Number(doseId));
  if (prior) return prior;
  const operation = {
    patientId: state.userId,
    doseId: Number(doseId),
    recordedAt: new Date().toISOString(),
    status: "pending",
    reason: "",
  };
  const id = crypto.randomUUID?.() || `${Date.now()}-${Math.random()}`;
  await encryptOfflineOperation(operation, id);
  return { id, ...operation };
}

async function loadPendingDoseActions() {
  try {
    state.pendingDoseActions = (await readOfflineOperations()).filter((operation) => operation.patientId === state.userId);
  } catch {
    state.pendingDoseActions = [];
  }
  updateConnectionStatus();
}

function overlayPendingDoseActions() {
  for (const operation of state.pendingDoseActions) {
    const dose = state.doses.find((item) => item.id === operation.doseId);
    if (!dose) continue;
    dose.status = "CONCLUIDA";
    dose.horarioTomado = operation.recordedAt;
    dose.syncState = operation.status;
    dose.syncReason = operation.reason;
  }
}

async function synchronizePendingDoseActions() {
  if (!state.token || !navigator.onLine) return;
  const operations = state.pendingDoseActions.filter((operation) => operation.status === "pending");
  if (!operations.length) return;
  for (const operation of operations) {
    try {
      await requestApi(`/doses/${operation.doseId}/concluir`, { method: "PATCH" });
      await removeOfflineOperation(operation.id);
    } catch (error) {
      if (error.status === 400) {
        try {
          const serverDoses = await requestApi("/doses");
          if (serverDoses.some((dose) => dose.id === operation.doseId && dose.status === "CONCLUIDA")) {
            await removeOfflineOperation(operation.id);
            continue;
          }
        } catch { /* keep queued while the API is unreachable */ }
      }
      if ([400, 403, 404].includes(error.status)) {
        operation.status = "conflict";
        operation.reason = error.status === 404 ? "Dose não encontrada no servidor." : "Servidor não confirmou a conclusão.";
        await encryptOfflineOperation(operation, operation.id);
      }
    }
  }
  await loadPendingDoseActions();
  await loadDoses();
  updateConnectionStatus();
}

function updateConnectionStatus() {
  const banner = $("#connection-status");
  if (!banner) return;
  const offline = !navigator.onLine;
  const pending = state.pendingDoseActions.filter((operation) => operation.status === "pending").length;
  const conflicts = state.pendingDoseActions.filter((operation) => operation.status === "conflict").length;
  const messages = [];
  if (offline) messages.push("Sem conexão. A confirmação de doses será sincronizada quando a internet voltar.");
  if (pending) messages.push(`${pending} ${pending === 1 ? "ação pendente" : "ações pendentes"} de sincronização.`);
  if (conflicts) messages.push(`${conflicts} ${conflicts === 1 ? "conflito precisa" : "conflitos precisam"} de revisão.`);
  banner.hidden = messages.length === 0;
  $("#connection-status-text").textContent = messages.join(" ");
  const standalone = window.matchMedia("(display-mode: standalone)").matches || navigator.standalone === true;
  document.querySelectorAll("[data-install-app]").forEach((button) => { button.hidden = standalone; });
}

if ("serviceWorker" in navigator) {
  navigator.serviceWorker.register("/service-worker.js").catch(() => {});
}
window.addEventListener("online", () => {
  updateConnectionStatus();
  synchronizePendingDoseActions();
});
window.addEventListener("offline", updateConnectionStatus);
window.addEventListener("beforeinstallprompt", (event) => {
  event.preventDefault();
  state.installPrompt = event;
  updateConnectionStatus();
});
window.addEventListener("appinstalled", () => {
  state.installPrompt = null;
  updateConnectionStatus();
  showToast("DoseCerta instalado neste dispositivo.");
});
async function installDoseCerta() {
  if (state.installPrompt) {
    try {
      await state.installPrompt.prompt();
      const choice = await state.installPrompt.userChoice;
      state.installPrompt = null;
      if (choice?.outcome === "accepted") showToast("Instalação do DoseCerta iniciada.");
      updateConnectionStatus();
      return;
    } catch {
      state.installPrompt = null;
    }
  }

  const userAgent = navigator.userAgent;
  const isAppleMobile = /iPhone|iPad|iPod/i.test(userAgent)
    || (navigator.platform === "MacIntel" && navigator.maxTouchPoints > 1);
  const isAndroid = /Android/i.test(userAgent);
  const guidance = isAppleMobile
    ? "No Safari, toque em Compartilhar e escolha Adicionar à Tela de Início. Este endereço local usa HTTP, então recursos de instalação e uso offline podem ficar limitados."
    : isAndroid
      ? "No Chrome, abra o menu ⋮ e escolha Instalar app ou Adicionar à tela inicial. Este endereço local usa HTTP; para instalar como PWA e usar o modo offline, o DoseCerta precisa ser publicado em HTTPS."
      : "Abra o menu do navegador e procure Instalar app ou Adicionar à tela inicial. Este endereço local usa HTTP; a instalação PWA completa e o modo offline precisam de HTTPS.";
  $("#install-help-text").textContent = guidance;
  $("#install-help").showModal();
}

document.querySelectorAll("[data-install-app]").forEach((button) => {
  button.addEventListener("click", installDoseCerta);
});
$("#close-install-help").addEventListener("click", () => $("#install-help").close());

function setFieldError(input, message) {
  input.setAttribute("aria-invalid", message ? "true" : "false");
  $(`#${input.id.replace("user-id", "user").replace("pin", "pin")}-error`).textContent = message;
}

function clearLoginErrors() {
  setFieldError(userInput, "");
  setFieldError(pinInput, "");
  $("#login-message").classList.remove("visible");
}

function initials(value) {
  const cleaned = value.trim();
  if (!cleaned) return "U";
  return cleaned.slice(0, 2).toUpperCase();
}

function firstName(value) {
  const clean = value.trim().split(/[.\s_-]/)[0];
  return clean ? clean.charAt(0).toUpperCase() + clean.slice(1) : "usuário";
}

function greeting() {
  const hour = new Date().getHours();
  if (hour < 12) return "Bom dia";
  if (hour < 18) return "Boa tarde";
  return "Boa noite";
}

function updateUserInterface() {
  const shortName = firstName(state.userId);
  const avatarText = initials(state.userId);
  $("#sidebar-user").textContent = state.userId;
  $("#topbar-user").textContent = shortName;
  $("#welcome-user").textContent = shortName;
  $("#user-avatar").textContent = avatarText;
  $("#topbar-avatar").textContent = avatarText;
  $("#profile-avatar").textContent = avatarText;
  $("#profile-name").textContent = state.userId;
  $("#profile-id").textContent = state.userId;
  $("#prescription-owner").textContent = state.userId;
  $("#overview-title").firstChild.textContent = `${greeting()}, `;
  $("#current-date").textContent = new Intl.DateTimeFormat("pt-BR", {
    weekday: "long",
    day: "2-digit",
    month: "long",
    year: "numeric",
  }).format(new Date());
}

function showToast(message) {
  const toast = $("#global-message");
  toast.textContent = message;
  toast.classList.add("visible");
  window.clearTimeout(showToast.timer);
  showToast.timer = window.setTimeout(() => toast.classList.remove("visible"), 3200);
}

function navigate(page, updateHash = true) {
  if (!state.userId || !pageMeta[page]) return;
  state.page = page;

  $$(".page").forEach((section) => {
    const active = section.id === `page-${page}`;
    section.hidden = !active;
    section.classList.toggle("active-page", active);
  });

  $$("[data-nav]").forEach((link) => {
    const active = link.dataset.nav === page;
    link.classList.toggle("active", active);
    if (active) link.setAttribute("aria-current", "page");
    else link.removeAttribute("aria-current");
  });

  $("#page-title").textContent = pageMeta[page].title;
  $("#page-kicker").textContent = pageMeta[page].kicker;
  document.title = `${pageMeta[page].title} · DoseCerta`;
  if (updateHash) history.replaceState(null, "", `#${page}`);
  requestAnimationFrame(() => $(`#page-${page} h2`)?.focus({ preventScroll: true }));
}

async function startSession(userId, token, persist = true) {
  state.userId = userId.trim();
  state.token = token;
  if (persist) saveSession(state.userId, token);
  loginScreen.hidden = true;
  appShell.hidden = false;
  updateUserInterface();
  const requestedPage = window.location.hash.slice(1);
  navigate(pageMeta[requestedPage] ? requestedPage : "overview", false);
  await loadPendingDoseActions();
  await loadPinnedPrescription();
  await loadDoses();
  await loadReminders();
  await synchronizePendingDoseActions();
  window.clearInterval(state.reminderPoll);
  state.reminderPoll = window.setInterval(processDueReminders, 20000);
}

async function loadPinnedPrescription() {
  resetPrescription();
  try {
    const recipe = await requestApi(`/receitas/paciente/${encodeURIComponent(state.userId)}/fixada`);
    if (recipe.urlImagem) {
      const image = new Image();
      image.onload = () => {
        $("#prescription-empty").hidden = true;
        $("#prescription-preview").hidden = false;
        $("#prescription-image").src = recipe.urlImagem;
        $("#open-image").href = recipe.urlImagem;
        $("#file-name").textContent = "Receita fixada";
        $("#file-size").textContent = "Imagem vinculada";
        $("#overview-prescription-status").textContent = "Disponível";
      };
      image.src = recipe.urlImagem;
      return;
    }
    const blob = await requestApi(
      `/receitas/paciente/${encodeURIComponent(state.userId)}/fixada/imagem`,
      { responseType: "blob" },
    );
    state.prescriptionUrl = URL.createObjectURL(blob);
    const image = $("#prescription-image");
    image.onload = () => {
      $("#prescription-empty").hidden = true;
      $("#prescription-preview").hidden = false;
      $("#file-name").textContent = "Receita fixada";
      $("#file-size").textContent = recipe.dataUpload
        ? `Enviada em ${new Intl.DateTimeFormat("pt-BR").format(new Date(recipe.dataUpload))}`
        : "Imagem protegida";
      $("#open-image").href = state.prescriptionUrl;
      $("#overview-prescription-status").textContent = "Disponível";
    };
    image.src = state.prescriptionUrl;
  } catch (error) {
    if (error.status !== 404) showToast(error.message);
  }
}

function endSession() {
  if (state.prescriptionUrl) URL.revokeObjectURL(state.prescriptionUrl);
  state.userId = "";
  state.token = "";
  state.page = "overview";
  state.reminders = [];
  state.pendingDoseActions = [];
  window.clearInterval(state.reminderPoll);
  state.reminderPoll = null;
  state.prescriptionUrl = null;
  clearSavedSession();
  loginForm.reset();
  $("#hide-medication").checked = true;
  renderReminders();
  resetPrescription();
  appShell.hidden = true;
  loginScreen.hidden = false;
  history.replaceState(null, "", window.location.pathname);
  document.title = "DoseCerta";
  userInput.focus();
  updateConnectionStatus();
}

function saveSession(userId, token) {
  try {
    sessionStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify({ userId, token }));
  } catch {
    // The current page session still works if browser storage is unavailable.
  }
}

function clearSavedSession() {
  try {
    sessionStorage.removeItem(SESSION_STORAGE_KEY);
  } catch {
    // No stored session is available to clear when browser storage is disabled.
  }
}

async function restoreSession() {
  let savedSession;
  try {
    const serialized = sessionStorage.getItem(SESSION_STORAGE_KEY);
    if (!serialized) return;
    savedSession = JSON.parse(serialized);
  } catch {
    clearSavedSession();
    return;
  }

  if (!savedSession?.userId || !savedSession?.token) {
    clearSavedSession();
    return;
  }

  state.userId = String(savedSession.userId);
  state.token = savedSession.token;
  try {
    await requestApi("/doses");
    await startSession(state.userId, state.token, false);
  } catch (error) {
    state.userId = "";
    state.token = "";
    if (error.status === 401) {
      clearSavedSession();
      const message = $("#login-message");
      message.textContent = "Sua sessão expirou. Entre novamente.";
      message.classList.add("visible");
    } else {
      showToast(error.message);
    }
  }
}

loginForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  clearLoginErrors();

  const userId = userInput.value.trim();
  const pin = pinInput.value.trim();
  let valid = true;

  if (!/^\d+$/.test(userId) || !Number.isSafeInteger(Number(userId)) || Number(userId) < 1) {
    setFieldError(userInput, "Informe o identificador numérico do paciente.");
    valid = false;
  }

  if (!/^\d{4}$/.test(pin)) {
    setFieldError(pinInput, "O PIN deve conter exatamente 4 números.");
    valid = false;
  }

  if (!valid) {
    const message = $("#login-message");
    message.textContent = "Revise os campos destacados para acessar sua conta.";
    message.classList.add("visible");
    (userId.length < 3 ? userInput : pinInput).focus();
    return;
  }

  const submitButton = loginForm.querySelector('[type="submit"]');
  submitButton.disabled = true;
  try {
    const result = await requestApi("/auth/login", {
      method: "POST",
      body: JSON.stringify({ userId: Number(userId), pin }),
    });
    if (!result?.token) throw new Error("A API não retornou um token de acesso.");
    await startSession(userId, result.token);
  } catch (error) {
    const message = $("#login-message");
    message.textContent = error.message;
    message.classList.add("visible");
  } finally {
    submitButton.disabled = false;
  }
});

registerForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const identifier = $("#register-user-id").value.trim();
  const pin = $("#register-pin").value.trim();
  const pinConfirm = $("#register-pin-confirm").value.trim();
  const consentimento = $("#register-consent").checked;
  const message = $("#register-message");
  message.classList.remove("visible");

  let errorText = "";
  if (!/^\d+$/.test(identifier) || !Number.isSafeInteger(Number(identifier)) || Number(identifier) < 1) {
    errorText = "Escolha um identificador numérico positivo.";
  } else if (!/^\d{4}$/.test(pin)) {
    errorText = "O PIN deve conter exatamente 4 números.";
  } else if (pin !== pinConfirm) {
    errorText = "Os PINs não coincidem.";
  } else if (!consentimento) {
    errorText = "Leia e concorde com o aviso de privacidade antes de criar a conta.";
  }
  if (errorText) {
    message.textContent = errorText;
    message.classList.add("visible");
    return;
  }

  const submitButton = registerForm.querySelector('[type="submit"]');
  submitButton.disabled = true;
  registerForm.setAttribute("aria-busy", "true");
  try {
    await requestApi("/auth/register", {
      method: "POST",
      body: JSON.stringify({ userId: Number(identifier), pin, consentimento: true }),
    });
    registerForm.reset();
    userInput.value = identifier;
    pinInput.value = "";
    activateAuthTab("login");
    $("#login-message").textContent = "Conta criada. Entre com seu identificador e PIN.";
    $("#login-message").classList.add("visible");
    pinInput.focus();
  } catch (error) {
    message.textContent = error.message;
    message.classList.add("visible");
  } finally {
    submitButton.disabled = false;
    registerForm.removeAttribute("aria-busy");
  }
});

["#register-pin", "#register-pin-confirm", "#current-pin", "#new-pin", "#new-pin-confirm", "#delete-pin"].forEach((selector) => {
  $(selector).addEventListener("input", (event) => {
    event.currentTarget.value = event.currentTarget.value.replace(/\D/g, "").slice(0, 4);
  });
});

$("#change-pin-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const pinAtual = $("#current-pin").value.trim();
  const novoPin = $("#new-pin").value.trim();
  const confirmarPin = $("#new-pin-confirm").value.trim();
  const message = $("#change-pin-message");
  message.classList.remove("visible");

  let errorText = "";
  if (!/^\d{4}$/.test(pinAtual) || !/^\d{4}$/.test(novoPin)) {
    errorText = "Informe PINs válidos de 4 números.";
  } else if (novoPin !== confirmarPin) {
    errorText = "A confirmação do novo PIN não coincide.";
  } else if (pinAtual === novoPin) {
    errorText = "O novo PIN deve ser diferente do atual.";
  }
  if (errorText) {
    message.textContent = errorText;
    message.classList.add("visible");
    return;
  }

  const form = event.currentTarget;
  const submitButton = form.querySelector('[type="submit"]');
  submitButton.disabled = true;
  form.setAttribute("aria-busy", "true");
  try {
    await requestApi("/auth/pin", {
      method: "PATCH",
      body: JSON.stringify({ pinAtual, novoPin }),
    });
    form.reset();
    endSession();
    $("#login-message").textContent = "PIN alterado com sucesso. Entre novamente com o novo PIN.";
    $("#login-message").classList.add("visible");
  } catch (error) {
    message.textContent = error.message;
    message.classList.add("visible");
  } finally {
    submitButton.disabled = false;
    form.removeAttribute("aria-busy");
  }
});

$("#delete-account-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const pin = $("#delete-pin").value.trim();
  const confirmado = $("#delete-confirm").checked;
  const message = $("#delete-account-message");
  message.classList.remove("visible");

  if (!/^\d{4}$/.test(pin)) {
    message.textContent = "Digite seu PIN de 4 dígitos para confirmar.";
    message.classList.add("visible");
    return;
  }
  if (!confirmado) {
    message.textContent = "Marque a confirmação de exclusão permanente.";
    message.classList.add("visible");
    return;
  }

  const form = event.currentTarget;
  const submitButton = form.querySelector('[type="submit"]');
  submitButton.disabled = true;
  form.setAttribute("aria-busy", "true");
  try {
    await requestApi("/auth/account", {
      method: "DELETE",
      body: JSON.stringify({ pin }),
    });
    form.reset();
    try { indexedDB.deleteDatabase("dosecerta-offline"); } catch {}
    endSession();
    $("#login-message").textContent = "Conta e todos os seus dados foram excluídos permanentemente.";
    $("#login-message").classList.add("visible");
  } catch (error) {
    message.textContent = error.message;
    message.classList.add("visible");
  } finally {
    submitButton.disabled = false;
    form.removeAttribute("aria-busy");
  }
});

pinInput.addEventListener("input", () => {
  pinInput.value = pinInput.value.replace(/\D/g, "").slice(0, 4);
});

togglePin.addEventListener("click", () => {
  const showing = pinInput.type === "text";
  pinInput.type = showing ? "password" : "text";
  togglePin.setAttribute("aria-label", showing ? "Mostrar PIN" : "Ocultar PIN");
  $("use", togglePin).setAttribute("href", showing ? "#icon-eye" : "#icon-eye-off");
});

$$("[data-nav]").forEach((link) => {
  link.addEventListener("click", (event) => {
    event.preventDefault();
    navigate(link.dataset.nav);
  });
});

$$("[data-go]").forEach((button) => {
  button.addEventListener("click", () => navigate(button.dataset.go));
});

$("#collapse-sidebar").addEventListener("click", () => {
  const collapsed = sidebar.classList.toggle("collapsed");
  $("#collapse-sidebar").setAttribute("aria-label", collapsed ? "Expandir menu" : "Recolher menu");
  $("#collapse-sidebar").setAttribute("aria-expanded", String(!collapsed));
});

$("#logout-button").addEventListener("click", endSession);
$("#mobile-logout").addEventListener("click", endSession);
$("#profile-logout").addEventListener("click", endSession);

window.addEventListener("hashchange", () => {
  const page = window.location.hash.slice(1);
  if (state.userId && pageMeta[page]) navigate(page, false);
});

function localDateParts(dateValue) {
  const [year, month, day] = dateValue.split("-").map(Number);
  return new Date(year, month - 1, day);
}

function renderReminders() {
  const list = $("#reminders-list");
  const activeCount = state.reminders.filter((reminder) => !reminder.notified).length;
  $("#reminder-count").textContent = activeCount;
  $("#overview-reminder-count").textContent = activeCount;
  $("#overview-reminder-label").textContent =
    activeCount === 1 ? "lembrete programado" : "lembretes programados";

  if (!state.reminders.length) {
    list.innerHTML = `
      <div class="list-empty">
        <span><svg><use href="#icon-clock"></use></svg></span>
        <strong>Nenhum lembrete por aqui</strong>
        <p>Os lembretes salvos na sua conta aparecerão aqui.</p>
      </div>`;
    return;
  }

  list.innerHTML = state.reminders
    .sort((a, b) => a.timestamp - b.timestamp)
    .map((reminder) => {
      const date = localDateParts(reminder.date);
      const month = new Intl.DateTimeFormat("pt-BR", { month: "short" })
        .format(date)
        .replace(".", "");
      return `
        <article class="reminder-item">
          <div class="reminder-date">
            <strong>${String(date.getDate()).padStart(2, "0")}</strong>
            <small>${month}</small>
          </div>
          <div class="reminder-copy">
            <strong>${escapeHtml(reminder.medication)}</strong>
            <small>${reminder.time} · ${reminder.notified ? "aviso exibido" : "programado"}</small>
          </div>
          ${reminder.private ? '<span class="privacy-pill">Nome oculto</span>' : ""}
          <button class="remove-reminder" type="button" data-remove-reminder="${reminder.id}" aria-label="Remover lembrete de ${escapeHtml(reminder.medication)}">×</button>
        </article>`;
    })
    .join("");
}

async function loadReminders() {
  try {
    const records = await requestApi("/notificacoes");
    state.reminders = records.map((item) => {
      const dateTime = item.horarioAgendado;
      return {
        id: String(item.id), medication: item.nomeMedicamento || "Lembrete de medicamento",
        date: dateTime.slice(0, 10), time: dateTime.slice(11, 16), timestamp: new Date(dateTime).getTime(),
        private: item.ocultarNome, notified: item.notificada, message: item.mensagemTelaBloqueio,
      };
    });
    renderReminders();
  } catch (error) {
    $("#reminders-list").innerHTML = `<div class="list-empty"><strong>${escapeHtml(error.message)}</strong><p>Não foi possível carregar seus lembretes.</p></div>`;
  }
}

async function processDueReminders() {
  if (!state.token || document.hidden) return;
  const due = state.reminders.filter((reminder) => !reminder.notified && reminder.timestamp <= Date.now());
  for (const reminder of due) {
    try {
      const result = await requestApi(`/notificacoes/${reminder.id}/notificada`, { method: "PATCH" });
      if (!result.marcadaAgora) continue;
      let delivered = false;
      if ("Notification" in window && Notification.permission === "granted") {
        try {
          new Notification("DoseCerta", { body: reminder.private ? "Hora da sua medicacao - DoseCerta" : `Hora de tomar: ${reminder.medication}`, tag: `dosecerta-${reminder.id}` });
          delivered = true;
        } catch { /* use in-app alert when the browser rejects a system notification */ }
      }
      if (!delivered) {
        showToast(reminder.private ? "Hora da sua medicacao - DoseCerta" : `Hora de tomar: ${reminder.medication}`);
      }
      reminder.notified = true;
    } catch (error) {
      showToast(error.message);
    }
  }
  if (due.length) renderReminders();
}

$("#enable-reminder-alerts").addEventListener("click", async () => {
  if (!("Notification" in window)) {
    showToast("Este navegador não oferece notificações neste dispositivo.");
    return;
  }
  const permission = await Notification.requestPermission();
  showToast(permission === "granted" ? "Avisos ativados neste dispositivo." : "Permissão de notificações não concedida.");
});

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, (character) => {
    const entities = { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#039;" };
    return entities[character];
  });
}

function formatDoseDate(value) {
  const date = new Date(value);
  return new Intl.DateTimeFormat("pt-BR", { dateStyle: "medium", timeStyle: "short" }).format(date);
}

function renderDoses() {
  const active = state.doses.filter((dose) => dose.status !== "CONCLUIDA");
  const history = state.doses.filter((dose) => dose.status === "CONCLUIDA");
  $("#dose-count").textContent = active.length;
  $("#dose-history-count").textContent = history.length;
  const empty = (message) => `<div class="list-empty"><strong>${message}</strong></div>`;
  $("#dose-list").innerHTML = active.length ? active.map((dose) => {
    const overdue = new Date(dose.horarioProgramado).getTime() < Date.now();
    const status = dose.status === "ADIADA" ? "Adiada" : overdue ? "Pendente · horário passou" : "Pendente";
    return `<article class="dose-item"><div class="dose-copy"><strong>${escapeHtml(dose.idMedicamento)}</strong><small>${formatDoseDate(dose.horarioProgramado)}</small><span class="dose-status ${overdue ? "is-overdue" : ""}">${status}</span></div><div class="dose-actions"><button class="secondary-button" data-dose-action="concluir" data-dose-id="${dose.id}" type="button">Concluir</button>${dose.status === "PENDENTE" ? `<button class="text-button" data-dose-action="adiar" data-dose-id="${dose.id}" type="button">Adiar 15 min</button>` : ""}</div></article>`;
  }).join("") : empty("Nenhuma dose agendada ainda.");
  $("#dose-history-list").innerHTML = history.length ? history.slice().reverse().map((dose) => `<article class="dose-item"><div class="dose-copy"><strong>${escapeHtml(dose.idMedicamento)}</strong><small>Programada para ${formatDoseDate(dose.horarioProgramado)}</small><span class="dose-status">Concluída${dose.horarioTomado ? ` · ${formatDoseDate(dose.horarioTomado)}` : ""}</span>${dose.syncState ? `<small class="sync-state ${dose.syncState === "conflict" ? "sync-conflict" : ""}">${dose.syncState === "conflict" ? escapeHtml(dose.syncReason || "Conflito de sincronização.") : "Pendente de sincronização · salvo neste dispositivo"}</small>` : ""}</div></article>`).join("") : empty("As doses concluídas aparecerão aqui.");
}

async function loadDoses() {
  try {
    state.doses = await requestApi("/doses") || [];
  } catch (error) {
    if (!navigator.onLine && state.doses.length) {
      overlayPendingDoseActions();
      renderDoses();
      return;
    }
    state.doses = [];
    $("#dose-list").innerHTML = `<div class="list-empty"><strong>${escapeHtml(error.message)}</strong><p>Não foi possível carregar sua agenda.</p></div>`;
    $("#dose-history-list").innerHTML = "";
    return;
  }
  overlayPendingDoseActions();
  renderDoses();
}

$("#dose-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const error = $("#dose-error");
  error.textContent = "";
  const medicamento = $("#dose-medication").value.trim();
  const horarioProgramado = $("#dose-time").value;
  if (!medicamento || !horarioProgramado || new Date(horarioProgramado).getTime() <= Date.now()) {
    error.textContent = "Informe o medicamento e escolha um horário futuro.";
    return;
  }
  const submitButton = form.querySelector('[type="submit"]');
  submitButton.disabled = true;
  form.setAttribute("aria-busy", "true");
  try {
    await requestApi("/doses", { method: "POST", body: JSON.stringify({ medicamento, horarioProgramado: `${horarioProgramado}:00` }) });
    form.reset();
    await loadDoses();
    showToast("Dose adicionada à agenda.");
  } catch (requestError) {
    error.textContent = requestError.message;
  } finally {
    submitButton.disabled = false;
    form.removeAttribute("aria-busy");
  }
});

$("#dose-list").addEventListener("click", async (event) => {
  const button = event.target.closest("[data-dose-action]");
  if (!button) return;
  button.disabled = true;
  try {
    await requestApi(`/doses/${button.dataset.doseId}/${button.dataset.doseAction}`, { method: "PATCH" });
    await loadDoses();
    showToast(button.dataset.doseAction === "concluir" ? "Dose concluída." : "Dose adiada por 15 minutos.");
  } catch (error) {
    if (button.dataset.doseAction === "concluir" && !error.status) {
      try {
        const operation = await queueDoseCompletion(button.dataset.doseId);
        await loadPendingDoseActions();
        const dose = state.doses.find((item) => item.id === operation.doseId);
        if (dose) {
          dose.status = "CONCLUIDA";
          dose.horarioTomado = operation.recordedAt;
          dose.syncState = operation.status;
        }
        renderDoses();
        showToast("Dose salva neste dispositivo. Será sincronizada quando a conexão voltar.");
        return;
      } catch {
        showToast("Não foi possível salvar a ação offline neste dispositivo.");
      }
    }
    showToast(error.message);
    button.disabled = false;
  }
});

$("#reminder-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = event.currentTarget;
  const medication = $("#medication").value.trim();
  const date = $("#reminder-date").value;
  const time = $("#reminder-time").value;
  const error = $("#reminder-error");
  error.classList.remove("visible");

  const hideMedication = $("#hide-medication").checked;
  if ((!medication && !hideMedication) || !date || !time) {
    error.textContent = "Preencha o medicamento, a data e o horário do lembrete.";
    error.classList.add("visible");
    return;
  }

  const timestamp = new Date(`${date}T${time}:00`).getTime();
  if (!Number.isFinite(timestamp) || timestamp <= Date.now()) {
    error.textContent = "Escolha uma data e um horário futuros.";
    error.classList.add("visible");
    return;
  }

  const submitButton = form.querySelector('[type="submit"]');
  submitButton.disabled = true;
  form.setAttribute("aria-busy", "true");
  try {
    await requestApi("/notificacoes", {
      method: "POST",
      body: JSON.stringify({
        pacienteId: Number(state.userId),
        nomeMedicamento: medication || null,
        horarioAgendado: `${date}T${time}:00`,
        ocultarNome: hideMedication,
      }),
    });
  } catch (requestError) {
    error.textContent = requestError.message;
    error.classList.add("visible");
    submitButton.disabled = false;
    form.removeAttribute("aria-busy");
    return;
  }

  form.reset();
  $("#hide-medication").checked = true;
  setDefaultReminderDate();
  await loadReminders();
  submitButton.disabled = false;
  form.removeAttribute("aria-busy");
  showToast("Lembrete registrado com sucesso.");
});

$("#reminders-list").addEventListener("click", async (event) => {
  const button = event.target.closest("[data-remove-reminder]");
  if (!button) return;
  button.disabled = true;
  try {
    await requestApi(`/notificacoes/${button.dataset.removeReminder}`, { method: "DELETE" });
    state.reminders = state.reminders.filter((reminder) => reminder.id !== button.dataset.removeReminder);
    renderReminders();
    showToast("Lembrete removido.");
  } catch (error) {
    showToast(error.message);
    button.disabled = false;
  }
});

function setDefaultReminderDate() {
  const date = new Date();
  const localDate = new Date(date.getTime() - date.getTimezoneOffset() * 60000);
  $("#reminder-date").min = localDate.toISOString().slice(0, 10);
  $("#reminder-date").value = localDate.toISOString().slice(0, 10);
}

function formatFileSize(bytes) {
  return `${(bytes / 1024 / 1024).toFixed(2).replace(".", ",")} MB`;
}

function resetPrescription() {
  $("#prescription-file").value = "";
  $("#prescription-image").removeAttribute("src");
  $("#open-image").removeAttribute("href");
  $("#prescription-preview").hidden = true;
  $("#prescription-empty").hidden = false;
  $("#upload-error").classList.remove("visible");
  $("#overview-prescription-status").textContent = "Não enviada";
}

async function processPrescription(file) {
  const error = $("#upload-error");
  error.classList.remove("visible");

  if (!file) return;
  const allowedTypes = ["image/jpeg", "image/png"];
  if (!allowedTypes.includes(file.type)) {
    error.textContent = "Formato não aceito. Envie uma imagem JPG, JPEG ou PNG.";
    error.classList.add("visible");
    return;
  }

  if (file.size > 5 * 1024 * 1024) {
    error.textContent = "A imagem ultrapassa 5 MB. Escolha um arquivo menor.";
    error.classList.add("visible");
    return;
  }

  const upload = new FormData();
  upload.append("pacienteId", state.userId);
  upload.append("foto", file);
  const fileInput = $("#prescription-file");
  fileInput.disabled = true;
  try {
    await requestApi("/receitas/fixar", { method: "POST", body: upload });
  } catch (requestError) {
    error.textContent = requestError.message;
    error.classList.add("visible");
    fileInput.disabled = false;
    return;
  }
  fileInput.disabled = false;

  if (state.prescriptionUrl) URL.revokeObjectURL(state.prescriptionUrl);
  state.prescriptionUrl = URL.createObjectURL(file);
  const image = $("#prescription-image");
  image.onload = () => {
    $("#prescription-empty").hidden = true;
    $("#prescription-preview").hidden = false;
    $("#file-name").textContent = file.name;
    $("#file-size").textContent = `${formatFileSize(file.size)} · imagem desta sessão`;
    $("#open-image").href = state.prescriptionUrl;
    $("#overview-prescription-status").textContent = "Disponível";
    showToast("Receita fixada com sucesso.");
  };
  image.onerror = () => {
    error.textContent = "Não foi possível carregar esta imagem. Tente outro arquivo.";
    error.classList.add("visible");
    resetPrescription();
  };
  image.src = state.prescriptionUrl;
}

$("#prescription-file").addEventListener("change", (event) => {
  processPrescription(event.target.files[0]);
});

const uploadZone = $("#upload-zone");
["dragenter", "dragover"].forEach((eventName) => {
  uploadZone.addEventListener(eventName, (event) => {
    event.preventDefault();
    uploadZone.classList.add("dragging");
  });
});

["dragleave", "drop"].forEach((eventName) => {
  uploadZone.addEventListener(eventName, (event) => {
    event.preventDefault();
    uploadZone.classList.remove("dragging");
  });
});

uploadZone.addEventListener("drop", (event) => {
  processPrescription(event.dataTransfer.files[0]);
});

$("#remove-image").addEventListener("click", () => {
  if (state.prescriptionUrl) URL.revokeObjectURL(state.prescriptionUrl);
  state.prescriptionUrl = null;
  resetPrescription();
  $("#overview-prescription-status").textContent = "Disponível";
  showToast("Prévia limpa. A receita continua salva na sua conta.");
});

setDefaultReminderDate();
renderReminders();
updateConnectionStatus();
restoreSession();
