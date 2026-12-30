
function showLoginForm()
{
    templateBuilder.build('login-form', {}, 'login');
}

function showRegisterForm()
{
    templateBuilder.build('register-form', {}, 'login');
}

function register()
{
    const username = document.getElementById("register-username").value.trim();
    const password = document.getElementById("register-password").value;
    const confirm = document.getElementById("register-confirm").value;

    if (!username || !password)
    {
        templateBuilder.append("error", { error: "Username and password are required." }, "errors");
        return;
    }
    if (password !== confirm)
    {
        templateBuilder.append("error", { error: "Passwords do not match." }, "errors");
        return;
    }

    userService.register(username, password, confirm);
    hideModalForm();
}

function hideModalForm()
{
    templateBuilder.clear('login');
}

function login()
{
    const username = document.getElementById("username").value;
    const password = document.getElementById("password").value;

    userService.login(username, password);
    hideModalForm()
}

function showImageDetailForm(product, imageUrl)
{
    const imageDetail = {
        name: product,
        imageUrl: imageUrl
    };

    templateBuilder.build('image-detail',imageDetail,'login')
}

let currentNav = "home";

function setActiveNav(nav)
{
    currentNav = nav || "home";
    document.querySelectorAll("header [data-nav]").forEach(el => {
        const isActive = el.dataset.nav === currentNav;
        el.classList.toggle("active", isActive);
        if (el.tagName === "A")
        {
            if (isActive) el.setAttribute("aria-current", "page");
            else el.removeAttribute("aria-current");
        }
    });
}

function loadHome()
{
    stopHeroAudio();
    setActiveNav("home");
    templateBuilder.build('home',{},'main')

    productService.search();
    categoryService.getAllCategories(loadCategories);
}

function editProfile()
{
    stopHeroAudio();
    setActiveNav("profile");
    profileService.loadProfile();
}

function editProfileFields()
{
    profileService.showForm();
}

function cancelProfileEdit()
{
    profileService.render(profileService.profile, false);
}

function clearProfileForm()
{
    ["firstName", "lastName", "phone", "email", "address", "city", "state", "zip"].forEach(id => {
        const el = document.getElementById(id);
        if (el) el.value = "";
    });
}

function showDeleteProfileModal()
{
    templateBuilder.build("delete-profile-modal", {}, "login");
}

function updateDeleteConfirmButton()
{
    const input = document.getElementById("delete-confirm-input");
    const btn = document.getElementById("confirm-delete-profile-btn");
    if (!input || !btn) return;

    btn.disabled = input.value.trim().toLowerCase() !== "delete";
}

function confirmDeleteProfile()
{
    const input = document.getElementById("delete-confirm-input");
    if (!input || input.value.trim().toLowerCase() !== "delete") return;

    profileService.deleteProfile();
}

function saveProfile()
{
    const firstName = document.getElementById("firstName").value;
    const lastName = document.getElementById("lastName").value;
    const phone = document.getElementById("phone").value;
    const email = document.getElementById("email").value;
    const address = document.getElementById("address").value;
    const city = document.getElementById("city").value;
    const state = document.getElementById("state").value;
    const zip = document.getElementById("zip").value;

    const profile = {
        firstName,
        lastName,
        phone,
        email,
        address,
        city,
        state,
        zip
    };

    profileService.updateProfile(profile);
}

function showCart()
{
    stopHeroAudio();
    setActiveNav("cart");
    cartService.loadCartPage();
}

function showOrders(highlightOrderId = null)
{
    stopHeroAudio();
    setActiveNav("orders");
    ordersService.loadOrders(highlightOrderId);
}

function clearCart()
{
    cartService.clearCart();
    cartService.loadCartPage();
}

function setCategory(control)
{
    const cat = control.value;
    productService.addCategoryFilter(cat);
    syncCategoryTabs(cat);
    productService.search();
}

function selectCategoryTab(catId)
{
    productService.addCategoryFilter(catId);
    syncCategoryTabs(catId);
    updateSubcategoryLabel(catId);
    updateActiveFilterCount();
    productService.search();
}

function updateSubcategoryLabel(catId)
{
    const label = document.getElementById("subcategory-label");
    if (!label) return;
    label.innerText = String(catId) === "3" ? "Finish / Color" : "Genre";
}

function syncCategoryTabs(catId)
{
    document.querySelectorAll(".tab-btn").forEach(btn => {
        btn.classList.toggle("active", String(btn.dataset.cat) === String(catId));
    });
}

function setSearchQuery(control)
{
    productService.searchQuery = control.value || "";
    updateActiveFilterCount();
    productService.search();
}

function setSortOrder(control)
{
    productService.sortOrder = control.value || "featured";
    productService.search();
}

function setSubcategory(control)
{
    productService.addSubcategoryFilter(control.value);
    updateActiveFilterCount();
    productService.search();

}

