# cs122b-winter-2026-one

Project 4

Demo Video 4.1:

Demo Video 4.2:

# Connection Pooling

#### Include the filename/path of all code/configuration files in GitHub of using JDBC Connection Pooling.

Filenames with Prepared Statements:

src/main/java/AddStarServlet

src/main/java/AutoCompleteServlet

src/main/java/EmployeeLoginServlet.java

src/main/java/GenreServlet.java

src/main/java/LoginServlet.java

src/main/java/MetaDataServlet.java

src/main/java/MovieListServlet.java

src/main/java/PaymentServlet.java

src/main/java/SingleMovieServlet.java

src/main/java/SingleStarServlet.java

src/main/java/MovieImporter.java



Filenames using JDBC Connection Pooling:

src/main/java/AddMovieServlet

src/main/java/AddStarServlet

src/main/java/AutoCompleteServlet

src/main/java/EmployeeLoginServlet.java

src/main/java/GenreServlet.java

src/main/java/LoginServlet.java

src/main/java/MetaDataServlet.java

src/main/java/MovieListServlet.java

src/main/java/PaymentServlet.java

src/main/java/SingleMovieServlet.java

src/main/java/SingleStarServlet.java

#### Explain how Connection Pooling is utilized in the Fabflix code.

In the java code above, connectiong pooling reduces the number of new connections. The datasource is set to (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb") as the pool resource.
Connection conn = dataSource.getConnection() is used in the try-catch block to get the connection from the datasource. After the try-catch block, since conn is a pooled connection, it goes back into the pool for the next user.
    
#### Explain how Connection Pooling works with two backend SQL.

The two backend SQLs have different purposes and can share the workload since connection pooling is managing two different streams of data. When the workload is shared, the backend SQLs are getting less overwhelmed and if one of them crashes, the pooling can rely on the other backend.

# Master/Slave

### Include the filename/path of all code/configuration files in GitHub of routing queries to Master/Slave SQL.

src/main/webapp/META-INF/context.xml

Read/Write Routing (Master):

src/main/java/AddMovieServlet

src/main/java/AddStarServlet

src/main/java/PaymentServlet.java

Read Routing (Slave):

src/main/java/AutoCompleteServlet

src/main/java/EmployeeLoginServlet.java

src/main/java/GenreServlet.java

src/main/java/LoginServlet.java

src/main/java/MetaDataServlet.java

src/main/java/MovieListServlet.java

src/main/java/SingleMovieServlet.java

src/main/java/SingleStarServlet.java

#### How read/write requests were routed to Master/Slave SQL?

The context.xml sets up two resources, jdbc/slave and jdbc/master. The java servlets that reads the database looks up "java:comp/env/jdbc/slave" for its slave instance. The java servlets that writes to the database looks up "java:comp/env/jdbc/master" for its master instance.

- # JMeter TS/TJ Time Logs
    - #### Instructions of how to use the `log_processing.*` script to process the JMeter logs.
     After running 1000 queries using JMeter, performance_log.txt is created in the root folder. In the root folder, the command (use sudo python3 log_processing.py performance_log.txt) to process the JMeter logs.

- # JMeter TS/TJ Time Measurement Report

| **Single-instance Version Test Plan**          | **Graph Results Screenshot** | **Average Query Time(ms)** | **Average Search Servlet Time(ms)** | **Average JDBC Time(ms)** | **Analysis** |
|------------------------------------------------|------------------------------|----------------------------|-------------------------------------|---------------------------|--------------|
| Case 1: HTTP/1 thread                          | ![](path to image in img/)   | 176                         | 226                                  | 225                        | ??           |
| Case 2: HTTP/10 threads                        | ![](path to image in img/)   | 1012                         | 1712                                  | 1711                        | ??           |
| Case 3: HTTPS/10 threads                       | ![](path to image in img/)   | 3072                         | 5942                                  | 5940                        | ??           |
| Case 4: HTTP/10 threads/No connection pooling  | ![](path to image in img/)   | 1819                         | 1776                                  | 1764                        | ??           |

| **Scaled Version Test Plan**                   | **Graph Results Screenshot** | **Average Query Time(ms)** | **Average Search Servlet Time(ms)** | **Average JDBC Time(ms)** | **Analysis** |
|------------------------------------------------|------------------------------|----------------------------|-------------------------------------|---------------------------|--------------|
| Case 1: HTTP/1 thread                          | ![](path to image in img/)   | 171                         | 230                                  | 229                        | ??           |
| Case 2: HTTP/10 threads                        | ![](path to image in img/)   | 1798                         | 1755                                  | 1754                        | ??           |
| Case 3: HTTP/10 threads/No connection pooling  | ![](path to image in img/)   | 1767                         | 1720                                  | 1706                        | ??           |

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
