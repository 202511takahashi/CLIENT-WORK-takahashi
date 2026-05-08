const GROWBIT_THEME_STORAGE_KEY = "growbitGarden.theme";
const GROWBIT_LEGACY_COURSE_STORAGE_KEY = "growbitGarden.course";

const GROWBIT_THEMES = {
  cute: {
    id: "cute",
    legacyValue: "soft",
    bodyClass: "theme-soft",
    label: "Bloom コース",
    shortLabel: "Bloom",
    colors: {
      background:
        "radial-gradient(circle at top left, rgba(233, 249, 239, 0.95), transparent 34%), radial-gradient(circle at top right, rgba(217, 244, 244, 0.9), transparent 28%), linear-gradient(180deg, #c9f3f3 0%, #e8f7ea 52%, #f5fcf6 100%)",
      appBackground:
        "radial-gradient(circle at 9% 8%, rgba(255, 237, 193, 0.72), transparent 24%), radial-gradient(circle at 88% 12%, rgba(255, 220, 228, 0.54), transparent 22%), radial-gradient(circle at 18% 86%, rgba(212, 247, 218, 0.72), transparent 26%), linear-gradient(180deg, #dff6f1 0%, #f8fff0 48%, #fff8e8 100%)",
      card: "rgba(255, 255, 255, 0.82)",
      primary: "#25b74a",
      primaryStrong: "#1d9c3e",
      primarySoft: "#eaf8e7",
      secondary: "#fff4c9",
      text: "#294137",
      textSoft: "#55675d",
      heading: "#246c3b",
      accent: "#ffd7e1",
      line: "#d6e7d5",
      button: {
        background: "linear-gradient(180deg, #58d878 0%, #27ba4c 100%)",
        hoverBackground: "linear-gradient(180deg, #72df88 0%, #28ba4d 100%)",
        text: "#ffffff"
      }
    }
  },
  calm: {
    id: "calm",
    legacyValue: "focus",
    bodyClass: "theme-focus",
    label: "Grove コース",
    shortLabel: "Grove",
    colors: {
      background:
        "linear-gradient(135deg, rgba(210, 225, 207, 0.48) 0%, transparent 38%), linear-gradient(225deg, rgba(232, 222, 200, 0.52) 0%, transparent 34%), linear-gradient(180deg, #f3f1e7 0%, #e9efe7 48%, #fbfaf4 100%)",
      appBackground:
        "linear-gradient(135deg, rgba(210, 225, 207, 0.56) 0%, transparent 32%), linear-gradient(225deg, rgba(232, 222, 200, 0.54) 0%, transparent 30%), linear-gradient(180deg, #f7f4ea 0%, #eef3eb 50%, #fbfaf4 100%)",
      card: "rgba(255, 254, 249, 0.94)",
      primary: "#496f58",
      primaryStrong: "#244b37",
      primarySoft: "#edf3ea",
      secondary: "#e5dcc9",
      text: "#2f3c34",
      textSoft: "#68756d",
      heading: "#244b37",
      accent: "#cbbf9f",
      line: "#d7ddd2",
      button: {
        background: "linear-gradient(180deg, #577d64 0%, #426851 100%)",
        hoverBackground: "linear-gradient(180deg, #63886f 0%, #4a7059 100%)",
        text: "#ffffff"
      }
    }
  }
};

const GROWBIT_THEME_ALIAS = {
  cute: "cute",
  soft: "cute",
  calm: "calm",
  focus: "calm"
};

