$(document).ready(function () {

    // Handle Add Star
    $("#star_form").submit(function(event) {
        event.preventDefault();
        $.ajax("api/add_star", { // url to AddStarServlet
            method: "POST",
            data: $(this).serialize(),
            success: (result) => {
                alert(result.message)
                $("#star_form")[0].reset();
            },
            error: (xhr, status, error) => {
                console.log("Status: " + status);
                console.log("Add Star Error: " + error);
                console.log("Response Text: " + xhr.responseText);
            }
        });
    });

    // Handle Add Movie (Stored Procedure)
    $("#movie_form").submit(function(event) {
        event.preventDefault();
        $.ajax("api/add_movie", { // url to AddMovieServlet
            method: "POST",
            data: $(this).serialize(),
            success: (result) => {
                alert(result.message)
                if(result.status === "success") {
                    $("#movie_form")[0].reset();
                }
            },
            error: (xhr, status, error) => {
                console.log("Status: " + status);
                console.log("Add Movie Error: " + error);
                console.log("Response Text: " + xhr.responseText);
            }
        });
    });

    // show meta data
    $.ajax({
        url: "api/metadata",   // MetaDataServlet URL
        method: "GET",
        dataType: "json",
        success: (resultData) => {
            // Clear existing hard-coded rows first
            $("tbody").empty();

            resultData.forEach(item => {
                let rowHTML = `<tr><td>${item.column}</td><td>${item.type}</td></tr>`;

                // Map the table name from SQL to HTML table IDs
                if (item.table === "employees") {
                    $("#employees-table-body").append(rowHTML);
                } else if (item.table === "movies") {
                    $("#movies-table-body").append(rowHTML);
                } else if (item.table === "stars") {
                    $("#stars-table-body").append(rowHTML);
                } else if (item.table === "stars_in_movies") {
                    $("#sim-table-body").append(rowHTML);
                } else if (item.table === "genres") {
                    $("#genres-table-body").append(rowHTML);
                } else if (item.table === "genres_in_movies") {
                    $("#gim-table-body").append(rowHTML);
                } else if (item.table === "creditcards") {
                    $("#creditcards-table-body").append(rowHTML);
                } else if (item.table === "customers") {
                    $("#customers-table-body").append(rowHTML);
                } else if (item.table === "sales") {
                    $("#sales-table-body").append(rowHTML);
                } else if (item.table === "ratings") {
                    $("#ratings-table-body").append(rowHTML);
                }
            });
        },
        error: (xhr, status, error) => {
            console.log("Status: " + status);
            console.log("Meta Data Error: " + error);
            console.log("Response Text: " + xhr.responseText);
        }
    });
})