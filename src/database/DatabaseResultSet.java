package database;

public interface DatabaseResultSet {
    //xóa data da lưu trogn ram
    void dispose();
    String getString(final String p0) throws Exception;
    //ktra xem có dòng dau tien ko
    boolean first() throws Exception;
}