(function initializeThemeProvider(window, document) {
  let currentTheme = null;
  const listeners = new Set();

  const normalizeTheme = (themeName) => {
    const normalizedTheme = GROWBIT_THEME_ALIAS[String(themeName || "").trim().toLowerCase()];
    return normalizedTheme || "cute";
  };

  const readStorage = (key) => {
    try {
      return window.localStorage.getItem(key);
    } catch (error) {
      return null;
    }
  };

  const writeStorage = (key, value) => {
    try {
      window.localStorage.setItem(key, value);
    } catch (error) {
      // Private browsing or restricted storage should not break the UI.
    }
  };

  const inferInitialTheme = () => {
    const storedTheme = readStorage(GROWBIT_THEME_STORAGE_KEY);
    const storedCourse = readStorage(GROWBIT_LEGACY_COURSE_STORAGE_KEY);

    if (storedTheme || storedCourse) {
      return normalizeTheme(storedTheme || storedCourse);
    }

    if (document.body.dataset.serverTheme || document.body.dataset.serverCourse) {
      return normalizeTheme(document.body.dataset.serverTheme || document.body.dataset.serverCourse);
    }

    if (document.body.dataset.theme) {
      return normalizeTheme(document.body.dataset.theme);
    }

    if (document.body.classList.contains("theme-focus")) {
      return "calm";
    }

    return "cute";
  };

  const setCssVariable = (name, value) => {
    document.documentElement.style.setProperty(name, value);
    document.body.style.setProperty(name, value);
  };

  const applyCssVariables = (theme) => {
    const colors = theme.colors;

    setCssVariable("--theme-background", colors.background);
    setCssVariable("--theme-app-background", colors.appBackground);
    setCssVariable("--theme-card", colors.card);
    setCssVariable("--theme-primary", colors.primary);
    setCssVariable("--theme-primary-strong", colors.primaryStrong);
    setCssVariable("--theme-primary-soft", colors.primarySoft);
    setCssVariable("--theme-secondary", colors.secondary);
    setCssVariable("--theme-text", colors.text);
    setCssVariable("--theme-text-soft", colors.textSoft);
    setCssVariable("--theme-heading", colors.heading);
    setCssVariable("--theme-accent", colors.accent);
    setCssVariable("--theme-line", colors.line);
    setCssVariable("--theme-button-bg", colors.button.background);
    setCssVariable("--theme-button-hover-bg", colors.button.hoverBackground);
    setCssVariable("--theme-button-text", colors.button.text);

    setCssVariable("--color-text", colors.text);
    setCssVariable("--color-text-soft", colors.textSoft);
    setCssVariable("--color-heading", colors.heading);
    setCssVariable("--color-primary", colors.primary);
    setCssVariable("--color-primary-strong", colors.primaryStrong);
    setCssVariable("--color-primary-soft", colors.primarySoft);
    setCssVariable("--color-card", colors.card);
    setCssVariable("--color-line", colors.line);
  };

  const syncThemeControls = (themeName) => {
    const theme = GROWBIT_THEMES[themeName];

    document.querySelectorAll("[data-course-current-label], [data-theme-current-label]").forEach((element) => {
      element.textContent = theme.label;
    });

    document.querySelectorAll("[data-course-current-short], [data-theme-current-short]").forEach((element) => {
      element.textContent = theme.shortLabel;
    });

    document.querySelectorAll("[data-course-option], [data-theme-option]").forEach((element) => {
      const optionTheme = normalizeTheme(element.dataset.courseOption || element.dataset.themeOption || element.value);
      const isActive = optionTheme === themeName;

      element.classList.toggle("is-active", isActive);

      if (element.matches("button")) {
        element.setAttribute("aria-pressed", String(isActive));
      }

      if (element.matches('input[type="radio"]')) {
        element.checked = isActive;
      }
    });

    document.querySelectorAll("[data-course-content], [data-theme-content]").forEach((element) => {
      const contentTheme = normalizeTheme(element.dataset.courseContent || element.dataset.themeContent);
      element.hidden = contentTheme !== themeName;
    });
  };

  const notify = (themeName, previousTheme) => {
    const detail = useTheme();
    const eventDetail = {
      ...detail,
      previousTheme
    };

    listeners.forEach((listener) => listener(eventDetail));
    window.dispatchEvent(new CustomEvent("growbit:themechange", { detail: eventDetail }));
    window.dispatchEvent(
      new CustomEvent("growbit:coursechange", {
        detail: {
          course: themeName,
          theme: detail.theme.legacyValue,
          previousTheme
        }
      })
    );
  };

  const applyTheme = (themeName, options = {}) => {
    const nextTheme = normalizeTheme(themeName);
    const theme = GROWBIT_THEMES[nextTheme];
    const previousTheme = currentTheme;

    currentTheme = nextTheme;
    document.body.dataset.theme = nextTheme;
    document.body.dataset.course = nextTheme;
    document.body.dataset.legacyTheme = theme.legacyValue;
    document.body.classList.remove("theme-soft", "theme-focus");
    document.body.classList.add(theme.bodyClass);

    applyCssVariables(theme);
    syncThemeControls(nextTheme);

    if (options.persist) {
      writeStorage(GROWBIT_THEME_STORAGE_KEY, nextTheme);
      writeStorage(GROWBIT_LEGACY_COURSE_STORAGE_KEY, nextTheme);
    }

    if (previousTheme !== nextTheme) {
      notify(nextTheme, previousTheme);
    }
  };

  const setTheme = (themeName) => {
    applyTheme(themeName, { persist: true });
  };

  const subscribe = (listener) => {
    if (typeof listener !== "function") {
      return () => {};
    }

    listeners.add(listener);
    return () => listeners.delete(listener);
  };

  function useTheme() {
    const themeName = currentTheme || inferInitialTheme();
    return {
      themeName,
      theme: GROWBIT_THEMES[themeName],
      themes: GROWBIT_THEMES,
      setTheme,
      changeTheme: setTheme,
      normalizeTheme,
      subscribe
    };
  }

  const provider = {
    themes: GROWBIT_THEMES,
    get currentTheme() {
      return currentTheme;
    },
    getTheme() {
      return useTheme().theme;
    },
    getThemeName() {
      return useTheme().themeName;
    },
    setTheme,
    changeTheme: setTheme,
    applyTheme,
    normalizeTheme,
    subscribe,
    useTheme
  };

  window.GrowbitThemeProvider = provider;
  window.GrowbitTheme = provider;
  window.GrowbitCourse = {
    get current() {
      return provider.getThemeName();
    },
    set: setTheme,
    apply: applyTheme,
    subscribe
  };
  window.useTheme = useTheme;

  applyTheme(inferInitialTheme(), { persist: false });

  document.addEventListener("click", (event) => {
    const button = event.target.closest("button[data-course-option], button[data-theme-option]");

    if (!button) {
      return;
    }

    setTheme(button.dataset.courseOption || button.dataset.themeOption);
  });

  document.addEventListener("change", (event) => {
    const input = event.target.closest('input[type="radio"][data-course-option], input[type="radio"][data-theme-option]');

    if (!input || !input.checked) {
      return;
    }

    setTheme(input.dataset.courseOption || input.dataset.themeOption || input.value);
  });

  window.addEventListener("storage", (event) => {
    if (event.key !== GROWBIT_THEME_STORAGE_KEY && event.key !== GROWBIT_LEGACY_COURSE_STORAGE_KEY) {
      return;
    }

    if (event.newValue) {
      applyTheme(event.newValue, { persist: false });
    }
  });
})(window, document);