function applyPricePreset(minVal, maxVal, btn)
{
    const min = document.getElementById("min-price");
    const max = document.getElementById("max-price");
    const minDisplay = document.getElementById("min-price-display");
    const maxDisplay = document.getElementById("max-price-display");

    if (min) min.value = String(minVal);
    if (max) max.value = String(maxVal);
    if (minDisplay) minDisplay.innerText = String(minVal);
    if (maxDisplay) maxDisplay.innerText = String(maxVal);

    productService.addMinPriceFilter(minVal != 0 ? String(minVal) : "");
    productService.addMaxPriceFilter(maxVal != 2000 ? String(maxVal) : "");

    document.querySelectorAll(".preset-btn").forEach(b => b.classList.remove("active"));
    if (btn) btn.classList.add("active");

    updateActiveFilterCount();
    productService.search();
}

function syncPricePresetButtons()
{
    const min = document.getElementById("min-price");
    const max = document.getElementById("max-price");
    if (!min || !max) return;

    document.querySelectorAll(".preset-btn").forEach(btn => {
        const matches = String(btn.dataset.min) === String(min.value)
            && String(btn.dataset.max) === String(max.value);
        btn.classList.toggle("active", matches);
    });
}

function setFeaturedOnly(control)
{
    productService.featuredOnly = Boolean(control.checked);
    updateActiveFilterCount();
    productService.search();
}

function setInStockOnly(control)
{
    productService.inStockOnly = Boolean(control.checked);
    updateActiveFilterCount();
    productService.search();
}

function updateActiveFilterCount()
{
    const badge = document.getElementById("active-filter-count");
    if (!badge) return;

    let count = 0;
    if (productService.filter.cat) count++;
    if (productService.filter.minPrice) count++;
    if (productService.filter.maxPrice) count++;
    if (productService.filter.subCategory) count++;
    if (productService.featuredOnly) count++;
    if (productService.inStockOnly) count++;
    if (productService.searchQuery && productService.searchQuery.trim() !== "") count++;

    if (count > 0)
    {
        badge.innerText = String(count);
        badge.classList.remove("hidden");
    }
    else
    {
        badge.innerText = "0";
        badge.classList.add("hidden");
    }
}

function setMinPrice(control)
{
    // const slider = document.getElementById("min-price");
    const label = document.getElementById("min-price-display")
    label.innerText = control.value;

    const value = control.value != 0 ? control.value : "";
    productService.addMinPriceFilter(value)
    syncPricePresetButtons();
    updateActiveFilterCount();
    productService.search();

}

function setMaxPrice(control)
{
    // const slider = document.getElementById("min-price");
    const label = document.getElementById("max-price-display")
    label.innerText = control.value;

    const value = control.value != 2000 ? control.value : "";
    productService.addMaxPriceFilter(value)
    syncPricePresetButtons();
    updateActiveFilterCount();
    productService.search();

}

function closeError(control)
{
    setTimeout(() => {
        control.click();
    },3000);
}

const HERO_PREVIEW_TRACKS = [
    {
        name: "Tezeta (Nostalgia)",
        url: "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview211/v4/08/c3/cc/08c3ccbb-9a1f-aeca-3b74-86d1aa277b3b/mzaf_2503619412570844245.plus.aac.p.m4a"
    },
    {
        name: "Y\u00e8k\u00e8rmo S\u00e8w",
        url: "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview221/v4/ae/ce/24/aece24f3-2e97-d4e6-ee51-6bd07ff1adea/mzaf_8002313000311168086.plus.aac.p.m4a"
    },
    {
        name: "Y\u00e8gell\u00e9 Tezeta",
        url: "https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview221/v4/e5/6d/1d/e56d1d7c-7fd4-ef89-1e42-e6413ad217bd/mzaf_17964396284912018215.plus.aac.p.m4a"
    }
];

function formatPreviewTime(seconds)
{
    const s = Math.max(0, Math.floor(seconds || 0));
    return `${Math.floor(s / 60)}:${String(s % 60).padStart(2, "0")}`;
}

function wireHeroAudio(audio)
{
    if (!audio || audio.dataset.wired === "1") return;
    audio.dataset.wired = "1";

    audio.addEventListener("timeupdate", () => {
        const fill = document.getElementById("hero-progress-fill");
        const timeDisplay = document.getElementById("hero-time-display");
        const dur = audio.duration || 30;
        if (fill) fill.style.width = `${(audio.currentTime / dur) * 100}%`;
        if (timeDisplay) timeDisplay.innerText = `${formatPreviewTime(audio.currentTime)} / ${formatPreviewTime(dur)}`;
    });

    audio.addEventListener("ended", () => {
        const disc = document.getElementById("hero-disc");
        const btn = document.getElementById("spin-toggle");
        const fill = document.getElementById("hero-progress-fill");
        const timeDisplay = document.getElementById("hero-time-display");
        if (disc) disc.classList.remove("spinning");
        if (btn) btn.innerText = "Spin disc & play";
        if (fill) fill.style.width = "0%";
        if (timeDisplay) timeDisplay.innerText = "0:00 / 0:30";
    });
}

function stopHeroAudio()
{
    const audio = document.getElementById("hero-audio");
    if (!audio) return;
    audio.pause();
    audio.currentTime = 0;
}

