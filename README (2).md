# FoundIt

Console-based lost-and-found system for the university community, backed by MySQL.
Reporters record lost and found items, claimants file claim requests, and OSA
validators record whether each claim was verified.

## Requirements

- JDK 17 or newer
- MySQL 8.0.16 or newer (earlier versions do not enforce the `CHECK` constraints)
- MySQL Connector/J 26.10.0 (`mysql-connector-j-26.10.0.jar`, included)

## Database setup

`sql/db.sql` creates the `foundit_db` database (12 tables) and loads sample data.
It starts with `DROP DATABASE IF EXISTS foundit_db`, so running it again resets
all data.

```sh
mysql -u root -p < sql/db.sql
```

## Layout

| Class | Responsibility |
|---|---|
| `Foundit` | entry point and main menu |
| `Database` | password prompt, connection, transaction rollback |
| `Console` | prompt/parse helpers shared by the menus |
| `ViewMenu` | listing each table |
| `InsertMenu` | adding rows (parent + child in one transaction) |
| `UpdateMenu` | editing rows (Enter keeps the current value) |
| `DeleteMenu` | removing rows after Y/N confirmation (children first) |
| `QueryMenu` | the eight canned report queries |

## Running

The app asks for the database password at startup; the password is not stored
anywhere. The connection URL and user are fixed in `Database.java` as `URL`
(`jdbc:mysql://localhost:3306/foundit_db`) and `USER` (`root`); edit them there
for another host, port, or user.

```sh
javac -d target/classes \
  -cp src/main/java/com/mycompany/foundit/mysql-connector-j-26.10.0.jar \
  $(find src/main/java -name '*.java')

java -cp "target/classes:src/main/java/com/mycompany/foundit/mysql-connector-j-26.10.0.jar" \
  com.mycompany.foundit.Foundit
```

On Windows, use `;` instead of `:` in the `-cp` value.

With Maven: `mvn exec:java` (see `exec.mainClass` in `pom.xml`).

## Menu

1. View records
2. Insert record
3. Update record
4. Delete record
5. Reports / queries
6. Exit

Reports / queries (option 5): items in a category, items with location and
reporter, items per reporter, found items never claimed, claims per validator,
items with more than one claim, five most recently found items, and average
hours from found to claim per category.

## Known limits

- No login or roles; every menu is open to whoever runs the program.
- Users cannot be added through the menu (use SQL).
- Database errors are shown as raw MySQL messages.

See the project documentation for the ERD, data dictionary, and test results.
