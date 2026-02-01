
function getStarId(target) {

    let url = window.location.href;
    target = target.replace(/[\[\]]/g, "\\$&");

    let regex = new RegExp("[?&]" + target + "(=([^&#]*)|&|#|$)"),
        results = regex.exec(url);
    if (!results) return null;
    if (!results[2]) return '';

    // Return the decoded parameter value
    return decodeURIComponent(results[2].replace(/\+/g, " "));
}

function handleSingleStarResult(resultData) {
    if (resultData.length < 1) {
        console.error("handleSingleStarResult failed: " + resultData);
        return;
    }

    console.log("handleSingleStarResult: adding star name and data of birth from resultData");

    let starNameDOB = jQuery("#star_name_dob");
    starNameDOB.append("<p>" + resultData[0]["name"] + " (Born " + resultData[0]["birthYear"] + ")</p>");

    console.log("handleSingleStarResult: populating starring movies table from resultData");
    let movieTableBodyElement = jQuery("#starring-movies-body");

    let starringMovies = resultData[0]["movies"];

    for (let j = 0; j < starringMovies.length; j++) {
        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML += "<th>";
        rowHTML += '<a href="single-movie.html?id=' + starringMovies[j]["movieId"] + '">' +
            starringMovies[j]["title"] +
            '</a>';
        rowHTML += "</th>";
        rowHTML += "</tr>";
        movieTableBodyElement.append(rowHTML);
    }

    console.log("handleSingleStarResult: add href link back to index");

    // Populate the star table
    // Find the empty table body by id "star_table_body"
    let backToList = jQuery("#back_to_list");
    backToList.append('<a href="movie-list.html?fromSession=true"> Back to Previous Movie List</a>');

    //let cartBtn = jQuery("#cart-button");
    //cartBtn.append('<button onclick="window.location.href=\'shopping-cart.html\'">Checkout Shopping Cart</button>');
}


/**
 * Once this .js is loaded, following scripts will be executed by the browser
 */
let starId = getStarId('id')
// Makes the HTTP GET request and registers on success callback function handleStarResult
jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: "api/star?id=" + starId, // Setting request url, which is mapped by StarsServlet in Stars.java
    success: (resultData) => handleSingleStarResult(resultData) // Setting callback function to handle data returned successfully by the StarsServlet
});