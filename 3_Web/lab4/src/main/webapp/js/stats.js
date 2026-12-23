const form = document.getElementById("clear-form");
const overlay = document.getElementById("clear-modal");
const cancelButton = document.getElementById("clear-cancel");
const confirmButton = document.getElementById("clear-confirm");

let lastFocused = null;

// пока открыт диалог, фон не должен получать фокус и читать скринридером
function setBackgroundInert(inert) {
  for (const element of document.body.children) {
    if (element !== overlay) {
      element.toggleAttribute("inert", inert);
    }
  }
}

function openModal() {
  lastFocused = document.activeElement;
  overlay.hidden = false;
  setBackgroundInert(true);
  // фокус на "Отмене": деструктивное действие не должно выбираться по случайному Enter
  cancelButton.focus();
}

function closeModal() {
  overlay.hidden = true;
  setBackgroundInert(false);
  if (lastFocused) {
    lastFocused.focus();
    lastFocused = null;
  }
}

form.addEventListener("submit", (event) => {
  event.preventDefault();
  openModal();
});

confirmButton.addEventListener("click", () => {
  // submit() не порождает событие submit, поэтому повторного открытия модалки не будет
  confirmButton.disabled = true;
  form.submit();
});

cancelButton.addEventListener("click", closeModal);

overlay.addEventListener("click", (event) => {
  if (event.target === overlay) {
    closeModal();
  }
});

document.addEventListener("keydown", (event) => {
  if (overlay.hidden) {
    return;
  }
  if (event.key === "Escape") {
    closeModal();
    return;
  }
  if (event.key === "Tab") {
    // фокус не должен уходить за пределы диалога
    const focusable = [cancelButton, confirmButton];
    const index = focusable.indexOf(document.activeElement);
    if (event.shiftKey && index <= 0) {
      event.preventDefault();
      confirmButton.focus();
    } else if (!event.shiftKey && (index === focusable.length - 1 || index === -1)) {
      event.preventDefault();
      cancelButton.focus();
    }
  }
});
