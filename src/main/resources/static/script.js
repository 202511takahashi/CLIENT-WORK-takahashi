const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)");

if (!reduceMotion.matches) {
  document.body.classList.add("motion-enabled");

  const revealSelectors = [
    ".hero-badge",
    "h1",
    ".section-card h2",
    ".section-lead",
    ".hero-content > p",
    ".hero-actions",
    ".hero-note",
    ".cta-note",
    ".signup-description",
    ".signup-note",
    ".auth-link",
    ".feature-item",
    ".record-table-wrap",
    ".recommend-list li",
    ".cta-buttons",
    ".signup-point",
    ".faq-label",
    ".faq-lead",
    ".faq-card",
    ".faq-mini-card",
    ".contact-form-card",
    ".contact-note-card",
    ".contact-faq-card",
    ".record-highlight-card",
    ".records-summary-card",
    ".record-card",
    ".stat-card",
    ".dashboard-log-item",
    ".filter-panel",
    ".records-list-section",
    ".dashboard-panel"
  ];

  const floatSelectors = [
    ".hero-image",
    ".recommend-image",
    ".cta-image",
    ".faq-hero-circle",
    ".faq-contact-visual",
    ".contact-faq-visual",
    ".visual-circle"
  ];

  const uniqueElements = new Set();

  revealSelectors.forEach((selector) => {
    document.querySelectorAll(selector).forEach((element) => {
      element.classList.add("reveal-up");
      uniqueElements.add(element);
    });
  });

  floatSelectors.forEach((selector) => {
    document.querySelectorAll(selector).forEach((element) => {
      element.classList.add("float-soft");
      uniqueElements.add(element);
    });
  });

  const animatedElements = [...uniqueElements];

  if ("IntersectionObserver" in window) {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("in-view");
            observer.unobserve(entry.target);
          }
        });
      },
      {
        threshold: 0.16,
        rootMargin: "0px 0px -8% 0px"
      }
    );

    animatedElements.forEach((element) => observer.observe(element));
  } else {
    animatedElements.forEach((element) => element.classList.add("in-view"));
  }
}

document.querySelectorAll(".chip-list-buttons").forEach((group) => {
  const buttons = group.querySelectorAll(".chip-button");

  buttons.forEach((button) => {
    button.addEventListener("click", () => {
      buttons.forEach((item) => item.classList.remove("is-active"));
      button.classList.add("is-active");
    });
  });
});

document.querySelectorAll("[data-demo-email][data-demo-password]").forEach((button) => {
  button.addEventListener("click", () => {
    const emailInput = document.querySelector("#login-email");
    const passwordInput = document.querySelector("#login-password");

    if (emailInput && passwordInput) {
      emailInput.value = button.dataset.demoEmail;
      passwordInput.value = button.dataset.demoPassword;
      emailInput.dispatchEvent(new Event("input", { bubbles: true }));
      passwordInput.dispatchEvent(new Event("input", { bubbles: true }));
    }
  });
});
