package xmlParser;

import java.io.*;
import java.sql.*;
import java.util.HashMap;
import java.util.HashSet;

public class MovieImporter {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/moviedb";
    private static final String USER = "mytestuser";
    private static final String PASS = "My6$Password";

    // Caches for Optimization & Deduplication
    private static HashMap<String, String> movieMap = new HashMap<>(); // Key: Title+Year+Director -> ID
    private static HashMap<String, String> starMap = new HashMap<>();  // Key: Name+BirthYear -> ID
    private static HashMap<String, Integer> genreMap = new HashMap<>(); // Key: Name -> ID

    // Maps to link CSV IDs to Database IDs
    private static HashMap<String, String> csvMovieIdToDbId = new HashMap<>();
    private static HashMap<String, String> csvStarIdToDbId = new HashMap<>();
    private static HashMap<String, Integer> csvGenreIdToDbId =  new HashMap<>();

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            conn.setAutoCommit(false);
            System.out.println("Starting Import Process...");

            // 1. Load existing data into HashMaps (Optimization #1)
            preloadData(conn);

            // 2. Process Parent Files (Optimization #2: Batching inside these methods)
            processMovies(conn, "xmlParser/csv_package/movies.csv");
            processStars(conn, "xmlParser/csv_package/stars.csv");
            processGenres(conn, "xmlParser/csv_package/genres.csv");

            // 3. Process Relationship Files
            processStarsInMovies(conn, "xmlParser/csv_package/stars_in_movies.csv");
            processGenresInMovies(conn, "xmlParser/csv_package/genres_in_movies.csv");

            System.out.println("All data processed successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void preloadData(Connection conn) throws SQLException {
        System.out.println("Caching existing data...");
        // Load Movies
        try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery("SELECT id, title, year, director FROM movies")) {
            while (rs.next()) {
                String key = (rs.getString("title") + rs.getInt("year") + rs.getString("director")).toLowerCase();
                movieMap.put(key, rs.getString("id"));
            }
        }

