function loadConfirmation() {
    $.ajax({
        dataType: 'json',
        method: 'GET',
        url: '/api/confirmation',
        success: (result) => handleConfirmation(result)
    });
}

function handleConfirmation(resultData) {
    if (!resultData || !resultData["orderItems"]) return;

    if (resultData["orderItems"].length === 0) {
        console.error("No order items found.");
        $("#confirmation-body").empty();
        $("#totalPrice").text("Total: $0.00");
        return;
    }

    let confirmationBodyElement = jQuery("#confirmation-body");
    confirmationBodyElement.empty();

    let orderItems = resultData["orderItems"];

    for (let i = 0; i < orderItems.length; i++) {

        // Concatenate the html tags with resultData.items
        let rowHTML = "";
        rowHTML += "<tr>";

        let saleIds = orderItems[i]["saleIds"];
        rowHTML += "<td>";
        for (let j = 0; j < saleIds.length; j++) {
            rowHTML += saleIds[j];
            if (j < saleIds.length - 1) rowHTML += "<br>";
        }
        rowHTML += "</td>";

        rowHTML += "<td>" + orderItems[i]["title"] + "</td>";
        let quantity = orderItems[i]["quantity"];
        let price = orderItems[i]["price"];

        rowHTML += "<td>" + quantity + "</td>";
        rowHTML += "<td>$" + price.toFixed(2) + "</td>";
        rowHTML += "<td>$" + (quantity * price).toFixed(2) + "</td>";

        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        confirmationBodyElement.append(rowHTML);

        //let cartBtn = jQuery("#cart-button");
        //cartBtn.append('<button onclick="window.location.href=\'shopping-cart.html\'">Checkout Shopping Cart</button>');
    }

    let totalPrice = jQuery("#totalPrice");
    let total = resultData["orderTotal"];
    totalPrice.text("Total: $" + total.toFixed(2));
}

$(document).ready(function () {
    loadConfirmation();
});