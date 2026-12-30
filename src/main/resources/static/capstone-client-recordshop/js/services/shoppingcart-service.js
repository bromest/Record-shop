let cartService;

class ShoppingCartService {

    cart = {
        items:[],
        total:0
    };

    addToCart(productId, btn)
    {
        if (!userService.isLoggedIn())
        {
            showLoginForm();
            templateBuilder.append("error", { error: "Please sign in to add items to your cart." }, "errors");
            return;
        }

        const url = `${config.baseUrl}/cart/products/${productId}`;
        // const headers = userService.getHeaders();

        axios.post(url, {})// ,{headers})
            .then(response => {
                this.setCart(response.data)

                this.updateCartDisplay(true)

                // In-place confirmation right on the clicked button
                if (btn)
                {
                    const originalText = btn.dataset.originalText || btn.innerText;
                    btn.dataset.originalText = originalText;
                    btn.innerText = "Added";
                    btn.classList.add("is-added");
                    clearTimeout(btn._resetTimer);
                    btn._resetTimer = setTimeout(() => {
                        btn.innerText = originalText;
                        btn.classList.remove("is-added");
                    }, 1100);
                }
            })
            .catch(error => {
                const msg = (error.response && error.response.data && error.response.data.message)
                    ? error.response.data.message
                    : "Add to cart failed.";

                const data = {
                    error: msg
                };

                templateBuilder.append("error", data, "errors")
            })
    }

    setCart(data)
    {
        this.cart = {
            items: [],
            total: 0
        }

        this.cart.total = data.total;

        for (const [key, value] of Object.entries(data.items)) {
            this.cart.items.push(value);
        }
    }

    loadCart()
    {

        const url = `${config.baseUrl}/cart`;

        axios.get(url)
            .then(response => {
                this.setCart(response.data)

                this.updateCartDisplay()

            })
            .catch(error => {

                const data = {
                    error: "Load cart failed."
                };

                templateBuilder.append("error", data, "errors")
            })

    }

    loadCartPage()
    {
        // templateBuilder.build("cart", this.cart, "main");

        const main = document.getElementById("main")
        main.innerHTML = "";

        let div = document.createElement("div");
        div.classList="filter-box";
        main.appendChild(div);

        const contentDiv = document.createElement("div")
        contentDiv.id = "content";
        contentDiv.classList.add("content-form");

        const cartHeader = document.createElement("div")
        cartHeader.classList.add("cart-header")

        const h1 = document.createElement("h1")
        h1.innerText = "Cart";
        cartHeader.appendChild(h1);

        if (this.cart.items.length > 0)
        {
            const button = document.createElement("button");
            button.classList.add("btn")
            button.classList.add("btn-danger")
            button.innerText = "Clear";
            button.addEventListener("click", () => this.clearCart());
            cartHeader.appendChild(button)
        }

        contentDiv.appendChild(cartHeader)
        main.appendChild(contentDiv);

        if (this.cart.items.length === 0)
        {
            const emptyCard = document.createElement("div");
            emptyCard.classList.add("empty-state-card");
            emptyCard.innerHTML = `
                <svg class="empty-state-icon" viewBox="0 0 96 96" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
                    <circle cx="48" cy="48" r="42" fill="#181816"/>
                    <circle cx="48" cy="48" r="34" stroke="rgba(255,255,255,0.16)" stroke-width="1.5"/>
                    <circle cx="48" cy="48" r="26" stroke="rgba(255,255,255,0.14)" stroke-width="1.5"/>
                    <circle cx="48" cy="48" r="16" fill="#E5A93C"/>
                    <circle cx="48" cy="48" r="4.5" fill="#F6F4EE"/>
                </svg>
                <h3>Your crate is empty</h3>
                <p>Drop a vinyl LP, CD, or turntable accessory into your cart to get the needle moving.</p>
                <div class="empty-state-actions">
                    <button type="button" class="btn btn-primary" onclick="loadHome()">Browse records</button>
                    <button type="button" class="btn btn-ghost" onclick="loadHome(); setTimeout(() => { const el = document.getElementById('hero-strip'); if (el) el.scrollIntoView({ behavior: 'smooth' }); }, 150);">Hear Staff Pick</button>
                </div>
            `;
            contentDiv.appendChild(emptyCard);
            return;
        }

        // let parent = document.getElementById("cart-item-list");
        this.cart.items.forEach(item => {
            this.buildItem(item, contentDiv)
        });

        const totalDiv = document.createElement("div");
        totalDiv.classList.add("cart-total");
        const totalH3 = document.createElement("h3");
        totalH3.innerText = `Total: $${Number(this.cart.total || 0).toFixed(2)}`;
        totalDiv.appendChild(totalH3);
        contentDiv.appendChild(totalDiv);

        const checkoutDiv = document.createElement("div");
        const checkoutButton = document.createElement("button");
        checkoutButton.classList.add("btn", "btn-success");
        checkoutButton.innerText = "Checkout";
        checkoutButton.addEventListener("click", () => this.checkout());
        checkoutDiv.appendChild(checkoutButton);
        contentDiv.appendChild(checkoutDiv);
    }

