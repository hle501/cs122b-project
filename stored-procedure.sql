USE moviedb;
DROP PROCEDURE IF EXISTS add_movie;

DELIMITER //

CREATE PROCEDURE add_movie (
    IN movie_title VARCHAR(100),
    IN movie_year INT,
    IN movie_director VARCHAR(100),
    IN star_name VARCHAR(100),
    IN star_year INT,
    IN genre_name VARCHAR(100),
    OUT status_msg VARCHAR(255)
)
BEGIN
	DECLARE m_id VARCHAR(10);
	DECLARE s_id VARCHAR(10);
	DECLARE g_id INT;

	SELECT id INTO m_id FROM movies 
	WHERE title = movie_title AND year = movie_year AND director = movie_director LIMIT 1;

	IF m_id IS NOT NULL THEN
        	SET status_msg = 'Error: Movie already exists!';
    	ELSE
		SELECT CONCAT('tt', LPAD(CAST(SUBSTRING(MAX(id), 3) AS UNSIGNED) + 1, 7, '0')) INTO m_id FROM movies;
		INSERT INTO movies (id, title, year, director) 
		VALUES (m_id, movie_title, movie_year, movie_director);

	
		-- Handle Star
		SELECT id INTO s_id FROM stars 
		WHERE name = star_name AND birthYear = star_year LIMIT 1;
	
		IF s_id IS NULL THEN
			SELECT CONCAT('nm', LPAD(CAST(SUBSTRING(MAX(id), 3) AS UNSIGNED) + 1, 7, '0')) INTO s_id FROM stars;
			INSERT INTO stars (id, name, birthYear) VALUES (s_id, star_name, star_year);
		END IF;

		INSERT INTO stars_in_movies (starId, movieId) VALUES (s_id, m_id);

		-- Handle Genre
		SELECT id INTO g_id FROM genres 
		WHERE name = genre_name LIMIT 1;
	
		IF g_id IS NULL THEN
			INSERT INTO genres (name) VALUES (genre_name);
			SET g_id = LAST_INSERT_ID();
		END IF;

		INSERT INTO genres_in_movies (genreId, movieId) VALUES (g_id, m_id);

		SET status_msg = CONCAT('Success! Movie ID: ', m_id, ', Star ID: ', s_id, ', Genre ID: ', g_id);
	END IF;

END //

DELIMITER ;