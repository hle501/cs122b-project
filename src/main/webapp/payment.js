$(document).ready(function () {
    let cartBtn = jQuery("#cart-button");
    cartBtn.append('<button onclick="window.location.href=\'shopping-cart.html\'">Checkout Shopping Cart</button>');
    // Initialize form and containers
    let paymentForm = $("#payment-form");

    paymentForm.submit(function (event) {
        event.preventDefault();

        $.ajax({
            method: "POST",
            url: "api/payment",
            data: paymentForm.serialize(),

            success: function () {
                // Payment succeeded
                window.location.href = "confirmation.html";
            },

            error: function (xhr) {
                // Payment failed
                let errorMsg = xhr.responseText || "Payment failed";
                $("#payment-error").text(errorMsg);
            }
        });
    });
    loadTotalPrice();
});


function loadTotalPrice() {
    $.ajax({
        dataType: "json",
        method: 'GET',
        url: 'api/cart',
        success: function(result) {
            $('#totalPrice').text("Total: $" + result["total"].toFixed(2));
        }
    });



}