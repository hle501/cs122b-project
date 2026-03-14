function loadCart() {
    $.ajax({
        dataType: 'json',
        method: 'GET',
        url: '/api/cart',
        success: (result) => handleCartResult(result)
    });
}

function updateCart(movieId, action) {
    $.ajax({
        method: 'POST',
        url: '/api/cart',
        data: {
            movieId: movieId,
            action: action
        },
        success: () => loadCart()
    });
}

function handleCartResult(resultData) {
    if (!resultData || !resultData.items) return;

    if (resultData["items"].length === 0) {
        console.error("No items found.");
        $("#shopping-cart-body").empty();
        $("#totalPrice").text("Total: $0.00");
        return;
    }



    let shoppingCartBodyElement = jQuery("#shopping-cart-body");
    shoppingCartBodyElement.empty();

    let cartItems = resultData["items"];
    let total = resultData["total"];
    for (let i = 0; i < cartItems.length; i++) {

        // Concatenate the html tags with resultData.items
        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML += "<td>" + cartItems[i]["title"] + "</td>";

        let price = cartItems[i]["price"];
        let quantity = cartItems[i]["quantity"];

        rowHTML += '<td><button class="btn btn-sm btn-warning dec-btn" data-id="' + cartItems[i]["movieId"] + '">−</button>' +
        '<span class="mx-2">' + quantity + '</span>' +
        '<button class="btn btn-sm btn-success inc-btn" data-id="' + cartItems[i]["movieId"] + '">+</button></td>';

        rowHTML += '<td><button class="btn btn-sm btn-danger delete-btn" data-id="' + cartItems[i]["movieId"] + '">Delete</button></td>';


        rowHTML += "<td>$" + price.toFixed(2) + "</td>";
        rowHTML += "<td>$" + (quantity * price).toFixed(2) + "</td>";


        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        shoppingCartBodyElement.append(rowHTML);
    }

    let totalPrice = jQuery("#totalPrice");
    totalPrice.text("Total: $" + total.toFixed(2));
}

$(document).on("click", ".inc-btn", function () {
    updateCart($(this).data("id"), "inc");
});

$(document).on("click", ".dec-btn", function () {
    updateCart($(this).data("id"), "dec");
});

$(document).on("click", ".delete-btn", function () {
    updateCart($(this).data("id"), "remove");
});

$("#proceedToPay").click(function () {
    window.location.href = "payment.html";
});

$(document).ready(function () {
    //let cartBtn = jQuery("#cart-button");
    //cartBtn.append('<button onclick="window.location.href=\'shopping-cart.html\'">Checkout Shopping Cart</button>');
    loadCart();
});