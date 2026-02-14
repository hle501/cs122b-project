let login_form = $("#employee_login_form");

/**
 * Handle the data returned by LoginServlet
 * @param resultData jsonObject
 */
function handleLoginResult(resultData) {
    //let resultDataJson = JSON.parse(resultDataString);

    console.log("handle login response");
    console.log(resultData);
    console.log(resultData["status"]);

    // If login succeeds, it will redirect the user to movie-list.html
    if (resultData["status"] === "success") {
        window.location.replace("dashboard.html");
    } else {
        // If login fails, the web page will display
        // error messages on <div> with id "login_error_message"
        console.log("show error message");
        console.log(resultData["message"]);
        $("#login_error_message").text(resultData["message"]);
    }
}

/**
 * Submit the form content with POST method
 * @param formSubmitEvent
 */
function submitLoginForm(formSubmitEvent) {
    console.log("Loaded latest _dashboard/login.js");
    console.log("submit _dashboard/login form");
    /**
     * When users click the submit button, the browser will not direct
     * users to the url defined in HTML form. Instead, it will call this
     * event handler when the event is triggered.
     */
    formSubmitEvent.preventDefault();

    // Get captcha token
    let recaptchaResponse = grecaptcha.getResponse();

    if (recaptchaResponse.length === 0) {
        $("#login_error_message").text("Please complete the reCAPTCHA.");
        grecaptcha.reset();
        return;
    }

    let formData = login_form.serialize();

    // Append captcha manually
    formData += "&g-recaptcha-response=" + encodeURIComponent(recaptchaResponse);

    $.ajax(
        "api/login", { //_dashboard/
            method: "POST",
            // Serialize the login form to the data sent by POST request
            data: formData,
            dataType: "json",
            success: handleLoginResult,
            error: function(xhr, status, error) {
                console.error("AJAX error:", status, error, xhr.responseText);}
        }
    );
}

// Bind the submit action of the form to a handler function
login_form.submit(submitLoginForm);

