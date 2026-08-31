package data;
import database.DatabaseResultSet;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData; // cấu trúc ResultSet-> thông tin mô tả cột ko phải data
import java.util.Map;
import java.util.HashMap;
//lưu và quản lý data trong ram lấy từ sql
public class ResultSetImpl implements DatabaseResultSet{
    private int indexData;
    private Map<String, Object> data[];
    private Object[][] values;
    public ResultSetImpl(final ResultSet rs) throws Exception{
        this.indexData = -1;
        try{
            rs.last(); // đưa con trỏ vào row cuối
            final int nRow = rs.getRow(); // lấy tt của hàng con trỏ đang trỏ
            rs.beforeFirst(); // đưa con trỏ về trước dòng đầu 
            final ResultSetMetaData rsmd = rs.getMetaData();
            final int nColumn = rsmd.getColumnCount();


            this.data = new HashMap[nRow]; // các pt trỏ đến null
            for(int i = 0; i < this.data.length; i++){
                this.data[i] = new HashMap<>(); // các pt trỏ đến object HashMap
            }


            this.values = new Object[nRow][nColumn];
            int index = 0;
           // id | Username | Email
           // 1  | goku     | a@gmail.com
            while(rs.next()){ // duyệt hàng
                for(int j = 1; j <= nColumn; j++){ //duyệt cột
                    //rs là gom nhiều cột của nhiều bảng
                    final String tableName = rsmd.getTableName(j); // tên bảng chứa cột j
                    final String columnName = rsmd.getColumnName(j);// tên cột thứ j
                    final Object columnValue = rs.getObject(j); // lấy giá trị cột thứ j
                    this.data[index].put(columnName.toLowerCase(), columnValue);
                    this.data[index].put(tableName.toLowerCase() + "." + columnName.toLowerCase(), columnValue);

                    this.values[index][j-1] = columnValue;
                }
                index++;
            }
        }catch(Exception e){
            throw e;
        }finally{
            if(rs != null){
                rs.close();
            }
        }
    }

    @Override
    public String getString(final String column) throws Exception{
        if(this.data == null) throw new Exception("No data available");
        if(this.indexData == -1) throw  new Exception("Results need to be prepared in advance");

        return String.valueOf(this.data[this.indexData].get(column.toLowerCase())); // chuyển thành string
    }
    @Override
    public boolean first() throws Exception{
        if (this.data == null) {
            throw new Exception("No data available");
        }
        if (this.data.length == 0) {
           return false;
        }

       this.indexData = 0;
       return true;
    }
    @Override
    public void dispose(){
        for(Map map : this.data){
            map.clear();
            map = null;
        }
        this.data = null;

        for(Object[] array : this.values){
            Object[] obj = array;
            for(Object o : array){
                o = null;
            }
            obj = null;
        }
        this.values = null;
    }
}