    buildItem(item, parent)
    {
        let outerDiv = document.createElement("div");
        outerDiv.classList.add("cart-item");

        let div = document.createElement("div");
        outerDiv.appendChild(div);
        let h4 = document.createElement("h4")
        h4.innerText = item.product.name;
        div.appendChild(h4);

        let photoDiv = document.createElement("div");
        photoDiv.classList.add("photo")
        let img = document.createElement("img");
        const imageFile = (productService && productService.hasPhoto(item.product.imageUrl))
            ? item.product.imageUrl
            : "no-image.jpg";
        img.src = `./images/products/${imageFile}`;
        img.addEventListener("click", () => {
            showImageDetailForm(item.product.name, img.src)
        })
        photoDiv.appendChild(img)
        let priceH4 = document.createElement("h4");
        priceH4.classList.add("price");
        priceH4.innerText = `$${item.product.price}`;
        photoDiv.appendChild(priceH4);
        outerDiv.appendChild(photoDiv);

        let descriptionDiv = document.createElement("div");
        descriptionDiv.innerText = item.product.description;
        outerDiv.appendChild(descriptionDiv);

        let quantityDiv = document.createElement("div")
        quantityDiv.classList.add("d-flex", "align-items-center", "gap-2", "my-2");

        const minusBtn = document.createElement("button");
        minusBtn.classList.add("btn", "btn-sm", "btn-outline-secondary");
        minusBtn.innerText = "-";
        minusBtn.addEventListener("click", () => this.updateQuantity(item.product.productId, item.quantity - 1));

        const qtySpan = document.createElement("span");
        qtySpan.innerText = `Quantity: ${item.quantity}`;

        const maxStock = Number(item.product.stock || 0);
        const atStockLimit = item.quantity >= maxStock;

        const plusBtn = document.createElement("button");
        plusBtn.classList.add("btn", "btn-sm", "btn-outline-secondary");
        plusBtn.innerText = "+";
        plusBtn.disabled = atStockLimit;
        if (atStockLimit)
        {
            plusBtn.title = "Max stock reached";
        }
        plusBtn.addEventListener("click", () => this.updateQuantity(item.product.productId, item.quantity + 1));

        quantityDiv.appendChild(minusBtn);
        quantityDiv.appendChild(qtySpan);
        quantityDiv.appendChild(plusBtn);

        if (atStockLimit)
        {
            const limitNote = document.createElement("span");
            limitNote.classList.add("text-muted", "small", "ms-2");
            limitNote.innerText = `Max stock (${maxStock})`;
            quantityDiv.appendChild(limitNote);
        }

        outerDiv.appendChild(quantityDiv)


        parent.appendChild(outerDiv);
    }

    updateQuantity(productId, quantity)
    {
        const url = `${config.baseUrl}/cart/products/${productId}`;

        axios.put(url, { quantity: quantity })
            .then(response => {
                this.setCart(response.data);
                this.updateCartDisplay();
                this.loadCartPage();
            })
            .catch(error => {
                const msg = (error.response && error.response.data && error.response.data.message)
                    ? error.response.data.message
                    : "Update quantity failed.";

                const data = {
                    error: msg
                };

                templateBuilder.append("error", data, "errors");
            });
    }

    checkout()
    {
        const url = `${config.baseUrl}/orders`;
        const itemNames = this.cart.items.map(i => i.product && i.product.name).filter(Boolean);
        const itemLabel = itemNames.length === 0
            ? ""
            : itemNames.length === 1
                ? itemNames[0]
                : `${itemNames[0]} (+${itemNames.length - 1} more)`;

        axios.post(url, {})
            .then(response => {
                this.cart = {
                    items: [],
                    total: 0
                };

                this.updateCartDisplay();
                showOrders(response.data.orderId);

                const data = {
                    message: itemLabel
                        ? `Order placed: ${itemLabel}`
                        : "Order placed successfully!"
                };

                templateBuilder.append("message", data, "errors");
            })
            .catch(error => {
                const msg = (error.response && error.response.data && error.response.data.message)
                    ? error.response.data.message
                    : "Checkout failed.";

                const data = {
                    error: msg
                };

                templateBuilder.append("error", data, "errors");
            });
    }

    clearCart()
    {

        const url = `${config.baseUrl}/cart`;

        axios.delete(url)
             .then(response => {
                 this.cart = {
                     items: [],
                     total: 0
                 }

                 this.cart.total = response.data.total;

                 for (const [key, value] of Object.entries(response.data.items)) {
                     this.cart.items.push(value);
                 }

                 this.updateCartDisplay()
                 this.loadCartPage()

             })
             .catch(error => {

                 const data = {
                     error: "Empty cart failed."
                 };

                 templateBuilder.append("error", data, "errors")
             })
    }

    updateCartDisplay(animate = false)
    {
        try {
            const itemCount = this.cart.items.reduce((sum, item) => sum + item.quantity, 0);
            const cartControl = document.getElementById("cart-items")

            cartControl.innerText = itemCount;

            if (animate)
            {
                cartControl.classList.add("popping");
                setTimeout(() => cartControl.classList.remove("popping"), 180);
            }
        }
        catch (e) {

        }
    }
}





document.addEventListener('DOMContentLoaded', () => {
    cartService = new ShoppingCartService();

    if(userService.isLoggedIn())
    {
        cartService.loadCart();
    }

});
