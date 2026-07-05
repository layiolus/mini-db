# MiniDB — Java Edition 🗄

A lightweight, SQL-like relational database engine built from scratch in Java. Supports table creation, data insertion, querying with filters, deletion, indexing, and file-based persistence.

## Features

- **SQL-like syntax** — familiar commands like `SELECT`, `INSERT`, `DELETE`
- **File-based persistence** — data survives restarts, saved to disk automatically
- **WHERE filtering** — query and delete rows by column value
- **Indexing** — create indexes on columns for faster lookups
- **Interactive REPL** — run queries directly from the terminal
- **Multi-table support** — create and manage multiple tables in one session

## Project Structure

mini-db/
├── src/
│   ├── MiniDB.java      # Entry point and REPL loop
│   ├── Parser.java      # SQL-like command parser
│   ├── Table.java       # Table operations (insert, select, delete)
│   ├── Row.java         # Row structure and serialization
│   ├── Index.java       # Column indexing for fast lookups
│   └── Storage.java     # File-based persistence layer
├── data/                # Auto-generated table files (.db)
└── README.md

## Build & Run

```bash
javac src/*.java -d src/
java -cp src MiniDB
```

## Supported Commands

| Command | Description |
|---------|-------------|
| `CREATE TABLE name (col1, col2, col3)` | Create a new table |
| `INSERT INTO name VALUES (v1, v2, v3)` | Insert a row |
| `SELECT * FROM name` | Select all rows |
| `SELECT * FROM name WHERE col = val` | Select with filter |
| `DELETE FROM name WHERE col = val` | Delete matching rows |
| `DROP TABLE name` | Delete a table |
| `CREATE INDEX ON name (col)` | Create index on a column |
| `DESC name` | Show table info |
| `TABLES` | List all tables |
| `EXIT` | Quit MiniDB |

## Example Session

```sql
minidb> CREATE TABLE players (id, name, country, goals)
✓ Table 'players' created with columns: [id, name, country, goals]

minidb> INSERT INTO players VALUES (1, Mbappe, France, 5)
✓ Row inserted.

minidb> INSERT INTO players VALUES (2, Messi, Argentina, 4)
✓ Row inserted.

minidb> SELECT * FROM players
+-----------------+-----------------+-----------------+-----------------+-
| id              | name            | country         | goals           |
+-----------------+-----------------+-----------------+-----------------+-
| 1               | Mbappe          | France          | 5               |
| 2               | Messi           | Argentina       | 4               |
+-----------------+-----------------+-----------------+-----------------+-
2 row(s) returned.

minidb> SELECT * FROM players WHERE country = France
+-----------------+-----------------+-----------------+-----------------+-
| id              | name            | country         | goals           |
+-----------------+-----------------+-----------------+-----------------+-
| 1               | Mbappe          | France          | 5               |
+-----------------+-----------------+-----------------+-----------------+-
1 row(s) returned.

minidb> DELETE FROM players WHERE id = 2
✓ 1 row(s) deleted.
```

## How Persistence Works

Every insert, update, and delete is immediately written to a `.db` file in the `data/` directory. When MiniDB starts, it scans the `data/` folder and automatically reloads all existing tables — no manual re-creation needed.

## Time Complexity

| Operation | Complexity |
|-----------|------------|
| INSERT | O(1) |
| SELECT (no index) | O(n) |
| SELECT (with index) | O(1) average |
| DELETE | O(n) |

