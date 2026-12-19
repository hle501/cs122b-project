# cs122b-winter-2026-one

## Project 1

Demo Project 1 video URL: https://drive.google.com/file/d/1J95aedsjX5DDBQpZRynWYbN_SK_kc-ZZ/view?usp=sharing

Contribution: Harrison Le - I worked alone on this project.

## Project 2

In movies.MovieListServlet.java, I used LIKE predicates for searching the substring of a movie title, director, and star and for browsing genres and titles based on their first letter.

The structure of the query string I used: 

"column_name LIKE '%" + pattern.trim() + "%'"

The structure for startsWith:

"column_name LIKE '" + pattern.trim() + "%'"

I added these query strings to the WHERE clause of the main query string to be executed into the result set.

Demo Project 2 video URL: https://drive.google.com/file/d/1TG85ME2Yi92SI7i5uqKbPp2xXo2PR_xi/view?usp=sharing

## Project 3

Demo Video 3: https://drive.google.com/file/d/1h-K2KRMhFicYUT-4rcNgMCYjmhOG2YjP/view?usp=sharing

Filenames with Prepared Statements:

movies.AddStarServlet

login.EmployeeLoginServlet.java

movies.GenreServlet.java

login.LoginServlet.java

movies.MetaDataServlet.java

movies.MovieListServlet.java

movies.PaymentServlet.java

movies.SingleMovieServlet.java

movies.SingleStarServlet.java

MovieImporter.java

Optimization Strategies: The first strategy was loading all existing movies into a HashMap once at the start to check existence in-memory, instead of running SELECT * FROM table for every row to check for duplicates. The second strategy was using ps.addBatch() and ps.executeBatch() in Java to send 1,000+ rows in a single network trip. Compared to sending each record to the DB immediately after parsing, this approach reduces the overhead of individual statement execution.

Inconsistent data report is located in report.txt in the project root folder.

## Project 4

Demo Video 4.1: https://drive.google.com/file/d/1P1SJ-A3K2X3i7WAC1WIRMu5b9BxVNnaN/view?usp=sharing 

Demo Video 4.2: https://drive.google.com/file/d/1ptNwvhwSqIYUA3IbbeXFGeYsRenhEhxc/view?usp=sharing

### Connection Pooling

#### Include the filename/path of all code/configuration files in GitHub of using JDBC Connection Pooling.

Filenames with Prepared Statements:

src/main/java/movies.AddStarServlet

src/main/java/movies.AutoCompleteServlet

src/main/java/login.EmployeeLoginServlet.java

src/main/java/movies.GenreServlet.java

src/main/java/login.LoginServlet.java

src/main/java/movies.MetaDataServlet.java

src/main/java/movies.MovieListServlet.java

src/main/java/movies.PaymentServlet.java

src/main/java/movies.SingleMovieServlet.java

src/main/java/movies.SingleStarServlet.java

src/main/java/MovieImporter.java



Filenames using JDBC Connection Pooling:

src/main/java/movies.AddMovieServlet

src/main/java/movies.AddStarServlet

src/main/java/movies.AutoCompleteServlet

src/main/java/login.EmployeeLoginServlet.java

src/main/java/movies.GenreServlet.java

src/main/java/login.LoginServlet.java

src/main/java/movies.MetaDataServlet.java

src/main/java/movies.MovieListServlet.java

src/main/java/movies.PaymentServlet.java

src/main/java/movies.SingleMovieServlet.java

src/main/java/movies.SingleStarServlet.java

#### Explain how Connection Pooling is utilized in the Fabflix code.

