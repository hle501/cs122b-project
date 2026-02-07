$(document).ready(function () {
    // Initialize form and containers
    let search_form = $("#search_form");
    let browse_by_title = $("#title_browse");
    let browse_by_genre = $("#genre_list");

    // Initialize
    submitSearchForm(search_form);
    browseTitle(browse_by_title);
    browseGenre(browse_by_genre);


})



/**
 * Submit the form content with POST method
 * @param formSubmitEvent
 */
function submitSearchForm(form) {
    //console.log("Loaded latest index.js");
    console.log("submit search form");

    form.submit(function(event) {
        event.preventDefault();
        //const params = form.serialize(); // title=...&year=... etc
        //console.log("Serialized form params:", params);

        let inputSearch = $("#inputSearch").val().trim();
        if (!inputSearch) return;
        //let params = new URLSearchParams();

        debugger;
        if (inputSearch) {
            //params.set("search", inputSearch);
            debugger;
            console.log("Redirecting with inputSearch:", inputSearch.toString());
            window.location.href = "movie-list.html?search=" + encodeURIComponent(inputSearch);
            debugger;
        }


        //window.location.href = "movie-list.html?" + params.toString(); //+ encodeURIComponent(inputSearch); //+ params;


    });
}

function browseTitle(container) {
    console.log("browse title");
    const letters = ["*"];
    for (let k = 48; k <= 57; k++) {
        letters.push(String.fromCharCode(k));
    }
    for (let i = 65; i <= 90; i++) {
        letters.push(String.fromCharCode(i));
    }

    let rowHTML = "<h6>";
    for (let j = 0; j < letters.length; j++) {
        rowHTML += '<a href="movie-list.html?startsWith=' + letters[j] + '" style="margin-right: 5px;">' +
            letters[j] + '</a>';
    }
    rowHTML += '</h6>';
    container.append(rowHTML);
}

function browseGenre(container) {
    $.ajax({
        url: "api/genres",   // Your GenreServlet URL
        method: "GET",
        dataType: "json",
        success: function(genres) {
            genres.forEach(function(genre) {
                let link = $("<h6>") //<div>
                    .append(
                        $("<a>")
                        .attr("href", "movie-list.html?genre=" + encodeURIComponent(genre.name))
                        .text(genre.name)
                        //.css({"margin-right": "5px"});
                    );
                container.append(link);
            });
        },
        error: function(xhr, status, error) {
            console.error("Error fetching genres:", error);
        }
    });
}



// Bind the submit action of the form to a handler function
//search_form.submit(submitSearchForm);

