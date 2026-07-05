import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Parser {

    public static class Command 
    {
        public String type;        // CREATE, INSERT, SELECT, DELETE, DROP, INDEX, TABLES, HELP, EXIT
        public String tableName;
        public List<String> columns;
        public List<String> values;
        public String whereColumn;
        public String whereValue;

        public Command(String type) 
        {
            this.type = type;
            this.columns = new ArrayList<>();
            this.values = new ArrayList<>();
        }
    }

    public static Command parse(String input) 
    {
        input = input.trim();
        String upper = input.toUpperCase();

        //EXIT
        if(upper.equals("EXIT") || upper.equals("QUIT")) 
        {
            return new Command("EXIT");
        }

        //HELP
        if(upper.equals("HELP")) 
        {
            return new Command("HELP");
        }

        //TABLES — list all tables
        if(upper.equals("TABLES")) 
        {
            return new Command("TABLES");
        }

        //CREATE TABLE tableName (col1, col2, col3)
        if(upper.startsWith("CREATE TABLE")) 
        {
            return parseCreate(input);
        }

        //INSERT INTO tableName VALUES (val1, val2, val3)
        if(upper.startsWith("INSERT INTO")) 
        {
            return parseInsert(input);
        }

        //SELECT * FROM tableName [WHERE col = val]
        if(upper.startsWith("SELECT")) 
        {
            return parseSelect(input);
        }

        //DELETE FROM tableName [WHERE col = val]
        if(upper.startsWith("DELETE FROM")) 
        {
            return parseDelete(input);
        }

        //DROP TABLE tableName
        if(upper.startsWith("DROP TABLE")) 
        {
            Command cmd = new Command("DROP");
            cmd.tableName = input.split("\\s+")[2];
            return cmd;
        }

        //CREATE INDEX ON tableName (columnName)
        if(upper.startsWith("CREATE INDEX")) 
        {
            return parseCreateIndex(input);
        }

        //DESC tableName — show table info
        if(upper.startsWith("DESC")) 
        {
            Command cmd = new Command("DESC");
            cmd.tableName = input.split("\\s+")[1];
            return cmd;
        }

        Command unknown = new Command("UNKNOWN");
        return unknown;
    }

    private static Command parseCreate(String input) 
    {
        Command cmd = new Command("CREATE");
        try {
            //CREATE TABLE users (id, name, age)
            String afterTable = input.substring("CREATE TABLE".length()).trim();
            int parenOpen = afterTable.indexOf("(");
            int parenClose = afterTable.indexOf(")");
            cmd.tableName = afterTable.substring(0, parenOpen).trim();
            String colStr = afterTable.substring(parenOpen + 1, parenClose);
            for(String col : colStr.split(",")) 
            {
                cmd.columns.add(col.trim());
            }
        } catch (Exception e) 
        {
            System.out.println("Parse error in CREATE TABLE. Format: CREATE TABLE name (col1, col2)");
        }
        return cmd;
    }

    private static Command parseInsert(String input) 
    {
        Command cmd = new Command("INSERT");
        try {
            //INSERT INTO users VALUES (1, Layi, 22)
            String afterInto = input.substring("INSERT INTO".length()).trim();
            int valuesIdx = afterInto.toUpperCase().indexOf("VALUES");
            cmd.tableName = afterInto.substring(0, valuesIdx).trim();
            String valStr = afterInto.substring(valuesIdx + "VALUES".length()).trim();
            int parenOpen = valStr.indexOf("(");
            int parenClose = valStr.lastIndexOf(")");
            valStr = valStr.substring(parenOpen + 1, parenClose);
            for (String val : valStr.split(",")) 
            {
                cmd.values.add(val.trim());
            }
        } catch (Exception e) 
        {
            System.out.println("Parse error in INSERT. Format: INSERT INTO name VALUES (v1, v2)");
        }
        return cmd;
    }

    private static Command parseSelect(String input) {
        Command cmd = new Command("SELECT");
        try {
            //SELECT * FROM users [WHERE col = val]
            String upper = input.toUpperCase();
            int fromIdx = upper.indexOf("FROM");
            String afterFrom = input.substring(fromIdx + "FROM".length()).trim();

            int whereIdx = upper.indexOf("WHERE");
            if(whereIdx != -1) 
            {
                cmd.tableName = input.substring(fromIdx + "FROM".length(), whereIdx).trim();
                String whereClause = input.substring(whereIdx + "WHERE".length()).trim();
                String[] parts = whereClause.split("=", 2);
                cmd.whereColumn = parts[0].trim();
                cmd.whereValue = parts[1].trim();
            } 
            else 
            {
                cmd.tableName = afterFrom.trim();
            }
        } catch (Exception e) {
            System.out.println("Parse error in SELECT. Format: SELECT * FROM name [WHERE col = val]");
        }
        return cmd;
    }

    private static Command parseDelete(String input) 
    {
        Command cmd = new Command("DELETE");
        try {
            //DELETE FROM users [WHERE col = val]
            String upper = input.toUpperCase();
            String afterFrom = input.substring("DELETE FROM".length()).trim();
            int whereIdx = upper.indexOf("WHERE");
            if(whereIdx != -1) 
            {
                cmd.tableName = input.substring("DELETE FROM".length(), whereIdx).trim();
                String whereClause = input.substring(whereIdx + "WHERE".length()).trim();
                String[] parts = whereClause.split("=", 2);
                cmd.whereColumn = parts[0].trim();
                cmd.whereValue = parts[1].trim();
            } 
            else 
            {
                cmd.tableName = afterFrom.trim();
            }
        } catch (Exception e) 
        {
            System.out.println("Parse error in DELETE. Format: DELETE FROM name [WHERE col = val]");
        }
        return cmd;
    }

    private static Command parseCreateIndex(String input) 
    {
        Command cmd = new Command("INDEX");
        try {
            //CREATE INDEX ON users (id)
            String upper = input.toUpperCase();
            int onIdx = upper.indexOf(" ON ");
            String afterOn = input.substring(onIdx + 4).trim();
            int parenOpen = afterOn.indexOf("(");
            int parenClose = afterOn.indexOf(")");
            cmd.tableName = afterOn.substring(0, parenOpen).trim();
            cmd.whereColumn = afterOn.substring(parenOpen + 1, parenClose).trim();
        } catch (Exception e) 
        {
            System.out.println("Parse error in CREATE INDEX. Format: CREATE INDEX ON name (column)");
        }
        return cmd;
    }
}