In the java code above, connectiong pooling reduces the number of new connections. The datasource is set to (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb") as the pool resource.
Connection conn = dataSource.getConnection() is used in the try-catch block to get the connection from the datasource. After the try-catch block, since conn is a pooled connection, it goes back into the pool for the next user.
    
#### Explain how Connection Pooling works with two backend SQL.

The two backend SQLs have different purposes and can share the workload since connection pooling is managing two different streams of data. When the workload is shared, the backend SQLs are getting less overwhelmed and if one of them crashes, the pooling can rely on the other backend.

### Master/Slave

### Include the filename/path of all code/configuration files in GitHub of routing queries to Master/Slave SQL.

src/main/webapp/META-INF/context.xml

Read/Write Routing (Master):

src/main/java/movies.AddMovieServlet

src/main/java/movies.AddStarServlet

src/main/java/movies.PaymentServlet.java

Read Routing (Slave):

src/main/java/movies.AutoCompleteServlet

src/main/java/login.EmployeeLoginServlet.java

src/main/java/movies.GenreServlet.java

src/main/java/login.LoginServlet.java

src/main/java/movies.MetaDataServlet.java

src/main/java/movies.MovieListServlet.java

src/main/java/movies.SingleMovieServlet.java

src/main/java/movies.SingleStarServlet.java

#### How read/write requests were routed to Master/Slave SQL?

The context.xml sets up two resources, jdbc/slave and jdbc/master. The java servlets that reads the database looks up "java:comp/env/jdbc/slave" for its slave instance. The java servlets that writes to the database looks up "java:comp/env/jdbc/master" for its master instance.

- ### JMeter TS/TJ Time Logs
    - #### Instructions of how to use the `log_processing.*` script to process the JMeter logs.
     Run cd /var/lib/tomcat10/webapps/cs122b-winter-2026-one/ to find performance_log.txt. Then run sudo python3 log_processing.py performance_log.txt to get ts and tj.
  When doing the scaled section, run cat /var/lib/tomcat10/webapps/cs122b-winter-2026-one/performance_log.txt in the slave terminal. Run nano slave_log.txt in the master terminal and copy content from slave performance_log to slave_log.txt. Run cat performance_log.txt slave_log.txt > combined_scaled.txt and python3 log_processing.py combined_scaled.txt.

- ### JMeter TS/TJ Time Measurement Report

| **Single-instance Version Test Plan**          | **Graph Results Screenshot** | **Average Query Time(ms)** | **Average Search Servlet Time(ms)** | **Average JDBC Time(ms)** | **Analysis** |
|------------------------------------------------|------------------------------|----------------------------|-------------------------------------|---------------------------|--------------|
| Case 1: HTTP/1 thread                          | ![Case 1](img2/Case1.png)   | 387                         | 223                                  | 222                        | This is the control and the system is under no stress. Database query is the primary consumer of time           |
| Case 2: HTTP/10 threads                        | ![Case 2](img2/Case2.png)   | 1605                         | 1300                                  | 1298                        | The lantency increased from Case 1 Tq to Case2 Tq. There is wait time for each thread, since CPU and Database handle multiple requests.           |
| Case 3: HTTPS/10 threads                       | ![Case 3](img2/Case3.png)   | 5904                         | 5578                                  | 5577                        | This Tq is a massive jump. HTTPS added significant computational cost to every single request on a single instance.           |
| Case 4: HTTP/10 threads/No connection pooling  | ![Case 4](img2/Case4.png)   | 1535                         | 1189                                  | 1178                        | Increased overhead due to lack of connection pooling. Time was lost establishing new connections.          |

| **Scaled Version Test Plan**                   | **Graph Results Screenshot** | **Average Query Time(ms)** | **Average Search Servlet Time(ms)** | **Average JDBC Time(ms)** | **Analysis** |
|------------------------------------------------|------------------------------|----------------------------|-------------------------------------|---------------------------|--------------|
| Case 1: HTTP/1 thread                          | ![Case 5](img2/Case5.png)   | 395                         | 231                                  | 230                        | This Tq is slightly higher than that of Single Case 1. The request has to hop through the Load Balancer, adding a small network delay          |
| Case 2: HTTP/10 threads                        | ![Case 6](img2/Case6.png)   | 876                         | 447                                  | 446                        | By splitting the load across two instances, performance improved drastically compared to the single-instance version.           |
| Case 3: HTTP/10 threads/No connection pooling  | ![Case 7](img2/Case7.png)   | 917                         | 517                                  | 509                        | Results similar to Pooling Results. With 10 threads split across 2 machines, the connection overhead is less of a bottleneck than the DB processing itself.           |

## Project 5

Demo Video 5: https://drive.google.com/file/d/1v1sg9C9FDWC-0aCuk5rJr88d7zm_Bvcq/view?usp=sharing

Service: my-login-service-multi

/api/login

/_dashboard/api/login

Service: my-movies-service-multi

/api/movies

/api/movie

/api/star

/api/cart

/api/payment

/api/confirmation

/api/autocomplete

/api/genres

/_dashboard/api/metadata

/_dashboard/api/add_movie

/_dashboard/api/add_star

Service: redis-service 

N/A
