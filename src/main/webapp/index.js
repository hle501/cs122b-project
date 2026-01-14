


function handleMoviesResult(resultData) {
    if (resultData.length < 1) {
        console.error("handleMoviesResult failed: " + resultData);
        return;
    }

    console.log("handleMoviesResult: populating movies table from resultData");

    // Populate the star table
    // Find the empty table body by id "star_table_body"
    let starTableBodyElement = jQuery("#movies-table-body");

    // Iterate through resultData, no more than 10 entries
    for (let i = 0; i < Math.min(20, resultData.length); i++) {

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
        rowHTML += "<th>" + resultData[i]["genres"].join("/") + "</th>";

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
        starTableBodyElement.append(rowHTML);
    }
}


/**
 * Once this .js is loaded, following scripts will be executed by the browser
 */

// Makes the HTTP GET request and registers on success callback function handleStarResult
jQuery.ajax({
    dataType: "json", // Setting return data type
    method: "GET", // Setting request method
    url: "api/movies", // Setting request url, which is mapped by StarsServlet in Stars.java
    success: (resultData) => handleMoviesResult(resultData) // Setting callback function to handle data returned successfully by the StarsServlet
});