        // Load Stars
        try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery("SELECT id, name, birthYear FROM stars")) {
            while (rs.next()) {
                int birthYear = rs.getInt("birthYear");
                String key = (rs.getString("name") + (rs.wasNull() ? "" : birthYear)).toLowerCase();
                starMap.put(key, rs.getString("id"));
            }
        }

        // Load Genres
        try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery("SELECT id, name FROM genres")) {
            while (rs.next()) genreMap.put(rs.getString("name").toLowerCase(), rs.getInt("id"));
        }
        System.out.println("Cache built.");
    }

    private static void processMovies(Connection conn, String file) throws Exception {
        String sql = "INSERT INTO movies (id, title, year, director) VALUES (?, ?, ?, ?)";
        String nextId = getNextId(conn, "movies", "tt");

        try (PreparedStatement ps = conn.prepareStatement(sql);
             BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine(); // Skip header
            String line;
            int count = 0;
            while ((line = br.readLine()) != null) {
                try {
                    String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    String csvId = data[0].trim();
                    String title = data[1].trim().replace("\"", "");
                    int year = Integer.parseInt(data[2].trim());
                    //String director = data[3].trim();
                    String director = (data.length > 3) ? data[3].trim() : "Unknown";

                    String key = (title + year + director).toLowerCase();
                    if (!movieMap.containsKey(key)) {
                        ps.setString(1, nextId);
                        ps.setString(2, title);
                        ps.setInt(3, year);
                        ps.setString(4, director);
                        ps.addBatch();
                        movieMap.put(key, nextId);
                        csvMovieIdToDbId.put(csvId, nextId);
                        nextId = incrementId(nextId, "tt");
                        count++;
                    } else {
                        csvMovieIdToDbId.put(csvId, movieMap.get(key));
                    }
                } catch (Exception e) {
                    System.err.println("Movie Inconsistency: " + line + " | Reason: " + e.getMessage());
                }
            }
            ps.executeBatch();
            conn.commit();
            System.out.println("Inserted " + count + " new movies.");
        }
    }


    private static void processStars(Connection conn, String file) throws Exception {
        String sql = "INSERT INTO stars (id, name, birthYear) VALUES (?, ?, ?)";
        String nextId = getNextId(conn, "stars", "nm");

        try (PreparedStatement ps = conn.prepareStatement(sql);
             BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine(); // Skip header
            String line;
            int count = 0;
            while ((line = br.readLine()) != null) {
                try {
                    String[] data = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    String csvId = data[0].trim();
                    String name = data[1].trim().replace("\"", "");
                    //int year = Integer.parseInt(data[2].trim());
                    Integer year = null;
                    if (data.length > 2 && !data[2].trim().isEmpty()) {
                        try {
                            year = Integer.parseInt(data[2].trim());
                        } catch (NumberFormatException e) {
                            year = null;
                        }
                    }

                    String key = (name + (year == null ? "" : year)).toLowerCase();
                    if (!starMap.containsKey(key)) {
                        ps.setString(1, nextId);
                        ps.setString(2, name);
                        if (year != null) ps.setInt(3, year); else ps.setNull(3, Types.INTEGER);

                        ps.addBatch();
                        starMap.put(key, nextId);
                        csvStarIdToDbId.put(csvId, nextId);
                        nextId = incrementId(nextId, "nm");
                        count++;
                    } else {
                        csvStarIdToDbId.put(csvId, starMap.get(key));
                    }
                } catch (Exception e) {
                    System.err.println("Star Inconsistency: " + line + " | Reason: " + e.getMessage());
                }
            }
            ps.executeBatch();
            conn.commit();
            System.out.println("Inserted " + count + " new stars.");
        }
    }


    private static void processGenres(Connection conn, String file) throws Exception {
        String sql = "INSERT INTO genres (name) VALUES (?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
             BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine();
            String line;
            int count = 0;
            while ((line = br.readLine()) != null) {
                try {
                    String[] data = line.split(",");
                    String csvGenreId = data[0].trim();
                    String name = data[1].trim().replace("\"", "");

                    String key = name.toLowerCase();
                    if (!genreMap.containsKey(key)) {
                        ps.setString(1, name);
                        ps.executeUpdate(); // Use executeUpdate to get the Auto-increment ID back

                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) {
                                int newId = rs.getInt(1);
                                genreMap.put(key, newId);
                                // Store the mapping from CSV ID (like '1') to DB ID (like '52')
                                // We will need this for genres_in_movies.csv
                                // Create a new map for this: private static HashMap<String, Integer> csvGenreIdToDbId
                                csvGenreIdToDbId.put(csvGenreId, newId);
                            }
                        }
                        count++;
                    }
                    else {
                        int existingId = genreMap.get(key);
                        csvGenreIdToDbId.put(csvGenreId, existingId);
                    }
                } catch (Exception e) {
                    System.err.println("Genre Inconsistency: " + line + " | Reason: " + e.getMessage());
                }
            }
            conn.commit();
            System.out.println("Inserted " + count + " new genres.");
        }
    }

    private static void processStarsInMovies(Connection conn, String file) throws Exception {
        String sql = "INSERT INTO stars_in_movies (starId, movieId) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");

                if (data.length < 2) {
                    System.err.println("StarsInMovies Inconsistency: Missing Star or Movie ID | " + line);
                    continue;
                }

                String csvStarId = data[0].trim();
                String csvMovieId = data[1].trim();

                // Translate CSV IDs to our new Database IDs
                String dbStarId = csvStarIdToDbId.get(csvStarId);
                String dbMovieId = csvMovieIdToDbId.get(csvMovieId);

                if (dbStarId != null && dbMovieId != null) {
                    ps.setString(1, dbStarId);
                    ps.setString(2, dbMovieId);
                    ps.addBatch();
                }
            }
            ps.executeBatch();
            conn.commit();
        }
    }


    private static void processGenresInMovies(Connection conn, String file) throws Exception {
        String sql = "INSERT INTO genres_in_movies (genreId, movieId) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");

                if (data.length < 2) {
                    System.err.println("GenresInMovies Inconsistency: Line too short | " + line);
                    continue;
                }

                String csvGenreId = data[0].trim();
                String csvMovieId = data[1].trim();

                // Translate CSV IDs to our new Database IDs
                Integer dbGenreId = csvGenreIdToDbId.get(csvGenreId);
                String dbMovieId = csvMovieIdToDbId.get(csvMovieId);

                if (dbGenreId != null && dbMovieId != null) {
                    ps.setInt(1, dbGenreId);
                    ps.setString(2, dbMovieId);
                    ps.addBatch();
                }
            }
            ps.executeBatch();
            conn.commit();
        }
    }


    // Helper: Increment IDs like tt0123456 or nm0123456
    private static String incrementId(String id, String prefix) {
        int val = Integer.parseInt(id.substring(prefix.length()));
        return String.format(prefix + "%07d", val + 1);
    }

    private static String getNextId(Connection conn, String table, String prefix) throws SQLException {
        try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery("SELECT MAX(id) FROM " + table)) {
            if (rs.next() && rs.getString(1) != null) return incrementId(rs.getString(1), prefix);
        }
        return prefix + "0000001";
    }

    // (Note: Similar logic would be implemented for processStars, processGenres, etc.)
    // For brevity, ensure you implement similar batching and error reporting in those methods.
}