function toggleHeroSpin()
{
    const disc = document.getElementById("hero-disc");
    const btn = document.getElementById("spin-toggle");
    const audio = document.getElementById("hero-audio");
    const statusEl = document.getElementById("hero-audio-status");
    if (!disc || !btn) return;

    if (!audio)
    {
        const isSpinning = disc.classList.toggle("spinning");
        btn.innerText = isSpinning ? "Pause disc" : "Spin disc";
        return;
    }

    wireHeroAudio(audio);

    if (audio.paused)
    {
        if (statusEl) statusEl.innerText = "Loading preview\u2026";
        audio.play()
            .then(() => {
                disc.classList.add("spinning");
                btn.innerText = "Pause disc";
                if (statusEl) statusEl.innerText = "";
            })
            .catch(() => {
                disc.classList.add("spinning");
                btn.innerText = "Pause disc";
                if (statusEl) statusEl.innerText = "Audio blocked or offline \u2014 spinning silently.";
            });
    }
    else
    {
        audio.pause();
        disc.classList.remove("spinning");
        btn.innerText = "Spin disc & play";
        if (statusEl) statusEl.innerText = "";
    }
}

function selectHeroTrack(index, pillBtn)
{
    const track = HERO_PREVIEW_TRACKS[index];
    const audio = document.getElementById("hero-audio");
    const disc = document.getElementById("hero-disc");
    const btn = document.getElementById("spin-toggle");
    const trackName = document.getElementById("hero-track-name");
    const fill = document.getElementById("hero-progress-fill");
    const timeDisplay = document.getElementById("hero-time-display");
    const statusEl = document.getElementById("hero-audio-status");
    if (!track || !audio) return;

    wireHeroAudio(audio);

    document.querySelectorAll(".track-pill").forEach(p => p.classList.remove("active"));
    if (pillBtn) pillBtn.classList.add("active");
    if (trackName) trackName.innerText = track.name;
    if (fill) fill.style.width = "0%";
    if (timeDisplay) timeDisplay.innerText = "0:00 / 0:30";

    audio.src = track.url;
    audio.play()
        .then(() => {
            if (disc) disc.classList.add("spinning");
            if (btn) btn.innerText = "Pause disc";
            if (statusEl) statusEl.innerText = "";
        })
        .catch(() => {
            if (statusEl) statusEl.innerText = "Click 'Spin disc & play' to start preview.";
        });
}

function seekHeroAudio(event)
{
    const audio = document.getElementById("hero-audio");
    if (!audio || !audio.duration) return;
    const rect = event.currentTarget.getBoundingClientRect();
    const pct = Math.min(1, Math.max(0, (event.clientX - rect.left) / rect.width));
    audio.currentTime = pct * audio.duration;
}

function addStaffPickToCart(btn)
{
    if (!userService.isLoggedIn())
    {
        showLoginForm();
        templateBuilder.append("error", { error: "Please sign in to add items to your cart." }, "errors");
        return;
    }

    // Resolve the actual database productId for Éthiopiques Vol. 4 CD dynamically
    axios.get(`${config.baseUrl}/products?cat=2&subCategory=Jazz`)
        .then(response => {
            const items = response.data || [];
            const pick = items.find(p => p.name && p.name.toLowerCase().includes("thiopiques"));
            if (!pick)
            {
                templateBuilder.append("error", { error: "Staff pick not found in database yet." }, "errors");
                return;
            }
            cartService.addToCart(pick.productId, btn);
        })
        .catch(() => {
            templateBuilder.append("error", { error: "Could not add staff pick." }, "errors");
        });
}

function resetFilters()
{
    const sub = document.getElementById("subcategory-select");
    const min = document.getElementById("min-price");
    const max = document.getElementById("max-price");
    const minDisplay = document.getElementById("min-price-display");
    const maxDisplay = document.getElementById("max-price-display");
    const featuredToggle = document.getElementById("featured-only");
    const inStockToggle = document.getElementById("in-stock-only");

    if (sub) sub.value = "";
    if (min) min.value = "0";
    if (max) max.value = "2000";
    if (minDisplay) minDisplay.innerText = "0";
    if (maxDisplay) maxDisplay.innerText = "2000";
    if (featuredToggle) featuredToggle.checked = false;
    if (inStockToggle) inStockToggle.checked = false;

    const searchInput = document.getElementById("catalog-search");
    const sortSelect = document.getElementById("catalog-sort");
    if (searchInput) searchInput.value = "";
    if (sortSelect) sortSelect.value = "featured";

    document.querySelectorAll(".preset-btn").forEach(b => b.classList.remove("active"));

    productService.searchQuery = "";
    productService.sortOrder = "featured";
    productService.featuredOnly = false;
    productService.inStockOnly = false;
    syncCategoryTabs(0);
    updateSubcategoryLabel(0);
    productService.clearCategoryFilter();
    productService.clearSubcategoryFilter();
    productService.clearMinPriceFilter();
    productService.clearMaxPriceFilter();
    updateActiveFilterCount();
    productService.search();
}

document.addEventListener('DOMContentLoaded', () => {

    loadHome();
});
