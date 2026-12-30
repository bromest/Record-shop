let ordersService;

class OrdersService
{
    loadOrders(highlightOrderId = null)
    {
        const url = `${config.baseUrl}/orders`;

        axios.get(url)
            .then(response => {
                this.renderOrders(response.data || [], highlightOrderId);
            })
            .catch(error => {
                const data = {
                    error: "Load orders failed."
                };

                templateBuilder.append("error", data, "errors");
            });
    }

    deleteOrder(orderId, items = [])
    {
        const url = `${config.baseUrl}/orders/${orderId}`;
        const itemNames = (items || []).map(i => i.productName).filter(Boolean);
        const itemLabel = itemNames.length === 0
            ? ""
            : itemNames.length === 1
                ? itemNames[0]
                : `${itemNames[0]} (+${itemNames.length - 1} more)`;

        const confirmLabel = itemLabel ? ` (${itemLabel})` : "";
        if (!confirm(`Cancel this order${confirmLabel} and issue a refund?`))
            return;

        axios.delete(url)
            .then(() => {
                this.loadOrders();

                const data = {
                    message: itemLabel
                        ? `Order canceled: ${itemLabel}. Refund issued.`
                        : "Order canceled. Refund issued."
                };

                templateBuilder.append("message", data, "errors");
            })
            .catch(error => {
                const data = {
                    error: "Delete order failed."
                };

                templateBuilder.append("error", data, "errors");
            });
    }

    renderOrders(orders, highlightOrderId)
    {
        const main = document.getElementById("main");
        main.innerHTML = "";

        const contentDiv = document.createElement("div");
        contentDiv.id = "content";
        contentDiv.classList.add("content-form");

        const header = document.createElement("div");
        header.classList.add("cart-header");
        const h1 = document.createElement("h1");
        h1.innerText = "Orders";
        header.appendChild(h1);

        const continueBtn = document.createElement("button");
        continueBtn.type = "button";
        continueBtn.classList.add("btn", "btn-outline-secondary");
        continueBtn.innerText = "Continue shopping";
        continueBtn.addEventListener("click", () => loadHome());
        header.appendChild(continueBtn);

        contentDiv.appendChild(header);

        if (orders.length === 0)
        {
            const empty = document.createElement("div");
            empty.classList.add("empty-state-card");
            empty.innerHTML = `
                <svg class="empty-state-icon" viewBox="0 0 96 96" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
                    <rect x="14" y="22" width="54" height="54" rx="2" fill="#1E4E79"/>
                    <rect x="22" y="16" width="46" height="6" rx="1" fill="#E5A93C"/>
                    <circle cx="68" cy="49" r="20" fill="#181816"/>
                    <circle cx="68" cy="49" r="14" stroke="rgba(255,255,255,0.18)" stroke-width="1.2"/>
                    <circle cx="68" cy="49" r="7" fill="#E5A93C"/>
                    <circle cx="68" cy="49" r="2.2" fill="#F6F4EE"/>
                </svg>
                <h3>No orders spun yet</h3>
                <p>Once you check out, your album receipts, shipping address, and order history will live right here.</p>
                <div class="empty-state-actions">
                    <button type="button" class="btn btn-primary" onclick="loadHome()">Start shopping</button>
                </div>
            `;
            contentDiv.appendChild(empty);
            main.appendChild(contentDiv);
            return;
        }

        orders.forEach(order => {
            const card = document.createElement("div");
            card.classList.add("cart-item");
            if (highlightOrderId && order.orderId === highlightOrderId)
            {
                card.style.borderColor = "var(--cobalt)";
                card.style.borderWidth = "2px";
            }

            const topRow = document.createElement("div");
            topRow.classList.add("d-flex", "flex-wrap", "justify-content-between", "align-items-center", "gap-2");

            const titleGroup = document.createElement("div");
            titleGroup.classList.add("d-flex", "flex-wrap", "align-items-baseline", "gap-2");
            const title = document.createElement("h4");
            title.classList.add("m-0");
            title.innerText = `Order #${order.orderId}`;
            titleGroup.appendChild(title);

            const dateText = document.createElement("span");
            dateText.style.color = "var(--slate)";
            dateText.style.fontSize = "0.875rem";
            dateText.innerText = order.date ? new Date(order.date).toLocaleString() : "";
            titleGroup.appendChild(dateText);
            topRow.appendChild(titleGroup);

            const deleteBtn = document.createElement("button");
            deleteBtn.type = "button";
            deleteBtn.classList.add("btn", "btn-danger", "btn-sm");
            deleteBtn.innerText = "Delete order";
            deleteBtn.addEventListener("click", () => this.deleteOrder(order.orderId, order.items));
            topRow.appendChild(deleteBtn);

            card.appendChild(topRow);

            const address = document.createElement("div");
            address.style.fontSize = "0.875rem";
            address.style.color = "var(--slate)";
            const parts = [order.address, order.city, order.state, order.zip].filter(Boolean);
            address.innerText = parts.length ? `Ship to: ${parts.join(", ")}` : "";
            if (address.innerText) card.appendChild(address);

            (order.items || []).forEach(item => {
                const row = document.createElement("div");
                row.classList.add("photo", "pt-2");
                row.style.borderTop = "1px solid var(--line)";

                const img = document.createElement("img");
                const imageFile = (productService && productService.hasPhoto(item.imageUrl))
                    ? item.imageUrl
                    : "no-image.jpg";
                img.src = `./images/products/${imageFile}`;
                img.alt = item.productName;
                img.style.width = "64px";
                img.style.height = "64px";
                row.appendChild(img);

                const details = document.createElement("div");
                details.style.flex = "1";
                const name = document.createElement("div");
                name.style.fontWeight = "600";
                name.innerText = item.productName;
                const meta = document.createElement("div");
                meta.style.fontSize = "0.85rem";
                meta.style.color = "var(--slate)";
                meta.innerText = `Qty ${item.quantity} × $${Number(item.salesPrice || 0).toFixed(2)}`;
                details.appendChild(name);
                details.appendChild(meta);
                row.appendChild(details);

                const lineTotal = document.createElement("div");
                lineTotal.classList.add("price");
                lineTotal.innerText = `$${Number(item.lineTotal || 0).toFixed(2)}`;
                row.appendChild(lineTotal);

                card.appendChild(row);
            });

            const totalRow = document.createElement("div");
            totalRow.classList.add("cart-total", "pt-2");
            totalRow.style.borderTop = "1px solid var(--line)";
            totalRow.innerHTML = `<strong>Total: $${Number(order.total || 0).toFixed(2)}</strong>`;
            card.appendChild(totalRow);

            contentDiv.appendChild(card);
        });

        main.appendChild(contentDiv);
    }
}

document.addEventListener("DOMContentLoaded", () => {
    ordersService = new OrdersService();
});
