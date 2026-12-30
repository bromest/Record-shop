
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

function loadHome()
{
    templateBuilder.build('home',{},'main')

    productService.search();
    categoryService.getAllCategories(loadCategories);
}

function editProfile()
{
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
    cartService.loadCartPage();
}

function showOrders(highlightOrderId = null)
{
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

function toggleHeroSpin()
{
    const disc = document.getElementById("hero-disc");
    const btn = document.getElementById("spin-toggle");
    if (!disc || !btn) return;

    const isSpinning = disc.classList.toggle("spinning");
    btn.innerText = isSpinning ? "Pause disc" : "Spin disc";
}

function addStaffPickToCart(btn)
{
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
