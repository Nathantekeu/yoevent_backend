const API_BASE_URL = `http://${window.location.hostname}:8080/api/ticketing/registrations`;
let eventRegistrations = [];
let html5QrCode = null;
let isScanningAvailable = false;
let currentEventId = null;

// --- Elements ---
const setupSection = document.getElementById('setup-section');
const scannerSection = document.getElementById('scanner-section');
const eventIdInput = document.getElementById('event-id-input');
const loadEventBtn = document.getElementById('load-event-btn');
const setupStatus = document.getElementById('setup-status');

const statTotal = document.getElementById('stat-total');
const statChecked = document.getElementById('stat-checked');

const tabs = document.querySelectorAll('.tab');
const tabContents = document.querySelectorAll('.tab-content');

const manualCodeInput = document.getElementById('manual-code-input');
const verifyManualBtn = document.getElementById('verify-manual-btn');
const manualFeedback = document.getElementById('manual-feedback');
const scanFeedback = document.getElementById('scan-feedback');

const overlay = document.getElementById('overlay-feedback');
const overlayTitle = document.getElementById('overlay-title');
const overlayDesc = document.getElementById('overlay-desc');
const overlayCloseBtn = document.getElementById('overlay-close-btn');
const iconSuccess = document.getElementById('icon-success');
const iconError = document.getElementById('icon-error');

// --- Initialization & Event Listeners ---
document.addEventListener('DOMContentLoaded', () => {
    loadEventBtn.addEventListener('click', handleLoadEvent);
    verifyManualBtn.addEventListener('click', handleManualVerification);
    overlayCloseBtn.addEventListener('click', closeOverlay);

    // Tab switching
    tabs.forEach(tab => {
        tab.addEventListener('click', () => {
            tabs.forEach(t => t.classList.remove('active'));
            tabContents.forEach(c => c.classList.remove('active'));

            tab.classList.add('active');
            document.getElementById(tab.dataset.target).classList.add('active');

            // Pause scanner if manual tab is opened to save battery
            if (tab.dataset.target === 'tab-manual' && html5QrCode && html5QrCode.isScanning) {
                html5QrCode.pause();
            } else if (tab.dataset.target === 'tab-camera' && html5QrCode && html5QrCode.isPaused) {
                html5QrCode.resume();
            }
        });
    });
});

// --- API Calls ---

async function fetchRegistrations(eventId) {
    try {
        setupStatus.textContent = "Chargement en cours...";
        setupStatus.className = "status-message";
        const response = await fetch(`${API_BASE_URL}/event/${eventId}`);
        if (!response.ok) throw new Error("Événement introuvable ou erreur serveur.");

        const data = await response.json();
        eventRegistrations = data;

        currentEventId = eventId;
        updateStats();

        // Switch screens
        setupSection.classList.add('hidden');
        scannerSection.classList.remove('hidden');
        initScanner();
    } catch (error) {
        setupStatus.textContent = error.message;
        setupStatus.className = "status-message status-error";
    }
}

async function markAsCheckedIn(registration) {
    try {
        // Prepare the payload (same registration, just checkedIn = true)
        const payload = { ...registration, checkedIn: true };

        const response = await fetch(`${API_BASE_URL}/${registration.registrationId}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(payload)
        });

        if (!response.ok) throw new Error("Erreur lors de la mise à jour côté serveur.");

        const updatedReg = await response.json();

        // Update local array
        const index = eventRegistrations.findIndex(r => r.registrationId === updatedReg.registrationId);
        if (index !== -1) {
            eventRegistrations[index] = updatedReg;
        }

        updateStats();
        return true;
    } catch (error) {
        console.error(error);
        return false;
    }
}

// --- Logic ---

function handleLoadEvent() {
    const eventId = eventIdInput.value.trim();
    if (!eventId) {
        setupStatus.textContent = "Veuillez entrer un ID d'événement.";
        setupStatus.className = "status-message status-error";
        return;
    }
    fetchRegistrations(eventId);
}

function updateStats() {
    statTotal.textContent = eventRegistrations.length;
    const checkedCount = eventRegistrations.filter(r => r.checkedIn === true).length;
    statChecked.textContent = checkedCount;
}

async function handleVerification(code) {
    // Stop scanning temporarily
    if (html5QrCode && html5QrCode.getState() === Html5QrcodeScannerState.SCANNING) {
        html5QrCode.pause();
    }

    const reg = eventRegistrations.find(r => r.qrCode === code || r.confirmationCode === code || r.registrationId === code);

    if (!reg) {
        showFeedback('error', 'Billet Invalide', `Aucun billet trouvé pour le code: ${code}`);
        return;
    }

    if (reg.checkedIn) {
        showFeedback('warning', 'Déjà Validé', 'Ce billet a déjà été scanné précédemment.');
        return;
    }

    // Attempt to update backend
    const success = await markAsCheckedIn(reg);
    if (success) {
        showFeedback('success', 'Entrée Validée', `Opération réussie. Bon événement!`);
    } else {
        showFeedback('error', 'Erreur Réseau', "Le billet est valide mais la mise à jour serveur a échoué.");
    }
}

function handleManualVerification() {
    const code = manualCodeInput.value.trim();
    if (!code) return;

    manualCodeInput.value = '';
    handleVerification(code);
}

// --- QR Scanner ---
function initScanner() {
    html5QrCode = new Html5Qrcode("reader");
    const config = { fps: 10, qrbox: { width: 250, height: 250 }, aspectRatio: 1.0 };

    html5QrCode.start(
        { facingMode: "environment" },
        config,
        (decodedText, decodedResult) => {
            handleVerification(decodedText);
        },
        (errorMessage) => {
            // Ignore ongoing errors, typical for continuous scanning
        }
    ).catch(err => {
        scanFeedback.textContent = "Erreur de caméra: impossible de lancer le scanner.";
        scanFeedback.classList.add("status-error");
        console.error("Camera startup error", err);
    });
}

// --- UI Feedback ---
function showFeedback(type, title, message) {
    overlay.className = `overlay ${type}-theme`;
    overlayTitle.textContent = title;
    overlayDesc.textContent = message;

    iconSuccess.classList.add('hidden');
    iconError.classList.add('hidden');

    if (type === 'success') iconSuccess.classList.remove('hidden');
    else iconError.classList.remove('hidden'); // Use error icon for warnings too for simplicity

    overlay.classList.remove('hidden');
}

function closeOverlay() {
    overlay.classList.add('hidden');
    // Resume scanning if on camera tab
    if (html5QrCode && html5QrCode.getState() === Html5QrcodeScannerState.PAUSED) {
        html5QrCode.resume();
    }
}
