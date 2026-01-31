


function handleMoviesResult(resultData) {
    if (resultData.length === 0) {
        if (page > 1) page--;
        else console.error("No movies found.");
        return;
    }
    $("#prevBtn").prop("disabled", page === 1);
    $("#nextBtn").prop("disabled", resultData.length < limit);

    console.log("handleMoviesResult: populating movies table from resultData");

    // Populate the star table
    // Find the empty table body by id "star_table_body"
    let movieTableBodyElement = jQuery("#movies-table-body");

    // Iterate through resultData, no more than 10 entries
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
        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        movieTableBodyElement.append(rowHTML);
    }

    let cartBtn = jQuery("#cart-button");
    cartBtn.append('<button onclick="window.location.href=\'shopping-cart.html\'">Checkout Shopping Cart</button>');
}



function getParameterByName(name) {
    const url = window.location.href;
    name = name.replace(/[\[\]]/g, "\\$&");
    const regex = new RegExp("[?&]" + name + "(=([^&#]*)|&|#|$)");
    const results = regex.exec(url);
    if (!results) return null;
    if (!results[2]) return "";
    return decodeURIComponent(results[2].replace(/\+/g, " "));
}

let title = getParameterByName("title");
let year = getParameterByName("year");
//let year = parseInt(getParameterByName("year"));
let director = getParameterByName("director");
let star = getParameterByName("star");
let genre = getParameterByName("genre");
let startsWith = getParameterByName("startsWith");
let page = parseInt(getParameterByName("page")) || 1;
let limit = parseInt(getParameterByName("limit")) || 10;
let sortBy = getParameterByName("sortBy");
// Checks if fromSession is true
let fromSession = getParameterByName("fromSession") === "true";

function loadMovies() {
    let url = "api/movies";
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


    if (title) params.push("title=" + encodeURIComponent(title));
    //if (year) params.push("year=" + encodeURIComponent(year));
    if (year !== null && year !== "") {
        params.push("year=" + encodeURIComponent(year));
    }
    if (director) params.push("director=" + encodeURIComponent(director));
    if (star) params.push("star=" + encodeURIComponent(star));
    if (genre) params.push("genre=" + encodeURIComponent(genre));
    if (startsWith) params.push("startsWith=" + encodeURIComponent(startsWith));

    if (sortBy) params.push("sortBy=" + encodeURIComponent(sortBy));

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
                title = filter["title"];
                year = filter["year"];
                director = filter["director"];
                star = filter["star"];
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