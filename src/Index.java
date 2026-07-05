import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Index {
    private String columnName;
    private Map<String, List<Integer>> indexMap; //value -> list of row positions

    public Index(String columnName) 
    {
        this.columnName = columnName;
        this.indexMap = new HashMap<>();
    }

    public String getColumnName() 
    {
        return columnName;
    }

    //add a row position to the index for a given value
    public void add(String value, int rowPosition) 
    {
        indexMap.computeIfAbsent(value, k -> new ArrayList<>()).add(rowPosition);
    }

    //get all row positions for a given value
    public List<Integer> get(String value) 
    {
        return indexMap.getOrDefault(value, new ArrayList<>());
    }

    //remove a row position from the index
    public void remove(String value, int rowPosition) 
    {
        List<Integer> positions = indexMap.get(value);
        if(positions != null) 
        {
            positions.remove(Integer.valueOf(rowPosition));
            if(positions.isEmpty()) 
            {
                indexMap.remove(value);
            }
        }
    }

    //rebuild index from scratch given a list of rows
    public void rebuild(List<Row> rows) 
    {
        indexMap.clear();
        for(int i = 0; i < rows.size(); i++) 
        {
            String value = rows.get(i).get(columnName);
            if(value != null) 
            {
                add(value, i);
            }
        }
    }

    public boolean hasValue(String value) 
    {
        return indexMap.containsKey(value);
    }

    @Override
    public String toString() 
    {
        return "Index on column: " + columnName + " | Entries: " + indexMap.size();
    }
}