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

@WebServlet(name = "SingleStarServlet", urlPatterns = "/api/star")
public class SingleStarServlet extends HttpServlet {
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

            String query = "SELECT s.id, s.name, s.birthYear, " +
                    "GROUP_CONCAT(DISTINCT CONCAT(m.id, '__ ', m.title) " +
                                    "ORDER BY m.year IS NULL, m.year DESC, m.title ASC SEPARATOR '\n') AS movies " +
                    //
                    "FROM stars s " +
                    "LEFT JOIN stars_in_movies sim ON s.id = sim.starId " +
                    "LEFT JOIN movies m ON sim.movieId = m.id " +
                    "WHERE s.id = ? " +
                    "GROUP BY s.id, s.name, s.birthYear";

            PreparedStatement statement = conn.prepareStatement(query);

            // Set the parameter represented by "?" in the query to the id we get from url,
            // num 1 indicates the first "?" in the query
            statement.setString(1, id);

            // Perform the query
            ResultSet rs = statement.executeQuery();

            JsonArray jsonArray = new JsonArray();

            // Iterate through each row of rs
            while (rs.next()) {
                String starId = rs.getString("id");
                String name = rs.getString("name");
                Integer birthYear = (Integer) rs.getObject("birthYear");
                String movies[] = rs.getString("movies").split("\n");
                //String movieIds[] = rs.getString("movieIds").split(",");
                //String titles[] = rs.getString("movieTitles").split(",");

                // Create a JsonObject based on the data we retrieve from rs
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("starId", starId);
                jsonObject.addProperty("name", name);

                if (birthYear != null) {
                    jsonObject.addProperty("birthYear", birthYear);
                }
                else {
                    jsonObject.addProperty("birthYear", "N/A");
                }

                JsonArray moviesArray = new JsonArray();

                for (String movie : movies)
                {
                    String[] parts = movie.split("__ ");
                    if (parts.length < 2) {
                        // skip this entry or handle gracefully
                        continue;
                    }
                    JsonObject movieJsonObject = new JsonObject();
                    movieJsonObject.addProperty("movieId", parts[0].trim());
                    movieJsonObject.addProperty("title", parts[1].trim());
                    moviesArray.add(movieJsonObject);
                }

                jsonObject.add("movies", moviesArray);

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