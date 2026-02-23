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
 * Submit regular search
 */
function submitSearchForm(form) {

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



/*
 * This function is called by the library when it needs to lookup a query.
 *
 * The parameter query is the query string.
 * The doneCallback is a callback function provided by the library, after you get the
 *   suggestion list from AJAX, you need to call this function to let the library know.
 */
function handleLookup(query, doneCallback) {
    console.log("autocomplete initiated")
    //console.log("sending AJAX request to backend Java Servlet")

    // TODO: if you want to check past query results first, you can do it here
    //console.log("Autocomplete search initiated for: " + query);

    // Check SessionStorage for cached results
    let cachedData = sessionStorage.getItem(query);
    if (cachedData) {
        console.log("Using cached results for: " + query);
        let suggestions = JSON.parse(cachedData);

        // Print the suggestion list
        console.log("Used suggestion list:\n", suggestions);

        doneCallback({ suggestions: suggestions });
        return;
    }

    // If not in cache, send AJAX
    console.log("Sending AJAX request to backend server for: " + query);

    // sending the HTTP GET request to the Java Servlet endpoint hero-suggestion
    // with the query data
    jQuery.ajax({
        "method": "GET",
        // generate the request url from the query.
        // escape the query string to avoid errors caused by special characters
        "url": "api/autocomplete?query=" + encodeURIComponent(query),
        "success": function(data) {
            // pass the data, query, and doneCallback function into the success handler
            handleLookupAjaxSuccess(data, query, doneCallback)
        },
        "error": function(errorData) {
            console.log("lookup ajax error")
            console.log(errorData)
        }
    })
}


/*
 * This function is used to handle the ajax success callback function.
 * It is called by our own code upon the success of the AJAX request
 *
 * data is the JSON data string you get from your Java Servlet
 *
 */
function handleLookupAjaxSuccess(data, query, doneCallback) {
    //console.log("lookup ajax successful")

    // parse the string into JSON
    //var jsonData = JSON.parse(data);
    let jsonData = (typeof data === 'string') ? JSON.parse(data) : data;
    console.log("Used suggestion list (from server):\n", jsonData)

    // TODO: if you want to cache the result into a global variable you can do it here
    sessionStorage.setItem(query, JSON.stringify(jsonData));
    // call the callback function provided by the autocomplete library
    // add "{suggestions: jsonData}" to satisfy the library response format according to
    //   the "Response Format" section in documentation
    doneCallback( { suggestions: jsonData } );
}


/*
 * This function is the select suggestion handler function.
 * When a suggestion is selected, this function is called by the library.
 *
 * You can redirect to the page you want using the suggestion data.
 */
function handleSelectSuggestion(suggestion) {
    // TODO: jump to the specific result page based on the selected suggestion
    //console.log("you select " + suggestion["value"] + " with ID " + suggestion["data"]["heroID"])
    let movieTitle = suggestion["value"];
    let movieId = suggestion["data"]["movieId"];
    console.log("you select " + movieTitle + " with ID " + movieId)
    //window.location.replace("single-movie.html?id=" + movieId);
    window.location.href = "single-movie.html?id=" + encodeURIComponent(movieId);
}


/*
 * This statement binds the autocomplete library with the input box element and
 *   sets necessary parameters of the library.
 *
 * The library documentation can be find here:
 *   https://github.com/devbridge/jQuery-Autocomplete
 *   https://www.devbridge.com/sourcery/components/jquery-autocomplete/
 *
 */
// $('#autocomplete') is to find element by the ID "autocomplete"
$('#inputSearch').autocomplete({
    // documentation of the lookup function can be found under the "Custom lookup function" section
    lookup: function (query, doneCallback) {
        handleLookup(query, doneCallback)
    },
    onSelect: function(suggestion) {
        handleSelectSuggestion(suggestion)
    },
    // set delay time
    deferRequestBy: 300,
    // there are some other parameters that you might want to use to satisfy all the requirements
    // TODO: add other parameters, such as minimum characters
    noCache: true,
    minChars: 3,
    lookupLimit: 10

});

$('#inputSearch').keypress(function(event) {
    // keyCode 13 is the enter key
    if (event.keyCode == 13) {
        const selectedSuggestion = $('.autocomplete-suggestion.autocomplete-selected');

        if (selectedSuggestion.length === 0) {
            // pass the value of the input box to the handler function
            //submitSearchForm($("#search_form"));
            $("#search_form").submit();
        }
    }
})