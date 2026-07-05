import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Storage {
    private static final String DATA_DIR = "data/";

    //save all rows of a table to a file
    public static void save(String tableName, List<String> columns, List<Row> rows) 
    {
        String filePath = DATA_DIR + tableName + ".db";
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) 
        {
            //first line is the column headers
            writer.write(String.join(",", columns));
            writer.newLine();

            //each subsequent line is a serialized row
            for(Row row : rows) 
            {
                writer.write(row.serialize());
                writer.newLine();
            }
        } catch(IOException e) 
        {
            System.out.println("Error saving table " + tableName + ": " + e.getMessage());
        }
    }

    //load a table from file — returns rows
    public static List<Row> load(String tableName) 
    {
        String filePath = DATA_DIR + tableName + ".db";
        List<Row> rows = new ArrayList<>();
        File file = new File(filePath);

        if(!file.exists()) 
        {
            return rows; //no data yet
        }

        try(BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;
            while((line = reader.readLine()) != null) {
                if(firstLine) 
                {
                    firstLine = false; //skip header line
                    continue;
                }
                if(!line.trim().isEmpty()) 
                {
                    rows.add(Row.deserialize(line));
                }
            }
        } catch(IOException e) 
        {
            System.out.println("Error loading table " + tableName + ": " + e.getMessage());
        }

        return rows;
    }

    //load column names from file header
    public static List<String> loadColumns(String tableName) 
    {
        String filePath = DATA_DIR + tableName + ".db";
        List<String> columns = new ArrayList<>();
        File file = new File(filePath);

        if(!file.exists()) 
        {
            return columns;
        }

        try(BufferedReader reader = new BufferedReader(new FileReader(filePath))) 
        {
            String firstLine = reader.readLine();
            if(firstLine != null) 
            {
                for(String col : firstLine.split(",")) 
                {
                    columns.add(col.trim());
                }
            }
        } catch(IOException e) 
        {
            System.out.println("Error loading columns for " + tableName + ": " + e.getMessage());
        }

        return columns;
    }

    //delete a table file from disk
    public static boolean drop(String tableName) 
    {
        File file = new File(DATA_DIR + tableName + ".db");
        return file.exists() && file.delete();
    }

    //list all saved tables
    public static List<String> listTables() 
    {
        List<String> tables = new ArrayList<>();
        File dir = new File(DATA_DIR);
        if(dir.exists() && dir.isDirectory()) 
        {
            for(File file : dir.listFiles()) 
            {
                if(file.getName().endsWith(".db")) 
                {
                    tables.add(file.getName().replace(".db", ""));
                }
            }
        }
        return tables;
    }
}