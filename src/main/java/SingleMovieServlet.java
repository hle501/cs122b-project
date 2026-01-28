//package main.java;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Arrays;

import static java.lang.System.out;

@WebServlet(name = "SingleMovieServlet", urlPatterns = "/api/movie")
public class SingleMovieServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Create a dataSource which registered in web.
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("application/json"); // Response mime type

        String id = request.getParameter("id");

        request.getServletContext().log("getting id: " + id);

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection conn = dataSource.getConnection()) {

            // Declare our statement
            //Statement statement = conn.createStatement();

            String query = "SELECT m.id, m.title, m.year, m.director, " +
                    "AVG(r.rating) AS rating, " +
                    "GROUP_CONCAT(DISTINCT g.name ORDER BY g.name ASC) AS genres, " +
                    "GROUP_CONCAT(DISTINCT CONCAT(s.id, '__ ', s.name) " +
                                        "ORDER BY count_movies.movie_ct DESC, s.name ASC SEPARATOR ', ') AS stars " +
                    "FROM movies m " +
                    "LEFT JOIN genres_in_movies gim ON m.id = gim.movieId " +
                    "LEFT JOIN genres g ON g.id = gim.genreId " +
                    "LEFT JOIN stars_in_movies sim ON m.id = sim.movieId " +
                    "LEFT JOIN stars s ON sim.starId = s.id " +

                    "LEFT JOIN " +
                    "(" +
                        "SELECT starId AS sId, COUNT(movieId) AS movie_ct " +
                        "FROM stars_in_movies " +
                        "GROUP BY starId" +
                    ") AS count_movies ON count_movies.sId = sim.starId " +

                    "LEFT JOIN ratings r ON m.id = r.movieId " +
                    "WHERE m.id = ? " +
                    "GROUP BY m.id, m.title, m.year, m.director";

            PreparedStatement statement = conn.prepareStatement(query);

            // Set the parameter represented by "?" in the query to the id we get from url,
            // num 1 indicates the first "?" in the query
            statement.setString(1, id);

            // Perform the query
            ResultSet rs = statement.executeQuery();

            JsonArray jsonArray = new JsonArray();

            // Iterate through each row of rs
            while (rs.next()) {
                String movieId = rs.getString("id");
                String title = rs.getString("title");
                int year = rs.getInt("year");
                String director = rs.getString("director");
                float rating = rs.getFloat("rating");

                String genresStr = rs.getString("genres") == null ? "" : rs.getString("genres");
                String starsStr  = rs.getString("stars")  == null ? "" : rs.getString("stars");

                String genres[] = genresStr.split(",");
                String stars[] = starsStr.split(",");


                //String genres[] = rs.getString("genres").split(",");
                //String stars[] = rs.getString("stars").split(",");


                // Create a JsonObject based on the data we retrieve from rs
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("movieId", movieId);
                jsonObject.addProperty("title", title);
                jsonObject.addProperty("year", year);
                jsonObject.addProperty("director", director);
                jsonObject.addProperty("rating", rating);

                JsonArray genreArray = new JsonArray();
                Arrays.stream(genres).map(String::trim).forEach(genreArray::add);
                jsonObject.add("genres", genreArray);

                JsonArray starArray = new JsonArray();
                for (String star : stars) {
                    if (!star.contains("__ ")) continue;
                    String[] parts = star.split("__ ");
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
            rs.close();
            statement.close();

            // Log to localhost log
            request.getServletContext().log("getting " + jsonArray.size() + " results");

            // Write JSON string to output
            out.write(jsonArray.toString());
            // Set response status to 200 (OK)
            response.setStatus(200);

        } catch (Exception e) {

            // Write error message JSON object to output
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());
            request.getServletContext().log("Error:", e);
            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }

        // Always remember to close db connection after usage. Here it's done by try-with-resources

    }
}