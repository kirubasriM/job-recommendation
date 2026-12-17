(() => {
    const {
        EDUCATION_OPTIONS = [],
        SKILLS_CATALOG = [],
        PROGRAMMING_LANGUAGES = [],
        PROGRAMMING_LANGUAGE_SET = new Set(),
        EXPERIENCE_LEVELS = [],
        JOB_ROLES = [],
        LOCATION_OPTIONS = []
    } = window.CareerAISuggestions || {};

    const profileForm = document.getElementById("profileForm");
    const fillSampleBtn = document.getElementById("fillSampleBtn");
    const resetBtn = document.getElementById("resetBtn");
    const saveProfileBtn = document.getElementById("saveProfileBtn");
    const submitBtn = document.getElementById("submitBtn");

    // Auth & account elements
    const navAuthGuest = document.getElementById("navAuthGuest");
    const navAuthUser = document.getElementById("navAuthUser");
    const navUserName = document.getElementById("navUserName");
    const navProfileItem = document.getElementById("navProfileItem");
    const navResumeItem = document.getElementById("navResumeItem");
    const openLoginBtn = document.getElementById("openLoginBtn");
    const openSignupBtn = document.getElementById("openSignupBtn");
    const bannerLoginBtn = document.getElementById("bannerLoginBtn");
    const bannerSignupBtn = document.getElementById("bannerSignupBtn");
    const logoutBtn = document.getElementById("logoutBtn");
    const guestAccountCallout = document.getElementById("guestAccountCallout");
    const memberWorkspace = document.getElementById("memberWorkspace");
    const savedProfileName = document.getElementById("savedProfileName");
    const savedProfileEmail = document.getElementById("savedProfileEmail");
    const savedProfileRole = document.getElementById("savedProfileRole");
    const savedProfileEdu = document.getElementById("savedProfileEdu");
    const savedProfileLoc = document.getElementById("savedProfileLoc");
    const savedProfileUpdated = document.getElementById("savedProfileUpdated");
    const profileSavedStatusBadge = document.getElementById("profileSavedStatusBadge");
    const reloadProfileBtn = document.getElementById("reloadProfileBtn");
    const profileSaveFeedback = document.getElementById("profileSaveFeedback");

    // Auth modal elements
    const authModalEl = document.getElementById("authModal");
    const authModalTitle = document.getElementById("authModalTitle");
    const tabLoginBtn = document.getElementById("tabLoginBtn");
    const tabSignupBtn = document.getElementById("tabSignupBtn");
    const authErrorAlert = document.getElementById("authErrorAlert");
    const loginForm = document.getElementById("loginForm");
    const signupForm = document.getElementById("signupForm");
    const loginSubmitBtn = document.getElementById("loginSubmitBtn");
    const signupSubmitBtn = document.getElementById("signupSubmitBtn");

    // Resume upload & extended profile elements
    const resumeDropzone = document.getElementById("resumeDropzone");
    const resumeFileInput = document.getElementById("resumeFileInput");
    const chooseResumeBtn = document.getElementById("chooseResumeBtn");
    const selectedResumeFilename = document.getElementById("selectedResumeFilename");
    const resumeUploadSpinner = document.getElementById("resumeUploadSpinner");
    const resumeFeedbackAlert = document.getElementById("resumeFeedbackAlert");
    const latestResumeMeta = document.getElementById("latestResumeMeta");
    const latestResumeName = document.getElementById("latestResumeName");
    const latestResumeTime = document.getElementById("latestResumeTime");
    const profileEmailCol = document.getElementById("profileEmailCol");
    const profileEmailInput = document.getElementById("profileEmail");
    const resumeExtraFields = document.getElementById("resumeExtraFields");
    const experienceSummaryInput = document.getElementById("experienceSummary");
    const projectsInput = document.getElementById("projects");
    const certificationsInput = document.getElementById("certifications");
    const resumeSummaryInput = document.getElementById("resumeSummary");

    // Field elements
    const educationInput = document.getElementById("education");
    const experienceInput = document.getElementById("experienceLevel");
    const experienceToggleBtn = document.getElementById("experienceToggleBtn");
    const experienceDropdown = document.getElementById("experienceDropdown");
    const roleInput = document.getElementById("preferredJobRole");
    const locationInput = document.getElementById("preferredLocation");
    const quickDegreePills = document.querySelectorAll("[data-edu-prefix]");
    const quickLocationPills = document.querySelectorAll("[data-loc-value]");

    // Dashboard & status elements
    const loadingSection = document.getElementById("loadingSection");
    const loadingStepText = document.getElementById("loadingStepText");
    const errorAlert = document.getElementById("errorAlert");
    const errorMessage = document.getElementById("errorMessage");
    const dismissErrorBtn = document.getElementById("dismissErrorBtn");
    const resultsSection = document.getElementById("results-section");
    const dashboardTitle = document.getElementById("dashboardTitle");
    const profileSummaryText = document.getElementById("profileSummaryText");
    const statusMessageBox = document.getElementById("statusMessageBox");
    const metricTotalJobs = document.getElementById("metricTotalJobs");
    const metricEvaluated = document.getElementById("metricEvaluated");
    const metricMatched = document.getElementById("metricMatched");
    const improvementsList = document.getElementById("improvementsList");
    const jobsGrid = document.getElementById("jobsGrid");
    const noJobsCard = document.getElementById("noJobsCard");
    const noJobsMessage = document.getElementById("noJobsMessage");
    const remoteOnlyToggle = document.getElementById("remoteOnlyToggle");
    const minMatchFilter = document.getElementById("minMatchFilter");
    const liveFeedBadge = document.getElementById("liveFeedBadge");

    const AUTH_TOKEN_KEY = "careerai_auth_token";
    const MAX_RESUME_BYTES = 5 * 1024 * 1024;
    const closeAllHandlers = [];
    let latestRecommendedJobs = [];
    let loadingTimer = null;
    let currentUser = null;
    let authModalInstance = null;

    function closeOtherDropdowns(exceptCloser) {
        closeAllHandlers.forEach((closer) => {
            if (closer !== exceptCloser) {
                closer();
            }
        });
    }

    function bindOptionTap(btn, onSelect) {
        // Prevent input blur on desktop while triggering selection on click/tap
        // so touch-scrolling inside dropdowns never fires accidental picks.
        btn.addEventListener("mousedown", (e) => e.preventDefault());
        btn.addEventListener("click", (e) => {
            e.preventDefault();
            onSelect();
        });
    }

    /* -------------------------------------------------------------------------- */
    /* Reusable Single-Select Autocomplete Helper                                 */
    /* -------------------------------------------------------------------------- */

    function setupSingleAutocomplete({
        inputEl,
        dropdownEl,
        clearBtnEl,
        items,
        defaultCategory,
        customLabel,
        normalizeDots = false,
        maxItems = 10
    }) {
        let activeIndex = -1;

        const normalizedItems = items.map((item) => (
            typeof item === "string"
                ? { name: item, category: defaultCategory }
                : item
        ));

        const syncClearBtn = () => {
            if (!clearBtnEl) {
                return;
            }
            if (inputEl.value.trim().length > 0) {
                clearBtnEl.classList.remove("d-none");
            } else {
                clearBtnEl.classList.add("d-none");
            }
        };

        const close = () => {
            dropdownEl.classList.add("d-none");
            inputEl.setAttribute("aria-expanded", "false");
            activeIndex = -1;
        };
        closeAllHandlers.push(close);

        const selectValue = (val) => {
            inputEl.value = val;
            syncClearBtn();
            close();
        };

        const render = (query) => {
            closeOtherDropdowns(close);
            const trimmed = query.trim();
            const lower = trimmed.toLowerCase();
            const compactQuery = normalizeCompact(trimmed);

            let matches = normalizedItems.filter((item) => {
                if (!trimmed) {
                    return true;
                }
                const nameLower = item.name.toLowerCase();
                if (nameLower.includes(lower) || item.category.toLowerCase().includes(lower)) {
                    return true;
                }
                return normalizeDots && normalizeCompact(item.name).includes(compactQuery);
            });

            matches.sort((a, b) => {
                if (!trimmed) {
                    return 0;
                }
                const aStarts = a.name.toLowerCase().startsWith(lower)
                        || (normalizeDots && normalizeCompact(a.name).startsWith(compactQuery));
                const bStarts = b.name.toLowerCase().startsWith(lower)
                        || (normalizeDots && normalizeCompact(b.name).startsWith(compactQuery));
                if (aStarts !== bStarts) {
                    return aStarts ? -1 : 1;
                }
                return a.name.localeCompare(b.name);
            });

            matches = matches.slice(0, maxItems);
            activeIndex = -1;
            dropdownEl.innerHTML = "";

            matches.forEach((item) => {
                const btn = document.createElement("button");
                btn.type = "button";
                btn.className = "autocomplete-option";
                btn.setAttribute("role", "option");
                btn.innerHTML = `
                    <span>${highlightMatch(item.name, trimmed)}</span>
                    <span class="option-category">${escapeHtml(item.category)}</span>
                `;
                bindOptionTap(btn, () => selectValue(item.name));
                dropdownEl.appendChild(btn);
            });

            const hasExact = normalizedItems.some((item) => item.name.toLowerCase() === lower);
            if (trimmed && !hasExact) {
                const customBtn = document.createElement("button");
                customBtn.type = "button";
                customBtn.className = "autocomplete-option autocomplete-custom";
                customBtn.setAttribute("role", "option");
                customBtn.innerHTML = `
                    <span><i class="bi bi-plus-circle me-1"></i>${escapeHtml(customLabel)}: "${escapeHtml(trimmed)}"</span>
                    <span class="option-category">Custom</span>
                `;
                bindOptionTap(customBtn, () => selectValue(trimmed));
                dropdownEl.appendChild(customBtn);
            }

            if (dropdownEl.children.length > 0) {
                dropdownEl.classList.remove("d-none");
                inputEl.setAttribute("aria-expanded", "true");
            } else {
                close();
            }
        };

        inputEl.addEventListener("input", () => {
            syncClearBtn();
            render(inputEl.value);
        });

        inputEl.addEventListener("focus", () => {
            render(inputEl.value);
        });

        inputEl.addEventListener("keydown", (event) => {
            const options = dropdownEl.querySelectorAll(".autocomplete-option");
            if (event.key === "ArrowDown" && !dropdownEl.classList.contains("d-none") && options.length) {
                event.preventDefault();
                activeIndex = (activeIndex + 1) % options.length;
                highlightActiveOption(options, activeIndex);
            } else if (event.key === "ArrowUp" && !dropdownEl.classList.contains("d-none") && options.length) {
                event.preventDefault();
                activeIndex = (activeIndex - 1 + options.length) % options.length;
                highlightActiveOption(options, activeIndex);
            } else if (event.key === "Enter") {
                if (!dropdownEl.classList.contains("d-none")) {
                    event.preventDefault();
                    if (activeIndex >= 0 && options[activeIndex]) {
                        options[activeIndex].click();
                    } else {
                        close();
                    }
                }
            } else if (event.key === "Escape") {
                close();
            }
        });

        if (clearBtnEl) {
            clearBtnEl.addEventListener("click", () => {
                inputEl.value = "";
                syncClearBtn();
                inputEl.focus();
                render("");
            });
        }

        return { render, selectValue, syncClearBtn, close };
    }

    /* -------------------------------------------------------------------------- */
    /* Searchable Experience Level Dropdown                                       */
    /* -------------------------------------------------------------------------- */

    const experienceControl = (() => {
        let activeIndex = -1;

        const close = () => {
            experienceDropdown.classList.add("d-none");
            experienceInput.setAttribute("aria-expanded", "false");
            activeIndex = -1;
        };
        closeAllHandlers.push(close);

        const selectLevel = (label) => {
            experienceInput.value = label;
            close();
        };

        const render = (query) => {
            closeOtherDropdowns(close);
            const trimmed = query.trim();
            const lower = trimmed.toLowerCase();
            const currentValLower = experienceInput.value.trim().toLowerCase();

            // When clicking/focusing with an exact pre-selected option, show all 5 levels so user can switch easily
            const isExactSelected = EXPERIENCE_LEVELS.some((e) => e.label.toLowerCase() === lower);
            const matches = (!trimmed || isExactSelected)
                ? EXPERIENCE_LEVELS
                : EXPERIENCE_LEVELS.filter((item) => (
                    item.label.toLowerCase().includes(lower)
                    || item.badge.toLowerCase().includes(lower)
                    || item.hint.toLowerCase().includes(lower)
                ));

            activeIndex = -1;
            experienceDropdown.innerHTML = "";

            matches.forEach((item) => {
                const isSelected = item.label.toLowerCase() === currentValLower;
                const btn = document.createElement("button");
                btn.type = "button";
                btn.className = `autocomplete-option experience-option${isSelected ? " selected" : ""}`;
                btn.setAttribute("role", "option");
                btn.innerHTML = `
                    <span class="experience-meta">
                        <span>${isExactSelected ? escapeHtml(item.label) : highlightMatch(item.label, trimmed)}</span>
                        <span class="experience-hint">${escapeHtml(item.hint)}</span>
                    </span>
                    <span class="option-category">${escapeHtml(item.badge)}</span>
                `;
                bindOptionTap(btn, () => selectLevel(item.label));
                experienceDropdown.appendChild(btn);
            });

            if (trimmed && !isExactSelected) {
                const customBtn = document.createElement("button");
                customBtn.type = "button";
                customBtn.className = "autocomplete-option autocomplete-custom";
                customBtn.setAttribute("role", "option");
                customBtn.innerHTML = `
                    <span><i class="bi bi-plus-circle me-1"></i>Use custom level: "${escapeHtml(trimmed)}"</span>
                    <span class="option-category">Custom</span>
                `;
                bindOptionTap(customBtn, () => selectLevel(trimmed));
                experienceDropdown.appendChild(customBtn);
            }

            if (experienceDropdown.children.length > 0) {
                experienceDropdown.classList.remove("d-none");
                experienceInput.setAttribute("aria-expanded", "true");
            } else {
                close();
            }
        };

        experienceInput.addEventListener("focus", () => render(experienceInput.value));
        experienceInput.addEventListener("input", () => render(experienceInput.value));

        experienceToggleBtn.addEventListener("click", (e) => {
            e.stopPropagation();
            if (experienceDropdown.classList.contains("d-none")) {
                experienceInput.focus();
                render("");
            } else {
                close();
            }
        });

        experienceInput.addEventListener("keydown", (event) => {
            const options = experienceDropdown.querySelectorAll(".autocomplete-option");
            if (event.key === "ArrowDown" && !experienceDropdown.classList.contains("d-none") && options.length) {
                event.preventDefault();
                activeIndex = (activeIndex + 1) % options.length;
                highlightActiveOption(options, activeIndex);
            } else if (event.key === "ArrowUp" && !experienceDropdown.classList.contains("d-none") && options.length) {
                event.preventDefault();
                activeIndex = (activeIndex - 1 + options.length) % options.length;
                highlightActiveOption(options, activeIndex);
            } else if (event.key === "Enter" && !experienceDropdown.classList.contains("d-none")) {
                event.preventDefault();
                if (activeIndex >= 0 && options[activeIndex]) {
                    options[activeIndex].click();
                } else {
                    close();
                }
            } else if (event.key === "Escape") {
                close();
            }
        });

        return { close };
    })();

    /* -------------------------------------------------------------------------- */
    /* Reusable Multi-Select Chip-Tag Autocomplete Helper                         */
    /* -------------------------------------------------------------------------- */

    function createChipAutocomplete({
        tagBoxEl,
        chipsWrapEl,
        inputEl,
        dropdownEl,
        hiddenInputEl,
        countEl,
        clearBtnEl,
        catalog,
        emptyPlaceholder,
        filledPlaceholder,
        customPrefix,
        chipExtraClass = "",
        onAddItem = null
    }) {
        let selected = [];
        let activeIndex = -1;

        const close = () => {
            dropdownEl.classList.add("d-none");
            inputEl.setAttribute("aria-expanded", "false");
            activeIndex = -1;
        };
        closeAllHandlers.push(close);

        const syncUi = () => {
            chipsWrapEl.innerHTML = "";
            selected.forEach((value, idx) => {
                const chip = document.createElement("span");
                chip.className = `skill-tag-chip ${chipExtraClass}`.trim();
                chip.innerHTML = `
                    <span>${escapeHtml(value)}</span>
                    <button type="button" class="chip-remove-btn" aria-label="Remove ${escapeHtml(value)}">
                        <i class="bi bi-x"></i>
                    </button>
                `;
                chip.querySelector(".chip-remove-btn").addEventListener("click", (e) => {
                    e.stopPropagation();
                    removeByIndex(idx);
                    if (!dropdownEl.classList.contains("d-none")) {
                        renderSuggestions(inputEl.value);
                    }
                });
                chipsWrapEl.appendChild(chip);
            });

            hiddenInputEl.value = selected.join(", ");
            countEl.textContent = `${selected.length} selected`;

            if (selected.length > 0) {
                clearBtnEl.classList.remove("d-none");
                inputEl.placeholder = filledPlaceholder;
            } else {
                clearBtnEl.classList.add("d-none");
                inputEl.placeholder = emptyPlaceholder;
            }
        };

        const pulseDuplicate = (index) => {
            const chips = chipsWrapEl.querySelectorAll(".skill-tag-chip");
            const target = chips[index];
            if (!target) {
                return;
            }
            target.classList.remove("chip-duplicate");
            void target.offsetWidth;
            target.classList.add("chip-duplicate");
            window.setTimeout(() => target.classList.remove("chip-duplicate"), 700);
        };

        const addItem = (rawValue, { silentDuplicate = false } = {}) => {
            const clean = rawValue.trim();
            if (!clean) {
                return false;
            }

            const catalogMatch = catalog.find(
                (item) => item.name.toLowerCase() === clean.toLowerCase()
            );
            const finalName = catalogMatch ? catalogMatch.name : clean;

            const existingIdx = selected.findIndex(
                (s) => s.toLowerCase() === finalName.toLowerCase()
            );
            if (existingIdx !== -1) {
                if (!silentDuplicate) {
                    pulseDuplicate(existingIdx);
                }
                return false;
            }

            selected.push(finalName);
            syncUi();

            if (typeof onAddItem === "function") {
                onAddItem(finalName);
            }
            return true;
        };

        const addCommaSeparated = (rawText) => {
            rawText.split(",")
                    .map((s) => s.trim())
                    .filter(Boolean)
                    .forEach((item) => addItem(item));
        };

        const removeByIndex = (index) => {
            if (index < 0 || index >= selected.length) {
                return;
            }
            selected.splice(index, 1);
            syncUi();
        };

        const setItems = (itemsList) => {
            selected = [];
            itemsList.forEach((item) => addItem(item, { silentDuplicate: true }));
            syncUi();
        };

        const clearAll = () => {
            selected = [];
            inputEl.value = "";
            syncUi();
        };

        const renderSuggestions = (query) => {
            closeOtherDropdowns(close);
            const trimmed = query.trim();
            const lower = trimmed.toLowerCase();
            const selectedLower = new Set(selected.map((s) => s.toLowerCase()));

            let matches = catalog.filter((item) => {
                if (selectedLower.has(item.name.toLowerCase())) {
                    return false;
                }
                if (!trimmed) {
                    return true;
                }
                return item.name.toLowerCase().includes(lower)
                        || item.category.toLowerCase().includes(lower);
            });

            matches.sort((a, b) => {
                if (!trimmed) {
                    return 0;
                }
                const aStarts = a.name.toLowerCase().startsWith(lower);
                const bStarts = b.name.toLowerCase().startsWith(lower);
                if (aStarts !== bStarts) {
                    return aStarts ? -1 : 1;
                }
                return a.name.localeCompare(b.name);
            });

            matches = matches.slice(0, 12);
            activeIndex = -1;
            dropdownEl.innerHTML = "";

            matches.forEach((item) => {
                const btn = document.createElement("button");
                btn.type = "button";
                btn.className = "autocomplete-option";
                btn.setAttribute("role", "option");
                btn.innerHTML = `
                    <span>${highlightMatch(item.name, trimmed)}</span>
                    <span class="option-category">${escapeHtml(item.category)}</span>
                `;
                bindOptionTap(btn, () => {
                    addItem(item.name);
                    inputEl.value = "";
                    inputEl.focus();
                    renderSuggestions("");
                });
                dropdownEl.appendChild(btn);
            });

            const alreadyExists = catalog.some((i) => i.name.toLowerCase() === lower)
                    || selectedLower.has(lower);
            if (trimmed && !alreadyExists) {
                const customBtn = document.createElement("button");
                customBtn.type = "button";
                customBtn.className = "autocomplete-option autocomplete-custom";
                customBtn.setAttribute("role", "option");
                customBtn.innerHTML = `
                    <span><i class="bi bi-plus-circle me-1"></i>${escapeHtml(customPrefix)}: "${escapeHtml(trimmed)}"</span>
                    <span class="option-category">Custom</span>
                `;
                bindOptionTap(customBtn, () => {
                    addItem(trimmed);
                    inputEl.value = "";
                    inputEl.focus();
                    renderSuggestions("");
                });
                dropdownEl.appendChild(customBtn);
            }

            if (dropdownEl.children.length > 0) {
                dropdownEl.classList.remove("d-none");
                inputEl.setAttribute("aria-expanded", "true");
            } else {
                close();
            }
        };

        tagBoxEl.addEventListener("click", () => inputEl.focus());

        inputEl.addEventListener("input", () => {
            if (inputEl.value.includes(",")) {
                addCommaSeparated(inputEl.value);
                inputEl.value = "";
                renderSuggestions("");
                return;
            }
            renderSuggestions(inputEl.value);
        });

        inputEl.addEventListener("focus", () => renderSuggestions(inputEl.value));

        inputEl.addEventListener("keydown", (event) => {
            const options = dropdownEl.querySelectorAll(".autocomplete-option");

            if (event.key === "ArrowDown" && !dropdownEl.classList.contains("d-none") && options.length) {
                event.preventDefault();
                activeIndex = (activeIndex + 1) % options.length;
                highlightActiveOption(options, activeIndex);
            } else if (event.key === "ArrowUp" && !dropdownEl.classList.contains("d-none") && options.length) {
                event.preventDefault();
                activeIndex = (activeIndex - 1 + options.length) % options.length;
                highlightActiveOption(options, activeIndex);
            } else if (event.key === "Enter") {
                event.preventDefault();
                if (!dropdownEl.classList.contains("d-none") && activeIndex >= 0 && options[activeIndex]) {
                    options[activeIndex].click();
                } else if (inputEl.value.trim()) {
                    addItem(inputEl.value.trim());
                    inputEl.value = "";
                    renderSuggestions("");
                }
            } else if (event.key === "Backspace" && !inputEl.value && selected.length > 0) {
                removeByIndex(selected.length - 1);
                renderSuggestions("");
            } else if (event.key === "Escape") {
                close();
            }
        });

        clearBtnEl.addEventListener("click", () => {
            clearAll();
            renderSuggestions("");
            inputEl.focus();
        });

        syncUi();

        return {
            getItems: () => [...selected],
            addItem,
            addCommaSeparated,
            setItems,
            clearAll,
            close,
            commitPendingInput: () => {
                if (inputEl.value.trim()) {
                    addCommaSeparated(inputEl.value);
                    inputEl.value = "";
                }
            }
        };
    }

    /* -------------------------------------------------------------------------- */
    /* Wire All Smart Fields                                                      */
    /* -------------------------------------------------------------------------- */

    const educationControl = setupSingleAutocomplete({
        inputEl: educationInput,
        dropdownEl: document.getElementById("educationDropdown"),
        clearBtnEl: document.getElementById("clearEducationBtn"),
        items: EDUCATION_OPTIONS,
        defaultCategory: "Degree",
        customLabel: "Use custom education",
        normalizeDots: true,
        maxItems: 10
    });

    const roleControl = setupSingleAutocomplete({
        inputEl: roleInput,
        dropdownEl: document.getElementById("roleDropdown"),
        clearBtnEl: document.getElementById("clearRoleBtn"),
        items: JOB_ROLES,
        defaultCategory: "Role",
        customLabel: "Use custom job role",
        normalizeDots: false,
        maxItems: 12
    });

    const locationControl = setupSingleAutocomplete({
        inputEl: locationInput,
        dropdownEl: document.getElementById("locationDropdown"),
        clearBtnEl: document.getElementById("clearLocationBtn"),
        items: LOCATION_OPTIONS,
        defaultCategory: "Location",
        customLabel: "Use custom location",
        normalizeDots: false,
        maxItems: 13
    });

    const languagesControl = createChipAutocomplete({
        tagBoxEl: document.getElementById("languagesTagBox"),
        chipsWrapEl: document.getElementById("selectedLanguagesChips"),
        inputEl: document.getElementById("languagesSearchInput"),
        dropdownEl: document.getElementById("languagesDropdown"),
        hiddenInputEl: document.getElementById("programmingLanguages"),
        countEl: document.getElementById("selectedLanguagesCount"),
        clearBtnEl: document.getElementById("clearLanguagesBtn"),
        catalog: PROGRAMMING_LANGUAGES,
        emptyPlaceholder: "Type a language (e.g., Java, Python, C++, TypeScript, SQL) and press Enter...",
        filledPlaceholder: "Add another language...",
        customPrefix: "Add custom language",
        chipExtraClass: "lang-chip"
    });

    const skillsControl = createChipAutocomplete({
        tagBoxEl: document.getElementById("skillsTagBox"),
        chipsWrapEl: document.getElementById("selectedSkillsChips"),
        inputEl: document.getElementById("skillsSearchInput"),
        dropdownEl: document.getElementById("skillsDropdown"),
        hiddenInputEl: document.getElementById("technicalSkills"),
        countEl: document.getElementById("selectedSkillsCount"),
        clearBtnEl: document.getElementById("clearSkillsBtn"),
        catalog: SKILLS_CATALOG,
        emptyPlaceholder: "Type a skill (e.g., P for Python, PostgreSQL, PyTorch, Power BI) and press Enter...",
        filledPlaceholder: "Add another skill...",
        customPrefix: "Add custom skill",
        onAddItem: (addedSkill) => {
            if (PROGRAMMING_LANGUAGE_SET.has(addedSkill.toLowerCase())) {
                languagesControl.addItem(addedSkill, { silentDuplicate: true });
            }
        }
    });

    quickDegreePills.forEach((btn) => {
        btn.addEventListener("click", () => {
            const prefix = btn.getAttribute("data-edu-prefix") || "";
            educationInput.value = prefix;
            educationControl.syncClearBtn();
            educationInput.focus();
            educationControl.render(prefix);
        });
    });

    quickLocationPills.forEach((btn) => {
        btn.addEventListener("click", () => {
            const value = btn.getAttribute("data-loc-value") || "";
            locationControl.selectValue(value);
        });
    });

    document.addEventListener("click", (event) => {
        const insideWrapper = event.target.closest(".autocomplete-wrapper")
                || event.target.closest("[data-edu-prefix]")
                || event.target.closest("[data-loc-value]");
        if (!insideWrapper) {
            closeOtherDropdowns(null);
        }
    });

    /* -------------------------------------------------------------------------- */
    /* Sample Profile, Reset & Submission                                         */
    /* -------------------------------------------------------------------------- */

    document.addEventListener("DOMContentLoaded", () => {
        checkLiveJobFeed();
        restoreAuthenticatedSession();
        educationControl.syncClearBtn();
        roleControl.syncClearBtn();
        locationControl.syncClearBtn();

        if (authModalEl && window.bootstrap && window.bootstrap.Modal) {
            authModalInstance = new window.bootstrap.Modal(authModalEl);
        }

        // Collapse mobile hamburger menu automatically when a section link is tapped
        const mainNav = document.getElementById("mainNav");
        if (mainNav && window.bootstrap && window.bootstrap.Collapse) {
            mainNav.querySelectorAll(".nav-link").forEach((link) => {
                link.addEventListener("click", () => {
                    const collapseInstance = window.bootstrap.Collapse.getInstance(mainNav);
                    if (collapseInstance) {
                        collapseInstance.hide();
                    }
                });
            });
        }
    });

    /* -------------------------------------------------------------------------- */
    /* Authentication, Saved Profile & Resume Upload                              */
    /* -------------------------------------------------------------------------- */

    function getAuthToken() {
        try {
            return window.localStorage.getItem(AUTH_TOKEN_KEY) || "";
        } catch {
            return "";
        }
    }

    function setAuthToken(token) {
        try {
            if (token) {
                window.localStorage.setItem(AUTH_TOKEN_KEY, token);
            } else {
                window.localStorage.removeItem(AUTH_TOKEN_KEY);
            }
        } catch {
            // Ignore storage errors in restricted private browsing modes
        }
    }

    function buildAuthHeaders(extra = {}) {
        const headers = { ...extra };
        const token = getAuthToken();
        if (token) {
            headers.Authorization = `Bearer ${token}`;
        }
        return headers;
    }

    function openAuthModal(mode = "login") {
        switchAuthTab(mode);
        hideAuthError();
        if (!authModalInstance && authModalEl && window.bootstrap && window.bootstrap.Modal) {
            authModalInstance = new window.bootstrap.Modal(authModalEl);
        }
        if (authModalInstance) {
            authModalInstance.show();
        }
    }

    function switchAuthTab(mode) {
        hideAuthError();
        if (mode === "signup") {
            tabSignupBtn.classList.add("active");
            tabLoginBtn.classList.remove("active");
            signupForm.classList.remove("d-none");
            loginForm.classList.add("d-none");
            authModalTitle.textContent = "Create Your CareerAI Account";
        } else {
            tabLoginBtn.classList.add("active");
            tabSignupBtn.classList.remove("active");
            loginForm.classList.remove("d-none");
            signupForm.classList.add("d-none");
            authModalTitle.textContent = "Sign In to Your Account";
        }
    }

    function showAuthError(message) {
        authErrorAlert.textContent = message;
        authErrorAlert.classList.remove("d-none");
    }

    function hideAuthError() {
        authErrorAlert.textContent = "";
        authErrorAlert.classList.add("d-none");
    }

    function showFeedbackBanner(el, message, type = "success") {
        el.className = `alert alert-${type} py-2 px-3 small mt-3 mb-0`;
        el.textContent = message;
        el.classList.remove("d-none");
    }

    function applyAuthenticatedUi(user, profile) {
        currentUser = user;
        const isLoggedIn = Boolean(user);

        navAuthGuest.classList.toggle("d-none", isLoggedIn);
        navAuthGuest.classList.toggle("d-flex", !isLoggedIn);
        navAuthUser.classList.toggle("d-none", !isLoggedIn);
        navAuthUser.classList.toggle("d-flex", isLoggedIn);
        navProfileItem.classList.toggle("d-none", !isLoggedIn);
        navResumeItem.classList.toggle("d-none", !isLoggedIn);

        guestAccountCallout.classList.toggle("d-none", isLoggedIn);
        memberWorkspace.classList.toggle("d-none", !isLoggedIn);
        saveProfileBtn.classList.toggle("d-none", !isLoggedIn);
        profileEmailCol.classList.toggle("d-none", !isLoggedIn);
        resumeExtraFields.classList.toggle("d-none", !isLoggedIn);

        if (isLoggedIn) {
            navUserName.textContent = user.name || user.email || "Member";
            if (profile) {
                populateFormFromProfile(profile);
                updateSavedProfileCard(profile);
            }
        } else {
            profileSaveFeedback.classList.add("d-none");
            resumeFeedbackAlert.classList.add("d-none");
            latestResumeMeta.classList.add("d-none");
        }
    }

    function updateSavedProfileCard(profile) {
        savedProfileName.textContent = profile.fullName || (currentUser && currentUser.name) || "Candidate";
        savedProfileEmail.textContent = profile.email || (currentUser && currentUser.email) || "";
        savedProfileRole.textContent = profile.preferredJobRole || "Not set yet";
        savedProfileEdu.textContent = profile.education || "Not set yet";
        savedProfileLoc.textContent = profile.preferredLocation || "Flexible / Any";
        savedProfileUpdated.textContent = profile.updatedAt
                ? new Date(profile.updatedAt).toLocaleString()
                : "Just now";
        profileSavedStatusBadge.textContent = "Saved in DB";

        if (profile.latestResume) {
            showLatestResumeMeta(profile.latestResume);
        }
    }

    function showLatestResumeMeta(resume) {
        latestResumeName.textContent = `${resume.fileName} (${Math.max(1, Math.round(resume.fileSizeBytes / 1024))} KB)`;
        latestResumeTime.textContent = resume.uploadedAt
                ? `Uploaded ${new Date(resume.uploadedAt).toLocaleString()}`
                : "";
        latestResumeMeta.classList.remove("d-none");
    }

    function splitCsvValues(csv) {
        if (!csv || typeof csv !== "string") {
            return [];
        }
        return csv.split(",").map((s) => s.trim()).filter(Boolean);
    }

    function populateFormFromProfile(profile) {
        if (!profile) {
            return;
        }
        document.getElementById("name").value = profile.fullName || "";
        profileEmailInput.value = profile.email || (currentUser && currentUser.email) || "";

        if (profile.education) {
            educationControl.selectValue(profile.education);
        } else {
            educationInput.value = "";
            educationControl.syncClearBtn();
        }

        const langs = splitCsvValues(profile.programmingLanguages);
        const skills = splitCsvValues(profile.technicalSkills);
        languagesControl.setItems(langs);
        skillsControl.setItems(skills);

        experienceInput.value = profile.experienceLevel || "Entry-Level / Fresher (0–1 years)";

        if (profile.preferredJobRole) {
            roleControl.selectValue(profile.preferredJobRole);
        } else {
            roleInput.value = "";
            roleControl.syncClearBtn();
        }

        if (profile.preferredLocation) {
            locationControl.selectValue(profile.preferredLocation);
        } else {
            locationInput.value = "";
            locationControl.syncClearBtn();
        }

        experienceSummaryInput.value = profile.experienceSummary || "";
        projectsInput.value = profile.projects || "";
        certificationsInput.value = profile.certifications || "";
        resumeSummaryInput.value = profile.resumeSummary || "";
        closeOtherDropdowns(null);
    }

    function applyResumeExtractionToForm(extracted) {
        if (!extracted) {
            return;
        }
        if (extracted.extractedName) {
            document.getElementById("name").value = extracted.extractedName;
        }
        if (extracted.extractedEmail) {
            profileEmailInput.value = extracted.extractedEmail;
        }
        if (extracted.extractedEducation) {
            educationControl.selectValue(extracted.extractedEducation);
        }

        const mergedLangs = Array.from(new Set([
            ...languagesControl.getItems(),
            ...splitCsvValues(extracted.extractedProgrammingLanguages)
        ]));
        const mergedSkills = Array.from(new Set([
            ...skillsControl.getItems(),
            ...splitCsvValues(extracted.extractedSkills)
        ]));
        if (mergedLangs.length) {
            languagesControl.setItems(mergedLangs);
        }
        if (mergedSkills.length) {
            skillsControl.setItems(mergedSkills);
        }

        if (extracted.extractedExperienceLevel) {
            experienceInput.value = extracted.extractedExperienceLevel;
        }
        if (extracted.extractedPreferredRole) {
            roleControl.selectValue(extracted.extractedPreferredRole);
        }
        if (extracted.extractedExperience) {
            experienceSummaryInput.value = extracted.extractedExperience;
        }
        if (extracted.extractedProjects) {
            projectsInput.value = extracted.extractedProjects;
        }
        if (extracted.extractedCertifications) {
            certificationsInput.value = extracted.extractedCertifications;
        }
        if (extracted.extractedSummary) {
            resumeSummaryInput.value = extracted.extractedSummary;
        }

        profileSavedStatusBadge.textContent = "Unsaved edits";
        resumeExtraFields.classList.remove("d-none");
        showLatestResumeMeta(extracted);
        closeOtherDropdowns(null);
    }

    async function restoreAuthenticatedSession() {
        const token = getAuthToken();
        if (!token) {
            applyAuthenticatedUi(null, null);
            return;
        }
        try {
            const [meRes, profileRes] = await Promise.all([
                fetch(apiUrl("/api/auth/me"), { headers: buildAuthHeaders() }),
                fetch(apiUrl("/api/profile"), { headers: buildAuthHeaders() })
            ]);
            if (!meRes.ok || !profileRes.ok) {
                throw new Error("Session expired");
            }
            const user = await meRes.json();
            const profile = await profileRes.json();
            applyAuthenticatedUi(user, profile);
        } catch {
            setAuthToken("");
            applyAuthenticatedUi(null, null);
        }
    }

    async function loadSavedProfileFromServer() {
        if (!getAuthToken()) {
            return;
        }
        try {
            const res = await fetch(apiUrl("/api/profile"), { headers: buildAuthHeaders() });
            const data = await res.json().catch(() => null);
            if (!res.ok) {
                throw new Error((data && data.message) || "Unable to load saved profile.");
            }
            populateFormFromProfile(data);
            updateSavedProfileCard(data);
            showFeedbackBanner(profileSaveFeedback, "Loaded your latest saved profile from the database.", "info");
        } catch (err) {
            showFeedbackBanner(profileSaveFeedback, err.message, "danger");
        }
    }

    async function saveProfileToServer() {
        if (!getAuthToken()) {
            openAuthModal("login");
            return false;
        }

        skillsControl.commitPendingInput();
        languagesControl.commitPendingInput();

        const payload = {
            fullName: document.getElementById("name").value.trim(),
            email: profileEmailInput.value.trim(),
            education: educationInput.value.trim(),
            technicalSkills: skillsControl.getItems().join(", "),
            programmingLanguages: languagesControl.getItems().join(", "),
            experienceLevel: experienceInput.value.trim(),
            preferredJobRole: roleInput.value.trim(),
            preferredLocation: locationInput.value.trim(),
            experienceSummary: experienceSummaryInput.value.trim(),
            projects: projectsInput.value.trim(),
            certifications: certificationsInput.value.trim(),
            resumeSummary: resumeSummaryInput.value.trim()
        };

        if (!payload.fullName) {
            showFeedbackBanner(profileSaveFeedback, "Please enter your Full Name before saving your profile.", "danger");
            return false;
        }

        saveProfileBtn.disabled = true;
        saveProfileBtn.innerHTML = `<span class="spinner-border spinner-border-sm me-2" role="status"></span>Saving...`;
        try {
            const res = await fetch(apiUrl("/api/profile"), {
                method: "PUT",
                headers: buildAuthHeaders({ "Content-Type": "application/json" }),
                body: JSON.stringify(payload)
            });
            const data = await res.json().catch(() => null);
            if (!res.ok) {
                throw new Error((data && data.message) || "Could not save profile.");
            }
            if (currentUser) {
                currentUser.name = data.fullName || currentUser.name;
            }
            applyAuthenticatedUi(currentUser, data);
            showFeedbackBanner(profileSaveFeedback, "Your profile and resume details have been saved securely.", "success");
            return true;
        } catch (err) {
            showFeedbackBanner(profileSaveFeedback, err.message || "Unable to save profile.", "danger");
            return false;
        } finally {
            saveProfileBtn.disabled = false;
            saveProfileBtn.innerHTML = `<i class="bi bi-cloud-check me-2"></i>Save Profile`;
        }
    }

    async function handleResumeFileUpload(file) {
        if (!file) {
            return;
        }
        if (!getAuthToken()) {
            openAuthModal("login");
            return;
        }

        const lower = file.name.toLowerCase();
        if (!lower.endsWith(".pdf") && !lower.endsWith(".docx")) {
            showFeedbackBanner(resumeFeedbackAlert, "Unsupported file format. Please upload a .pdf or .docx resume.", "danger");
            return;
        }
        if (file.size > MAX_RESUME_BYTES) {
            showFeedbackBanner(resumeFeedbackAlert, "File size exceeds 5 MB. Please upload a smaller resume.", "danger");
            return;
        }

        selectedResumeFilename.textContent = file.name;
        resumeFeedbackAlert.classList.add("d-none");
        resumeUploadSpinner.classList.remove("d-none");
        resumeUploadSpinner.classList.add("d-flex");

        const formData = new FormData();
        formData.append("file", file);

        try {
            const res = await fetch(apiUrl("/api/resume/upload"), {
                method: "POST",
                headers: buildAuthHeaders(),
                body: formData
            });
            const data = await res.json().catch(() => null);
            if (!res.ok) {
                throw new Error((data && data.message) || `Resume upload failed (${res.status}).`);
            }
            applyResumeExtractionToForm(data);
            showFeedbackBanner(
                    resumeFeedbackAlert,
                    "Resume parsed! Review or edit the populated profile fields below, then click Save Profile.",
                    "success");
            document.getElementById("profile-section").scrollIntoView({ behavior: "smooth", block: "start" });
        } catch (err) {
            showFeedbackBanner(resumeFeedbackAlert, err.message || "Unable to parse resume file.", "danger");
        } finally {
            resumeUploadSpinner.classList.add("d-none");
            resumeUploadSpinner.classList.remove("d-flex");
            resumeFileInput.value = "";
        }
    }

    openLoginBtn.addEventListener("click", () => openAuthModal("login"));
    bannerLoginBtn.addEventListener("click", () => openAuthModal("login"));
    openSignupBtn.addEventListener("click", () => openAuthModal("signup"));
    bannerSignupBtn.addEventListener("click", () => openAuthModal("signup"));
    tabLoginBtn.addEventListener("click", () => switchAuthTab("login"));
    tabSignupBtn.addEventListener("click", () => switchAuthTab("signup"));
    saveProfileBtn.addEventListener("click", saveProfileToServer);
    reloadProfileBtn.addEventListener("click", loadSavedProfileFromServer);

    document.querySelectorAll(".toggle-password-btn").forEach((btn) => {
        btn.addEventListener("click", () => {
            const targetId = btn.getAttribute("data-target");
            const input = document.getElementById(targetId);
            if (!input) {
                return;
            }
            const nextType = input.type === "password" ? "text" : "password";
            input.type = nextType;
            btn.innerHTML = nextType === "password" ? `<i class="bi bi-eye"></i>` : `<i class="bi bi-eye-slash"></i>`;
        });
    });

    loginForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        hideAuthError();

        const email = document.getElementById("loginEmail").value.trim();
        const password = document.getElementById("loginPassword").value;
        if (!email || !password) {
            showAuthError("Please enter both your email address and password.");
            return;
        }

        loginSubmitBtn.disabled = true;
        loginSubmitBtn.innerHTML = `<span class="spinner-border spinner-border-sm me-2"></span>Signing In...`;
        try {
            const res = await fetch(apiUrl("/api/auth/login"), {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ email, password })
            });
            const data = await res.json().catch(() => null);
            if (!res.ok) {
                throw new Error((data && data.message) || "Sign in failed.");
            }
            setAuthToken(data.token);
            applyAuthenticatedUi(data.user, data.profile);
            loginForm.reset();
            if (authModalInstance) {
                authModalInstance.hide();
            }
        } catch (err) {
            showAuthError(err.message || "Unable to sign in right now.");
        } finally {
            loginSubmitBtn.disabled = false;
            loginSubmitBtn.innerHTML = `<i class="bi bi-box-arrow-in-right me-2"></i>Sign In`;
        }
    });

    signupForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        hideAuthError();

        const name = document.getElementById("signupName").value.trim();
        const email = document.getElementById("signupEmail").value.trim();
        const password = document.getElementById("signupPassword").value;
        const confirmPassword = document.getElementById("signupConfirmPassword").value;

        if (!name || !email || !password) {
            showAuthError("Please fill in your name, email, and password.");
            return;
        }
        if (password !== confirmPassword) {
            showAuthError("Passwords do not match.");
            return;
        }
        if (password.length < 8 || !/[A-Za-z]/.test(password) || !/[0-9]/.test(password)) {
            showAuthError("Password must be at least 8 characters and include at least one letter and one number.");
            return;
        }

        signupSubmitBtn.disabled = true;
        signupSubmitBtn.innerHTML = `<span class="spinner-border spinner-border-sm me-2"></span>Creating Account...`;
        try {
            const res = await fetch(apiUrl("/api/auth/signup"), {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ name, email, password })
            });
            const data = await res.json().catch(() => null);
            if (!res.ok) {
                throw new Error((data && data.message) || "Sign up failed.");
            }
            setAuthToken(data.token);
            applyAuthenticatedUi(data.user, data.profile);
            signupForm.reset();
            if (authModalInstance) {
                authModalInstance.hide();
            }
        } catch (err) {
            showAuthError(err.message || "Unable to create account right now.");
        } finally {
            signupSubmitBtn.disabled = false;
            signupSubmitBtn.innerHTML = `<i class="bi bi-person-plus-fill me-2"></i>Create Account`;
        }
    });

    logoutBtn.addEventListener("click", async () => {
        try {
            if (getAuthToken()) {
                await fetch(apiUrl("/api/auth/logout"), {
                    method: "POST",
                    headers: buildAuthHeaders()
                });
            }
        } catch {
            // Clear client session regardless of transient network failure
        }
        setAuthToken("");
        applyAuthenticatedUi(null, null);
    });

    chooseResumeBtn.addEventListener("click", () => resumeFileInput.click());
    resumeFileInput.addEventListener("change", (event) => {
        const file = event.target.files && event.target.files[0];
        handleResumeFileUpload(file);
    });

    ["dragenter", "dragover"].forEach((evt) => {
        resumeDropzone.addEventListener(evt, (e) => {
            e.preventDefault();
            resumeDropzone.classList.add("drag-over");
        });
    });
    ["dragleave", "drop"].forEach((evt) => {
        resumeDropzone.addEventListener(evt, (e) => {
            e.preventDefault();
            resumeDropzone.classList.remove("drag-over");
        });
    });
    resumeDropzone.addEventListener("drop", (e) => {
        const file = e.dataTransfer && e.dataTransfer.files && e.dataTransfer.files[0];
        handleResumeFileUpload(file);
    });

    fillSampleBtn.addEventListener("click", () => {
        document.getElementById("name").value = "Priya Sharma";
        educationControl.selectValue("B.Tech Computer Science");

        languagesControl.setItems(["Java", "Python", "SQL", "JavaScript"]);
        skillsControl.setItems([
            "Java",
            "Spring Boot",
            "REST APIs",
            "PostgreSQL",
            "Docker",
            "Git",
            "Python",
            "Microservices"
        ]);

        experienceInput.value = "Junior (1–3 years)";
        roleControl.selectValue("Java Developer");
        locationControl.selectValue("Remote");
        closeOtherDropdowns(null);
        hideError();
    });

    resetBtn.addEventListener("click", () => {
        profileForm.reset();
        skillsControl.clearAll();
        languagesControl.clearAll();
        experienceInput.value = "Entry-Level / Fresher (0–1 years)";
        educationControl.syncClearBtn();
        roleControl.syncClearBtn();
        locationControl.syncClearBtn();
        closeOtherDropdowns(null);
        hideError();
        resultsSection.classList.add("d-none");
        latestRecommendedJobs = [];
    });

    dismissErrorBtn.addEventListener("click", hideError);
    remoteOnlyToggle.addEventListener("change", renderFilteredJobs);
    minMatchFilter.addEventListener("change", renderFilteredJobs);

    profileForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        hideError();
        closeOtherDropdowns(null);

        skillsControl.commitPendingInput();
        languagesControl.commitPendingInput();

        const selectedSkills = skillsControl.getItems();
        const selectedLanguages = languagesControl.getItems();

        const payload = {
            name: document.getElementById("name").value.trim(),
            education: educationInput.value.trim(),
            technicalSkills: selectedSkills.join(", "),
            programmingLanguages: selectedLanguages.join(", "),
            experienceLevel: experienceInput.value.trim(),
            preferredJobRole: roleInput.value.trim(),
            preferredLocation: locationInput.value.trim(),
            experienceSummary: experienceSummaryInput ? experienceSummaryInput.value.trim() : "",
            projects: projectsInput ? projectsInput.value.trim() : "",
            certifications: certificationsInput ? certificationsInput.value.trim() : "",
            resumeSummary: resumeSummaryInput ? resumeSummaryInput.value.trim() : ""
        };

        if (!payload.name || !payload.education || !payload.preferredJobRole
                || (!payload.technicalSkills && !payload.programmingLanguages)) {
            showError("Please enter your Name, Education, at least one Skill or Programming Language, and your Preferred Job Role.");
            return;
        }

        setLoading(true);
        resultsSection.classList.add("d-none");

        try {
            const response = await fetch(apiUrl("/api/recommendations"), {
                method: "POST",
                headers: buildAuthHeaders({
                    "Content-Type": "application/json"
                }),
                body: JSON.stringify(payload)
            });

            const data = await response.json().catch(() => null);

            if (!response.ok) {
                const isMissingBackendBase = response.status === 404 && !getApiBaseUrl();
                const msg = data && data.message
                        ? data.message
                        : isMissingBackendBase
                                ? "API endpoint not found (404). Make sure config.js sets API_BASE_URL to your Render backend and redeploy Vercel."
                                : `Server responded with status ${response.status}. Please try again.`;
                throw new Error(msg);
            }

            renderDashboard(data);
        } catch (err) {
            showError(err.message || "Unable to connect to the backend recommendation service.");
        } finally {
            setLoading(false);
        }
    });

    /* -------------------------------------------------------------------------- */
    /* Dashboard Rendering & Helpers                                              */
    /* -------------------------------------------------------------------------- */

    function getApiBaseUrl() {
        const rawBase = (window.APP_CONFIG && window.APP_CONFIG.API_BASE_URL) ? window.APP_CONFIG.API_BASE_URL : "";
        return String(rawBase).trim().replace(/\/+$/, "");
    }

    function apiUrl(path) {
        return `${getApiBaseUrl()}${path}`;
    }

    async function checkLiveJobFeed() {
        try {
            const res = await fetch(apiUrl("/api/jobs/listings?limit=5"));
            if (!res.ok) {
                throw new Error("Feed unavailable");
            }
            const listings = await res.json();
            if (Array.isArray(listings) && listings.length > 0) {
                liveFeedBadge.innerHTML = `<i class="bi bi-broadcast me-1"></i>Arbeitnow Live Feed Connected`;
            } else {
                liveFeedBadge.innerHTML = `<i class="bi bi-exclamation-circle me-1"></i>Job Feed Empty`;
            }
        } catch {
            liveFeedBadge.innerHTML = `<i class="bi bi-wifi-off me-1"></i>Live Feed Offline`;
        }
    }

    function setLoading(isLoading) {
        if (isLoading) {
            submitBtn.disabled = true;
            submitBtn.innerHTML = `<span class="spinner-border spinner-border-sm me-2" role="status"></span>Analyzing...`;
            loadingSection.classList.remove("d-none");
            loadingStepText.textContent = "Fetching live job openings from Arbeitnow...";

            loadingTimer = window.setTimeout(() => {
                loadingStepText.textContent = "Comparing your education, languages, skills, and preferences with Google Gemini AI...";
            }, 1800);

            loadingSection.scrollIntoView({ behavior: "smooth", block: "center" });
        } else {
            submitBtn.disabled = false;
            submitBtn.innerHTML = `<i class="bi bi-stars me-2"></i>Find Matching Jobs`;
            loadingSection.classList.add("d-none");
            if (loadingTimer) {
                window.clearTimeout(loadingTimer);
                loadingTimer = null;
            }
        }
    }

    function showError(message) {
        errorMessage.textContent = message;
        errorAlert.classList.remove("d-none");
        errorAlert.classList.add("d-flex");
        errorAlert.scrollIntoView({ behavior: "smooth", block: "center" });
    }

    function hideError() {
        errorAlert.classList.add("d-none");
        errorAlert.classList.remove("d-flex");
    }

    function renderDashboard(data) {
        latestRecommendedJobs = Array.isArray(data.recommendedJobs) ? data.recommendedJobs : [];

        dashboardTitle.textContent = `Recommendations for ${data.candidateName || "You"}`;
        profileSummaryText.textContent = data.profileSummary || "";

        metricTotalJobs.textContent = data.totalJobsAnalyzed ?? 0;
        metricEvaluated.textContent = data.candidateJobsEvaluated ?? 0;
        metricMatched.textContent = latestRecommendedJobs.length;

        statusMessageBox.textContent = data.statusMessage || "";
        statusMessageBox.className = "alert mb-0 rounded-3 py-2 px-3 small fw-medium "
                + (data.hasRelevantMatches ? "alert-success" : "alert-warning");

        renderImprovements(data.profileImprovements || []);

        remoteOnlyToggle.checked = false;
        minMatchFilter.value = "0";
        renderFilteredJobs();

        resultsSection.classList.remove("d-none");
        resultsSection.scrollIntoView({ behavior: "smooth", block: "start" });
    }

    function renderImprovements(improvements) {
        improvementsList.innerHTML = "";
        if (!improvements.length) {
            improvementsList.innerHTML = `<li class="col-12 text-muted small">No additional profile suggestions at this time.</li>`;
            return;
        }
        improvements.forEach((tip) => {
            const li = document.createElement("li");
            li.className = "col-md-6";
            li.innerHTML = `
                <div class="advice-item h-100 d-flex align-items-start gap-2">
                    <i class="bi bi-arrow-up-right-circle-fill text-teal mt-1 flex-shrink-0"></i>
                    <span>${escapeHtml(tip)}</span>
                </div>
            `;
            improvementsList.appendChild(li);
        });
    }

    function renderFilteredJobs() {
        const remoteOnly = remoteOnlyToggle.checked;
        const minMatch = Number(minMatchFilter.value) || 0;

        const filtered = latestRecommendedJobs.filter((job) => {
            if (remoteOnly && !job.remote) {
                return false;
            }
            return (job.matchPercentage ?? 0) >= minMatch;
        });

        jobsGrid.innerHTML = "";

        if (filtered.length === 0) {
            noJobsCard.classList.remove("d-none");
            noJobsMessage.textContent = latestRecommendedJobs.length === 0
                    ? "The live Arbeitnow job feed did not contain sufficiently relevant openings for your current profile criteria. Try updating your preferred role or location."
                    : "No recommended jobs match the active Remote / Match % filter.";
            return;
        }

        noJobsCard.classList.add("d-none");

        filtered.forEach((job) => {
            const col = document.createElement("div");
            col.className = "col-lg-6";

            const pct = Math.max(0, Math.min(100, Number(job.matchPercentage) || 0));
            const matchBadgeClass = pct >= 75 ? "match-high" : pct >= 50 ? "match-medium" : "match-low";

            const matchingSkillsHtml = (job.matchingSkills && job.matchingSkills.length)
                    ? job.matchingSkills.map((s) => `<span class="skill-chip skill-match"><i class="bi bi-check2 me-1"></i>${escapeHtml(s)}</span>`).join("")
                    : `<span class="text-muted small">Transferable profile alignment</span>`;

            const missingSkillsHtml = (job.missingSkills && job.missingSkills.length)
                    ? job.missingSkills.map((s) => `<span class="skill-chip skill-missing"><i class="bi bi-plus-circle me-1"></i>${escapeHtml(s)}</span>`).join("")
                    : `<span class="text-success small fw-semibold"><i class="bi bi-patch-check me-1"></i>No major skill gaps detected</span>`;

            const jobTypeBadges = (job.jobTypes && job.jobTypes.length)
                    ? job.jobTypes.slice(0, 2).map((t) => `<span class="badge bg-light text-secondary border">${escapeHtml(t)}</span>`).join(" ")
                    : "";

            const remoteBadge = job.remote
                    ? `<span class="badge bg-success-subtle text-success"><i class="bi bi-globe2 me-1"></i>Remote</span>`
                    : "";

            const safeUrl = sanitizeUrl(job.applyUrl);

            col.innerHTML = `
                <article class="card job-card h-100 p-4 d-flex flex-column">
                    <div class="d-flex flex-wrap flex-sm-nowrap justify-content-between align-items-start gap-2 gap-sm-3 mb-2">
                        <div class="job-card-header-meta">
                            <h4 class="h5 fw-bold mb-1 job-card-title">${escapeHtml(job.title)}</h4>
                            <div class="text-secondary fw-medium small">
                                <i class="bi bi-building me-1 text-indigo"></i>${escapeHtml(job.company)}
                                <span class="mx-2">&bull;</span>
                                <i class="bi bi-geo-alt me-1 text-teal"></i>${escapeHtml(job.location)}
                            </div>
                        </div>
                        <span class="match-badge ${matchBadgeClass} flex-shrink-0">${pct}% Match</span>
                    </div>

                    <div class="d-flex flex-wrap gap-1 mb-3">
                        ${remoteBadge}
                        ${jobTypeBadges}
                    </div>

                    <div class="progress match-progress mb-3" role="progressbar" aria-valuenow="${pct}" aria-valuemin="0" aria-valuemax="100">
                        <div class="progress-bar" style="width: ${pct}%"></div>
                    </div>

                    <div class="mb-3">
                        <div class="small fw-bold text-uppercase text-muted mb-1">Matching Skills</div>
                        <div>${matchingSkillsHtml}</div>
                    </div>

                    <div class="mb-3">
                        <div class="small fw-bold text-uppercase text-muted mb-1">Missing Skills / Gaps</div>
                        <div>${missingSkillsHtml}</div>
                    </div>

                    <div class="why-box mb-4">
                        <div class="fw-bold small text-indigo mb-1"><i class="bi bi-chat-square-text me-1"></i>Why This Job Is Recommended</div>
                        <div>${escapeHtml(job.whyRecommended)}</div>
                    </div>

                    <div class="mt-auto pt-2 d-grid d-sm-flex justify-content-sm-end">
                        ${safeUrl
                            ? `<a href="${safeUrl}" target="_blank" rel="noopener noreferrer" class="btn btn-primary-indigo fw-semibold px-4 py-2">
                                   Apply Now <i class="bi bi-box-arrow-up-right ms-1"></i>
                               </a>`
                            : `<button type="button" class="btn btn-secondary py-2" disabled>Apply Link Unavailable</button>`
                        }
                    </div>
                </article>
            `;
            jobsGrid.appendChild(col);
        });
    }

    function highlightActiveOption(options, activeIndex) {
        options.forEach((opt, idx) => {
            if (idx === activeIndex) {
                opt.classList.add("active");
                opt.scrollIntoView({ block: "nearest" });
            } else {
                opt.classList.remove("active");
            }
        });
    }

    function highlightMatch(text, query) {
        if (!query) {
            return escapeHtml(text);
        }
        const lowerText = text.toLowerCase();
        const lowerQuery = query.toLowerCase();
        const idx = lowerText.indexOf(lowerQuery);
        if (idx === -1) {
            return escapeHtml(text);
        }
        const before = escapeHtml(text.slice(0, idx));
        const match = escapeHtml(text.slice(idx, idx + query.length));
        const after = escapeHtml(text.slice(idx + query.length));
        return `${before}<mark>${match}</mark>${after}`;
    }

    function normalizeCompact(text) {
        return text.toLowerCase().replace(/[.\s()-]/g, "");
    }

    function sanitizeUrl(url) {
        if (!url || typeof url !== "string") {
            return "";
        }
        const trimmed = url.trim();
        if (trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
            return escapeHtml(trimmed);
        }
        return "";
    }

    function escapeHtml(text) {
        if (text === null || text === undefined) {
            return "";
        }
        return String(text)
                .replace(/&/g, "&amp;")
                .replace(/</g, "&lt;")
                .replace(/>/g, "&gt;")
                .replace(/"/g, "&quot;")
                .replace(/'/g, "&#39;");
    }
})();
