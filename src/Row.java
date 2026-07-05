import java.util.LinkedHashMap;
import java.util.Map;

public class Row {
    private Map<String, String> data;

    public Row() 
    {
        this.data = new LinkedHashMap<>();
    }

    public void set(String column, String value) 
    {
        data.put(column, value);
    }

    public String get(String column) 
    {
        return data.get(column);
    }

    public Map<String, String> getData() 
    {
        return data;
    }

    public boolean has(String column) 
    {
        return data.containsKey(column);
    }

    //serialize row to a single line for file storage
    //format: col1=val1|col2=val2|col3=val3
    public String serialize() 
    {
        StringBuilder sb = new StringBuilder();
        for(Map.Entry<String, String> entry : data.entrySet()) 
        {
            sb.append(entry.getKey()).append("=").append(entry.getValue()).append("|");
        }
        return sb.toString();
    }

    //deserialize a line from file back into a Row
    public static Row deserialize(String line) 
    {
        Row row = new Row();
        String[] pairs = line.split("\\|");
        for(String pair : pairs) 
        {
            if(pair.contains("=")) 
            {
                String[] parts = pair.split("=", 2);
                row.set(parts[0], parts[1]);
            }
        }
        return row;
    }

    @Override
    public String toString() 
    {
        StringBuilder sb = new StringBuilder("| ");
        for(Map.Entry<String, String> entry : data.entrySet()) 
        {
            sb.append(entry.getValue()).append(" | ");
        }
        return sb.toString();
    }
}