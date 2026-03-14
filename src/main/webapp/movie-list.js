


function handleMoviesResult(resultData) {
    if (resultData.length === 0) {
        if (page > 1) page--;
        else console.error("No movies found.");
        return;
    }
    $("#prevBtn").prop("disabled", page === 1);
    $("#nextBtn").prop("disabled", resultData.length < limit);

    console.log("handleMoviesResult: populating movies table from resultData");


    let movieTableBodyElement = jQuery("#movies-table-body");
    movieTableBodyElement.empty();

    // Iterate through resultData
    for (let i = 0; i < resultData.length; i++) {

        // Concatenate the html tags with resultData jsonObject
        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML += "<th>" +
            '<a href="single-movie.html?id=' + resultData[i]["movieId"] + '">' +
            resultData[i]["title"] +
            '</a>' +
            "</th>";

        rowHTML += "<th>" + resultData[i]["year"] + "</th>";
        rowHTML += "<th>" + resultData[i]["director"] + "</th>";
        //rowHTML += "<th>" + resultData[i]["genres"].join("/") + "</th>";

        rowHTML += "<th>";
        let genreArray = resultData[i]["genres"];
        for (let i = 0; i < genreArray.length; i++) {
            rowHTML += '<a href="movie-list.html?genre=' + genreArray[i] + '">' +
                genreArray[i] + '</a>';
            if (i < genreArray.length - 1) rowHTML += " / ";
        }
        rowHTML += "</th>";

        rowHTML += "<th>";
        let stars = resultData[i]["stars"];
        for (let j = 0; j < stars.length; j++) {
            rowHTML += '<a href="single-star.html?id=' + stars[j]["starId"] + '">' +
                stars[j]["name"] +
                '</a>';
            if (j < stars.length - 1) {
                rowHTML += ", ";
            }
        }
        rowHTML += "</th>";

        rowHTML += "<th>" + resultData[i]["rating"] + "/10</th>";

        let price = (Math.abs(resultData[i]["movieId"].hashCode()) % 10) + 10;
        rowHTML += '<th><button class="btn btn-sm btn-success add-btn" ' +
                    'data-id="' + resultData[i]["movieId"] +
                    '" data-title="' + resultData[i]["title"] +
                    '" data-price="' + price + '">Add</button></th>';

        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        movieTableBodyElement.append(rowHTML);
    }

    //let cartBtn = jQuery("#cart-button");
    //cartBtn.append('<button onclick="window.location.href=\'shopping-cart.html\'">Checkout Shopping Cart</button>');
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

function getParameterByName(name) {
    const url = window.location.href;
    name = name.replace(/[\[\]]/g, "\\$&");
    const regex = new RegExp("[?&]" + name + "(=([^&#]*)|&|#|$)");
    const results = regex.exec(url);
    if (!results) return null;
    if (!results[2]) return "";
    return decodeURIComponent(results[2].replace(/\+/g, " "));
}
/**
let title = getParameterByName("title");
let year = getParameterByName("year");
let director = getParameterByName("director");
let star = getParameterByName("star");
*/
let search = getParameterByName("search");
let genre = getParameterByName("genre");
let startsWith = getParameterByName("startsWith");
let page = parseInt(getParameterByName("page")) || 1;
let limit = parseInt(getParameterByName("limit")) || 10;
let sortBy = getParameterByName("sortBy");
// Checks if fromSession is true
let fromSession = getParameterByName("fromSession") === "true";

function loadMovies() {
    debugger;
    let url = "/api/movies";
    let params = [];

    if (fromSession) {
        //url += "?fromSession=true";
        params.push("fromSession=true");
    }
    else {
        // Re-read dropdown value for pageLimit
        limit = parseInt($("#pageLimit").val());
        // Re-read dropdown value for pageLimit
        sortBy = $("#sortMenu").val();
    }

    /**
    if (title) params.push("title=" + encodeURIComponent(title));
    //if (year) params.push("year=" + encodeURIComponent(year));
    if (year !== null && year !== "") {
        params.push("year=" + encodeURIComponent(year));
    }
    if (director) params.push("director=" + encodeURIComponent(director));
    if (star) params.push("star=" + encodeURIComponent(star));
    */
    if (search) params.push("search=" + encodeURIComponent(search));
    if (genre) params.push("genre=" + encodeURIComponent(genre));
    if (startsWith) params.push("startsWith=" + encodeURIComponent(startsWith));

    if (sortBy) params.push("sortBy=" + encodeURIComponent(sortBy));
    debugger;
    params.push("page=" + encodeURIComponent(page));
    params.push("limit=" + encodeURIComponent(limit));


    let queryString = params.join("&");


    if (queryString.length > 0) {
        url += "?" + queryString;
    }
    window.history.replaceState({}, "", "movie-list.html?" + queryString);



    //}
    fromSession = false;

    // Clear previous table
    $("#movies-table-body").empty();
    /**
     * Once this .js is loaded, following scripts will be executed by the browser
     */
// Makes the HTTP GET request and registers on success callback function handleStarResult
    jQuery.ajax({
        dataType: "json", // Setting return data type
        method: "GET", // Setting request method
        url: url, // Setting request url, which is mapped by MovieListServlet in MovieListServlet.java
        // resultData ==> jsonArray from servlet
        success: (resultData) => {
            sortBy = resultData["sortBy"];
            page = resultData["page"];
            limit = resultData["limit"];

            $("#sortMenu").val(sortBy);
            $("#pageLimit").val(limit);
            $("#pageIndicator").text("Page " + page);

            let filter = resultData["filters"];
            if (filter) {
                /**
                title = filter["title"];
                year = filter["year"];
                director = filter["director"];
                star = filter["star"];
                */
                search = filter["search"];
                genre = filter["genre"];
                startsWith = filter["startsWith"];
            }

            handleMoviesResult(resultData["movies"]); // Setting callback function to handle data returned successfully by the StarsServlet

        }
    });

    // Update page indicator
    //$("#pageIndicator").text("Page " + page);
}

$("#prevBtn").click(function () {
    if (page > 1) page--;
    //fromSession = false;
    loadMovies();
});

$("#nextBtn").click(function () {
    page++;
    //fromSession = false;
    loadMovies();
});



$("#pageLimit").change(function () {
    page = 1;
    loadMovies();
});

$("#sortMenu").change(function () {
    page = 1;
    loadMovies();
});

$(document).ready(function () {
    loadMovies();
});