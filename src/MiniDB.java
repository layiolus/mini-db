import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class MiniDB {
    private static Map<String, Table> tables = new HashMap<>();

    public static void main(String[] args) 
    {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("           🗄  MiniDB — Java Edition");
        System.out.println("  A lightweight SQL-like database engine");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println("Type HELP for available commands.\n"); //claude suggested design, might keep

        // Load any existing tables from disk on startup
        loadExistingTables();

        Scanner scanner = new Scanner(System.in);

        while(true) 
        {
            System.out.print("minidb> ");
            String input = scanner.nextLine().trim();

            if(input.isEmpty()) 
            {
                continue;
            }

            Parser.Command cmd = Parser.parse(input);

            switch(cmd.type) 
            {
                case "EXIT":
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;

                case "HELP":
                    printHelp();
                    break;

                case "TABLES":
                    listTables();
                    break;

                case "CREATE":
                    handleCreate(cmd);
                    break;

                case "INSERT":
                    handleInsert(cmd);
                    break;

                case "SELECT":
                    handleSelect(cmd);
                    break;

                case "DELETE":
                    handleDelete(cmd);
                    break;

                case "DROP":
                    handleDrop(cmd);
                    break;

                case "INDEX":
                    handleIndex(cmd);
                    break;

                case "DESC":
                    handleDesc(cmd);
                    break;

                default:
                    System.out.println("Unknown command. Type HELP for available commands.");
            }
        }
    }

    private static void loadExistingTables() 
    {
        List<String> savedTables = Storage.listTables();
        for(String tableName : savedTables) 
        {
            List<String> columns = Storage.loadColumns(tableName);
            if(!columns.isEmpty()) 
            {
                tables.put(tableName, new Table(tableName, columns));
                System.out.println("✓ Loaded table: " + tableName);
            }
        }
        if(!savedTables.isEmpty()) 
        {
            System.out.println();
        }
    }

    private static void handleCreate(Parser.Command cmd) 
    {
        if(cmd.tableName == null || cmd.columns.isEmpty()) 
        {
            System.out.println("Error: invalid CREATE TABLE command.");
            return;
        }
        if(tables.containsKey(cmd.tableName)) 
        {
            System.out.println("Error: table '" + cmd.tableName + "' already exists.");
            return;
        }
        Table table = new Table(cmd.tableName, cmd.columns);
        tables.put(cmd.tableName, table);
        Storage.save(cmd.tableName, cmd.columns, List.of());
        System.out.println("✓ Table '" + cmd.tableName + "' created with columns: " + cmd.columns);
    }

    private static void handleInsert(Parser.Command cmd) 
    {
        Table table = getTable(cmd.tableName);
        if(table == null) return;
        table.insert(cmd.values);
    }

    private static void handleSelect(Parser.Command cmd) 
    {
        Table table = getTable(cmd.tableName);
        if(table == null) return;
        List<Row> results = table.select(cmd.whereColumn, cmd.whereValue);
        table.printTable(results);
    }

    private static void handleDelete(Parser.Command cmd) 
    {
        Table table = getTable(cmd.tableName);
        if(table == null) return;
        int deleted = table.delete(cmd.whereColumn, cmd.whereValue);
        System.out.println("✓ " + deleted + " row(s) deleted.");
    }

    private static void handleDrop(Parser.Command cmd) 
    {
        if(!tables.containsKey(cmd.tableName)) 
        {
            System.out.println("Error: table '" + cmd.tableName + "' does not exist.");
            return;
        }
        tables.remove(cmd.tableName);
        Storage.drop(cmd.tableName);
        System.out.println("✓ Table '" + cmd.tableName + "' dropped.");
    }

    private static void handleIndex(Parser.Command cmd) 
    {
        Table table = getTable(cmd.tableName);
        if(table == null) return;
        table.createIndex(cmd.whereColumn);
    }

    private static void handleDesc(Parser.Command cmd) 
    {
        Table table = getTable(cmd.tableName);
        if(table == null) return;
        table.printInfo();
    }

    private static void listTables() 
    {
        if(tables.isEmpty()) 
        {
            System.out.println("No tables found.");
            return;
        }
        System.out.println("Tables:");
        for (String name : tables.keySet()) 
        {
            System.out.println("  - " + name + " (" + tables.get(name).rowCount() + " rows)");
        }
    }

    private static Table getTable(String name) 
    {
        if(!tables.containsKey(name)) 
        {
            System.out.println("Error: table '" + name + "' does not exist.");
            return null;
        }
        return tables.get(name);
    }

    private static void printHelp() 
    {
        System.out.println("\n📖 MiniDB Commands:");
        System.out.println("  CREATE TABLE name (col1, col2, col3)     — create a new table");
        System.out.println("  INSERT INTO name VALUES (v1, v2, v3)     — insert a row");
        System.out.println("  SELECT * FROM name                        — select all rows");
        System.out.println("  SELECT * FROM name WHERE col = val        — select with filter");
        System.out.println("  DELETE FROM name WHERE col = val          — delete matching rows");
        System.out.println("  DROP TABLE name                           — delete a table");
        System.out.println("  CREATE INDEX ON name (col)                — create index on column");
        System.out.println("  DESC name                                 — show table info");
        System.out.println("  TABLES                                    — list all tables");
        System.out.println("  HELP                                      — show this message");
        System.out.println("  EXIT                                      — quit MiniDB\n");
    }
}