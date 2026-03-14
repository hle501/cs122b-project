
function getMovieId(target) {

    let url = window.location.href;
    target = target.replace(/[\[\]]/g, "\\$&");

    let regex = new RegExp("[?&]" + target + "(=([^&#]*)|&|#|$)"),
        results = regex.exec(url);
    if (!results) return null;
    if (!results[2]) return '';

    // Return the decoded parameter value
    return decodeURIComponent(results[2].replace(/\+/g, " "));
}

function handleSingleMovieResult(resultData) {
    if (resultData.length < 1) {
        console.error("handleSingleMovieResult failed: " + resultData);
        return;
    }

    console.log("handleSingleMovieResult: adding title, year, and rating from resultData");

    let movieTitleYearRating = jQuery("#movie-title-year-rating");
    movieTitleYearRating.append("<p>" + resultData[0]["title"] +
        " (" + resultData[0]["year"] + ") | " +
        resultData[0]["rating"] + "/10</p>");

    console.log("handleSingleMovieResult: adding director and genres from resultData");

    let movieDirectorGenres = jQuery("#movie_director_genres");
    //movieDirectorGenres.append("<p>Directed By " + resultData[0]["director"] +
    //    " | " + resultData[0]["genres"].join("/") + "</p>");
    let htmlString = "<p>Directed By " + resultData[0]["director"] + " | ";
    let genreArray = resultData[0]["genres"];
    for (let i = 0; i < genreArray.length; i++) {
        htmlString += '<a href="movie-list.html?genre=' + genreArray[i] + '">' +
            genreArray[i] + '</a>';
        if (i < genreArray.length - 1) htmlString += " / ";
    }
    movieDirectorGenres.append(htmlString + "</p>");

    console.log("handleSingleMovieResult: populating stars table from resultData");
    let starTableBodyElement = jQuery("#movie-stars-body");

    //let starIds = resultData[0]["starIds"];
    //let starNames = resultData[0]["starNames"];
    let stars = resultData[0]["stars"];
    for (let j = 0; j < stars.length; j++) {
        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML += "<th>";
        rowHTML += '<a href="single-star.html?id=' + stars[j]["starId"] + '">' +
            stars[j]["name"] +
            '</a>';
        rowHTML += "</th>";
        rowHTML += "</tr>";
        starTableBodyElement.append(rowHTML);
    }

    console.log("handleSingleMovieResult: add href link back to index");

    // Populate the star table
    // Find the empty table body by id "star_table_body"
    let backToList = jQuery("#back_to_list");
    backToList.append('<a href="movie-list.html?fromSession=true"> Back to Previous Movie List</a>');

    //let cartBtn = jQuery("#cart-button");
    //cartBtn.append('<button onclick="window.location.href=\'shopping-cart.html\'">Checkout Shopping Cart</button>');

    let price = (Math.abs(resultData[0]["movieId"].hashCode()) % 10) + 10;
    let addToCartBtn = jQuery("#add-button");
    addToCartBtn.append('<button class="btn btn-sm btn-success add-btn" ' +
        'data-id="' + resultData[0]["movieId"] +
        '" data-title="' + resultData[0]["title"] +
        '" data-price="' + price + '">Add To Cart</button>');
}


// Hash function for movieId
String.prototype.hashCode = function() {
    let hash = 0;
    for (let i = 0; i < this.length; i++) {
        hash = (hash << 5) - hash + this.charCodeAt(i);
        hash |= 0;
    }
    return hash;
};

//const contextPath = window.location.pathname.split('/')[1];

// Click handler for Add to Cart button
$(document).on("click", ".add-btn", function() {
    let movieId = $(this).data("id");
    let movieTitle = $(this).data("title");

    $.ajax({
        method: "POST",
        url: "/api/cart",
        //url: "/" + contextPath + "/api/cart",
        //url: window.location.origin + "/moviedb/api/cart",
        data: {
            movieId: movieId,
            title: movieTitle,
            action: "add"
        },
        success: function() {
            alert(`"${movieTitle}" has been added to your shopping cart!`);
            //loadCart(); // refresh cart if you have a cart icon
        },
        error: function(xhr) {
            alert(xhr.responseText || "Failed to add to cart");
        }
    });
});

/**
 * Once this .js is loaded, following scripts will be executed by the browser
 */
let movieId = getMovieId('id')
// Makes the HTTP GET request and registers on success callback function handleStarResult
jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: "/api/movie?id=" + movieId, // Setting request url, which is mapped by StarsServlet in Stars.java
    success: (resultData) => handleSingleMovieResult(resultData) // Setting callback function to handle data returned successfully by the StarsServlet
});