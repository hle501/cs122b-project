package movies;//package main.java;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.*;

import common.RedisUtil;

@WebServlet(name = "movies.MovieListServlet", urlPatterns = "/api/movies")
public class MovieListServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Create a dataSource which registered in web.
    private DataSource dataSource;

    public void init(ServletConfig config) {

        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/slave");
        } catch (NamingException e) {
            e.printStackTrace();
        }

        RedisUtil.init();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }

    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {



        HttpSession session = request.getSession();

        Map<String, String[]> paramMap = new HashMap<>();

        if ("true".equals(request.getParameter("fromSession"))) {
            Map<String, String[]> saved =
                    (Map<String, String[]>) session.getAttribute("movieListParams");
            if (saved != null) {
                paramMap.putAll(saved);
                //paramMap.remove("page");
            }
        } else {
            for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
                paramMap.put(entry.getKey(), entry.getValue());
            }
            session.setAttribute("movieListParams", paramMap);
        }
        /**
        Map<String, String[]> paramMap;
        if ("true".equals(request.getParameter("fromSession"))) {
            paramMap = (Map<String, String[]>) session.getAttribute("movieListParams");
        } else {
            paramMap = request.getParameterMap();
            session.setAttribute("movieListParams", paramMap);
        }
        */

        response.setContentType("application/json"); // Response mime type

        String username = (String) request.getAttribute("username");
        String loginTime = (String) request.getAttribute("loginTime");
        if (username == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User not logged in");
            //response.sendRedirect("login.html");
            return;
        }

        String redisKey = "accessCount:" + username;
        // incr(accessCount:<username>): global per-user counter shared by all star pods.
        long accessCount = RedisUtil.increment(redisKey);

        // loginTime: This state is shared between login and star services.
        // Login service stores loginTime in Redis, and star service retrieves the state from LoginFilter.
        if (loginTime == null || loginTime.isEmpty()) {
            loginTime = "unknown";
        }
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        String accessTimestamp = dateFormat.format(new Date());
        System.out.println("LoginTimeStamp: " + loginTime + ", Timestamp: " + accessTimestamp + ", Username: " + username + ", accessCount: " + accessCount);


        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {
        /**try (Connection conn = java.sql.DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/moviedb?autoReconnect=true&allowPublicKeyRetrieval=true&useSSL=false",
                    "mytestuser",
                    "My6$Password")) {*/

            // Setting Search Components
            /**
            String qTitle = request.getParameter("title");
            String qYear = request.getParameter("year");
            String qDirector = request.getParameter("director");
            String qStar = request.getParameter("star");
            String qGenre = request.getParameter("genre");
            String startsWith = request.getParameter("startsWith");
            */


            /**
            String qTitle = paramMap.containsKey("title") ? paramMap.get("title")[0] : null;
            String qYear = paramMap.containsKey("year") ? paramMap.get("year")[0] : null;
            String qDirector = paramMap.containsKey("director") ? paramMap.get("director")[0] : null;
            String qStar = paramMap.containsKey("star") ? paramMap.get("star")[0] : null;
            */

            String words = paramMap.containsKey("search") ? paramMap.get("search")[0] : null;
            System.out.println("Print words: " + words);

            Set<String> stopwords = Set.of(
                    "the","a","an","is","of","to","in","on","for","and","or","with"
            );

            String[] tokens = new String[0];
            if (words != null && !words.trim().isEmpty()) {

                words = words.replaceAll("[^a-zA-Z0-9 ]", " ");
                tokens = words.trim().split("\\s+");
            }

            StringJoiner joiner = new StringJoiner(" "); // Join with a single space

            for (String token : tokens) {
                if (token != null && !token.trim().isEmpty()) {
                    if (stopwords.contains(token)) {
                        joiner.add(token + "*");
                    }
                    else {
                        joiner.add("+" + token + "*");
                    }

                }
            }
            String qSearch = joiner.toString();
            System.out.println("qSearch: " + qSearch);


            String qGenre = paramMap.containsKey("genre") ? paramMap.get("genre")[0] : null;
            String startsWith = paramMap.containsKey("startsWith") ? paramMap.get("startsWith")[0] : null;

            ArrayList<String> conditions = new ArrayList<>();
            ArrayList<Object> paramValues = new ArrayList<>();


            /**
            if (qTitle != null && !qTitle.isEmpty()) {
                //conditions.add("m.title LIKE '%" + qTitle.trim() + "%'");
                conditions.add("m.title LIKE ?");
                paramValues.add("%" + qTitle.trim() + "%");
            }
            if (qYear != null && !qYear.isEmpty()) {
                //conditions.add("m.year = " + qYear.trim());
                try {
                    int yearInt = Integer.parseInt(qYear.trim());
                    //conditions.add("m.year = " + yearInt);
                    conditions.add("m.year = ?");
                    paramValues.add(yearInt);
                } catch (NumberFormatException e) {
                    request.getServletContext().log("Invalid year parameter: " + qYear);
                    // skip the year filter
                }
            }
            if (qDirector != null && !qDirector.isEmpty()) {
                //conditions.add("m.director LIKE '%" + qDirector.trim() + "%'"); //
                conditions.add("m.director LIKE ?");
                paramValues.add("%" + qDirector.trim() + "%");
            }
            if (qStar != null && !qStar.isEmpty()) {
                //conditions.add("s.stars LIKE '%" + qStar.trim() + "%'"); //  s.stars
                conditions.add("s.stars LIKE ?");
                paramValues.add("%" + qStar.trim() + "%");
            }
            */

            String searchQuery = "";
            if (qSearch != null && !qSearch.isEmpty()) {
                //conditions.add("g.genres LIKE '%" + qGenre.trim() + "%'"); //  g.genres
                request.getServletContext().log("passed qSearch: " + qSearch);
                System.out.println("qSearch: " + qSearch);
                //String safeSearch = qSearch.replace("'", "\\'");
                //conditions.add("MATCH(m.title) AGAINST (? IN BOOLEAN MODE)");
                searchQuery = " WHERE MATCH(m.title) AGAINST (? IN BOOLEAN MODE) ";

                paramValues.add(qSearch);
                //paramValues.add(yearList);
            }



            if (qGenre != null && !qGenre.isEmpty()) {
                //conditions.add("g.genres LIKE '%" + qGenre.trim() + "%'"); //  g.genres
                conditions.add("g.genres LIKE ?");
                paramValues.add("%" + qGenre.trim() + "%");
            }
            if (startsWith != null && !startsWith.isEmpty()) {
                if (startsWith.equals("*")) {
                    conditions.add("m.title REGEXP '^[^A-Za-z0-9]'");
                } else {
                    //conditions.add("m.title LIKE '" + startsWith.trim() + "%'"); //
                    conditions.add("m.title LIKE ?");
                    paramValues.add(startsWith.trim() + "%");
                }
            }

            String dynQuery = "";
            if (!conditions.isEmpty()) {
                request.getServletContext().log("passed conditions: " + conditions);
                System.out.println("passed conditions: " + conditions);
                dynQuery = " WHERE " + String.join(" AND ", conditions);
            }

            // Setting order by title and rating
            // String sortByCheck = request.getParameter("sortBy");
            String sortByCheck = paramMap.containsKey("sortBy") ? paramMap.get("sortBy")[0] : null;
            String sortBy = "";
            if (sortByCheck != null && !sortByCheck.isEmpty()) {
                request.getServletContext().log("passed sort check");
                System.out.println("passed sort check: " + sortByCheck);
                sortBy = " ORDER BY " + sortByCheck;
                //sortBy = " ORDER BY ?";
            }

            // Setting limit and offset
            int qPage = 1;
            int qLimit = 10;
            //String pageParam = request.getParameter("page");
            //String limitParam = request.getParameter("limit");
            String pageParam = paramMap.containsKey("page") ? paramMap.get("page")[0] : null;
            String limitParam = paramMap.containsKey("limit") ? paramMap.get("limit")[0] : null;

            if (pageParam != null) {
                qPage = Integer.parseInt(pageParam);
            }
            if (limitParam != null) {
                qLimit = Math.min(Integer.parseInt(limitParam), 100);
            }

            //String limitOffset = " LIMIT " + qLimit + " OFFSET " + ((qPage - 1) * qLimit);
            String limitOffset = " LIMIT ? OFFSET ?";
            paramValues.add(qLimit);
            paramValues.add((qPage - 1) * qLimit);

            String query = "SELECT m.id, m.title AS title, m.year, m.director, " +
                    "m.rating AS rating, " +
                    "g.genres, s.stars " +
                    "FROM " +
                    "(" +
                        "SELECT m.id, m.title AS title, m.year, m.director, " +
                        "IFNULL(AVG(r.rating), 0) AS rating " +
                        "FROM movies m " +
                        "LEFT JOIN ratings r ON m.id = r.movieId " +
                        searchQuery +
                        "GROUP BY m.id " + sortBy +
                        //"ORDER BY avgRating DESC " +
                        //"LIMIT 20" +
                    ") AS m " +
                    "LEFT JOIN " +
                    "(" +
                        "SELECT gim.movieId, GROUP_CONCAT(DISTINCT g.name ORDER BY g.name ASC) AS genres " +
                        "FROM genres_in_movies AS gim " +
                        "LEFT JOIN genres AS g ON g.id = gim.genreId " +
                        "GROUP BY gim.movieId" +
                    ") AS g ON m.id = g.movieId " +
                    "LEFT JOIN " +
                    "(" +
                        "SELECT sim.movieId, GROUP_CONCAT(DISTINCT CONCAT(s.id, '__ ', s.name) " +
                                                            "ORDER BY count_movies.movie_ct DESC, s.name ASC SEPARATOR ', ') AS stars " +
                        "FROM stars_in_movies AS sim " +
                        "LEFT JOIN stars AS s ON s.id = sim.starId " +
                        "LEFT JOIN " +
                        "(" +
                            "SELECT starId AS sId, COUNT(movieId) AS movie_ct " +
                            "FROM stars_in_movies " +
                            "GROUP BY starId" +
                        ") AS count_movies ON sim.starId = count_movies.sId " +

                        "GROUP BY sim.movieId" +
                    ") AS s ON m.id = s.movieId " +
                    dynQuery + limitOffset;


            System.out.println("======= FINAL SQL =======");
            System.out.println(query);
            System.out.println("======= PARAMS =======");
            System.out.println(paramValues);

            // Declare our statement
            //Statement statement = conn.createStatement();
            PreparedStatement statement = conn.prepareStatement(query);

            System.out.println("Reached Prepared Statement");

            for (int i = 0; i < paramValues.size(); i++) {
                Object value = paramValues.get(i);
                if (value instanceof String ) statement.setString(i + 1, (String) value);
                else if (value instanceof Integer) statement.setInt(i + 1, (Integer) value);
            }

            long startTimeTJ = System.nanoTime();
            // Perform the query
            ResultSet rs = statement.executeQuery();

            System.out.println("Reached ResultSet");

            JsonArray jsonArray = new JsonArray();

            // Iterate through each row of rs
            while (rs.next()) {
                String movieId = rs.getString("id");
                String title = rs.getString("title");
                int year = rs.getInt("year");
                String director = rs.getString("director");
                float rating = rs.getFloat("rating");

                String genresStr = rs.getString("genres");
                String[] genres = (genresStr != null) ? genresStr.split(",") : new String[0];

                String starsStr = rs.getString("stars");
                String[] stars = (starsStr != null) ? starsStr.split(",") : new String[0];
                //String genres[] = rs.getString("genres").split(",");
                //String stars[] = rs.getString("stars").split(",");

                //String starIds[] = rs.getString("star_ids").split(",");
                //String starNames[] = rs.getString("star_names").split(",");

                // Create a JsonObject based on the data we retrieve from rs
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("movieId", movieId);
                jsonObject.addProperty("title", title);
                jsonObject.addProperty("year", year);
                jsonObject.addProperty("director", director);
                jsonObject.addProperty("rating", rating);

                JsonArray genreArray = new JsonArray();
                for(int i = 0; i < Math.min(3, genres.length); i++)
                {
                    genreArray.add(genres[i]);
                }
                jsonObject.add("genres", genreArray);

                JsonArray starArray = new JsonArray();
                for(int i = 0; i < Math.min(3, stars.length); i++)
                {
                    String[] parts = stars[i].split("__ ");
                    if (parts.length < 2) {
                        // skip this entry or handle gracefully
                        continue;
                    }
                    JsonObject starJsonObject = new JsonObject();
                    starJsonObject.addProperty("starId", parts[0].trim());
                    starJsonObject.addProperty("name", parts[1].trim());
                    starArray.add(starJsonObject);
                }
                jsonObject.add("stars", starArray);

                jsonArray.add(jsonObject);
            }

            long endTimeTJ = System.nanoTime();
            long elapsedTimeTJ = endTimeTJ - startTimeTJ;

            request.setAttribute("elapsedTimeTJ", elapsedTimeTJ);

            rs.close();
            statement.close();

            // Log to localhost log
            request.getServletContext().log("getting " + jsonArray.size() + " results");

            // Write JSON string to output
            //out.write(jsonArray.toString());
            // Set response status to 200 (OK)
            //response.setStatus(200);

            JsonObject responseJson = new JsonObject();
            responseJson.addProperty("sortBy", sortByCheck);
            responseJson.addProperty("page", qPage);
            responseJson.addProperty("limit", qLimit);
            responseJson.add("movies", jsonArray);

            JsonObject filterArray = new JsonObject();

            /**
            filterArray.addProperty("title", qTitle);
            filterArray.addProperty("year", qYear);
            filterArray.addProperty("director", qDirector);
            filterArray.addProperty("star", qStar);
            */

            filterArray.addProperty("search", words);
            filterArray.addProperty("genre", qGenre);
            filterArray.addProperty("startsWith", startsWith);
            responseJson.add("filters", filterArray);

            out.write(responseJson.toString());
            response.setStatus(200);

        } catch (Exception e) {

            // Write error message JSON object to output
            e.printStackTrace();
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.toString());
            out.write(jsonObject.toString());

            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }

        // Always remember to close db connection after usage. Here it's done by try-with-resources

    }
}