# cs122b-winter-2026-one

Project 3

Demo Video 3: https://drive.google.com/file/d/1h-K2KRMhFicYUT-4rcNgMCYjmhOG2YjP/view?usp=sharing

Filenames with Prepared Statements:

AddStarServlet

EmployeeLoginServlet.java

GenreServlet.java

LoginServlet.java

MetaDataServlet.java

MovieListServlet.java

PaymentServlet.java

SingleMovieServlet.java

SingleStarServlet.java

MovieImporter.java

Optimization Strategies: The first strategy was loading all existing movies into a HashMap once at the start to check existence in-memory, instead of running SELECT * FROM table for every row to check for duplicates. The second strategy was using ps.addBatch() and ps.executeBatch() in Java to send 1,000+ rows in a single network trip. Compared to sending each record to the DB immediately after parsing, this approach reduces the overhead of individual statement execution.

Inconsistent data report is located in report.txt in the project root folder.

Project 2

In MovieListServlet.java, I used LIKE predicates for searching the substring of a movie title, director, and star and for browsing genres and titles based on their first letter.

The structure of the query string I used: 

"column_name LIKE '%" + pattern.trim() + "%'"

The structure for startsWith:

"column_name LIKE '" + pattern.trim() + "%'"

I added these query strings to the WHERE clause of the main query string to be executed into the result set.

Demo Project 2 video URL: https://drive.google.com/file/d/1TG85ME2Yi92SI7i5uqKbPp2xXo2PR_xi/view?usp=sharing

Project 1

Demo Project 1 video URL: https://drive.google.com/file/d/1J95aedsjX5DDBQpZRynWYbN_SK_kc-ZZ/view?usp=sharing

Contribution: Harrison Le - I worked alone on this project.
