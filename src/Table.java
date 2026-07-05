import java.util.ArrayList;
import java.util.List;

public class Table {
    private String name;
    private List<String> columns;
    private List<Row> rows;
    private Index index;

    public Table(String name, List<String> columns) 
    {
        this.name = name;
        this.columns = columns;
        this.rows = new ArrayList<>();
        this.index = null;

        //load existing data from disk if available
        List<Row> loaded = Storage.load(name);
        if (!loaded.isEmpty()) 
        {
            this.rows = loaded;
        }
    }

    public String getName() 
    {
        return name;
    }

    public List<String> getColumns() 
    {
        return columns;
    }

    //create an index on a column for faster lookups
    public void createIndex(String columnName) 
    {
        if(!columns.contains(columnName)) 
        {
            System.out.println("Error: column '" + columnName + "' does not exist.");
            return;
        }
        index = new Index(columnName);
        index.rebuild(rows);
        System.out.println("✓ Index created on column: " + columnName);
    }

    //insert a new row
    public void insert(List<String> values) 
    {
        if(values.size() != columns.size()) 
        {
            System.out.println("Error: expected " + columns.size() + " values, got " + values.size());
            return;
        }

        Row row = new Row();
        for(int i = 0; i < columns.size(); i++) 
        {
            row.set(columns.get(i), values.get(i));
        }

        //update index if exists
        if(index != null) 
        {
            String indexValue = row.get(index.getColumnName());
            if (indexValue != null) 
            {
                index.add(indexValue, rows.size());
            }
        }

        rows.add(row);
        Storage.save(name, columns, rows);
        System.out.println("✓ Row inserted.");
    }

    //select rows with optional WHERE clause
    public List<Row> select(String whereColumn, String whereValue) 
    {
        List<Row> result = new ArrayList<>();

        if(whereColumn == null) 
        {
            return new ArrayList<>(rows); //return all rows
        }

        //use index if available and matches the where column
        if (index != null && index.getColumnName().equals(whereColumn)) 
        {
            List<Integer> positions = index.get(whereValue);
            for(int pos : positions) 
            {
                if(pos < rows.size()) 
                {
                    result.add(rows.get(pos));
                }
            }
            return result;
        }

        //full scan otherwise
        for(Row row : rows) 
        {
            String val = row.get(whereColumn);
            if(val != null && val.equals(whereValue)) 
            {
                result.add(row);
            }
        }

        return result;
    }

    //delete rows matching WHERE clause
    public int delete(String whereColumn, String whereValue) 
    {
        if(whereColumn == null) 
        {
            int count = rows.size();
            rows.clear();
            Storage.save(name, columns, rows);
            if(index != null)
            { 
                index.rebuild(rows);
            }
            return count;
        }

        List<Row> remaining = new ArrayList<>();
        int deleted = 0;

        for(Row row : rows) 
        {
            String val = row.get(whereColumn);
            if (val != null && val.equals(whereValue)) 
            {
                deleted++;
            } 
            else 
            {
                remaining.add(row);
            }
        }

        rows = remaining;
        Storage.save(name, columns, rows);
        if(index != null) 
        {
            index.rebuild(rows);
        }
        return deleted;
    }

    //print table contents in a formatted way
    public void printTable(List<Row> rowsToPrint) 
    {
        if(rowsToPrint.isEmpty()) 
        {
            System.out.println("(no rows found)");
            return;
        }

        //print header
        StringBuilder header = new StringBuilder("| ");
        StringBuilder divider = new StringBuilder("+-");
        for(String col : columns) 
        {
            header.append(String.format("%-15s", col)).append(" | ");
            divider.append("-".repeat(15)).append("-+-");
        }

        System.out.println(divider);
        System.out.println(header);
        System.out.println(divider);

        //print rows
        for(Row row : rowsToPrint) 
        {
            StringBuilder line = new StringBuilder("| ");
            for (String col : columns) 
            {
                String val = row.get(col) != null ? row.get(col) : "NULL";
                line.append(String.format("%-15s", val)).append(" | ");
            }
            System.out.println(line);
        }

        System.out.println(divider);
        System.out.println(rowsToPrint.size() + " row(s) returned.");
    }

    public int rowCount() 
    {
        return rows.size();
    }

    public void printInfo() 
    {
        System.out.println("Table: " + name);
        System.out.println("Columns: " + columns);
        System.out.println("Rows: " + rows.size());
        if(index != null) 
        {
            System.out.println(index);
        }
    }
}