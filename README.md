# Task 19 – Library Management with List, Set, Map, and JDBC

Run `Main`. `LibraryService` keeps an `ArrayList<Book>`, a `HashSet<String>` of
unique authors, and a `HashMap<Integer, Book>` lookup index. It supports author
filtering and insert, availability update, and delete operations. Each successful
database change is reflected in the collections.

Expected table: `books(book_id, title, author, available)`. The `available` column
should be a MySQL `BOOLEAN`/`TINYINT`.

Set `DB_URL`, `DB_USER`, and `DB_PASSWORD`; include the MySQL JDBC driver on the
classpath. Compile the Java files in this folder together and run `Main`.
