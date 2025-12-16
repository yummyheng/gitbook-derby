import java.sql.*;

public class check_derby_schema {
    public static void main(String[] args) {
        String url = "jdbc:derby:/Users/hengzai/javaAIProject/debugProject/gitbook-derby/backend/gitbook-derby.db";
        
        try {
            // 加载Derby驱动
            Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
            System.out.println("Derby driver loaded successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("Error loading Derby driver: " + e.getMessage());
            return;
        }
        
        try (Connection conn = DriverManager.getConnection(url)) {
            System.out.println("Connected to Derby database.");
            
            // Get metadata about the tables
            DatabaseMetaData metaData = conn.getMetaData();
            
            // Check ARTICLE_CATEGORY table
            System.out.println("\n=== ARTICLE_CATEGORY TABLE ===");
            checkTableColumns(metaData, "ARTICLE_CATEGORY");
            
            // Check ARTICLE_CONTENT table
            System.out.println("\n=== ARTICLE_CONTENT TABLE ===");
            checkTableColumns(metaData, "ARTICLE_CONTENT");
            
        } catch (SQLException e) {
            System.err.println("Error connecting to database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void checkTableColumns(DatabaseMetaData metaData, String tableName) throws SQLException {
        ResultSet tables = metaData.getTables(null, "APP", tableName, null);
        if (tables.next()) {
            System.out.println(tableName + " table exists in schema APP.");
            
            // Get column metadata with detailed information
            ResultSet columns = metaData.getColumns(null, "APP", tableName, null);
            while (columns.next()) {
                String columnName = columns.getString("COLUMN_NAME");
                String dataType = columns.getString("TYPE_NAME");
                int columnSize = columns.getInt("COLUMN_SIZE");
                int decimalDigits = columns.getInt("DECIMAL_DIGITS");
                String nullable = columns.getString("IS_NULLABLE");
                String defaultValue = columns.getString("COLUMN_DEF");
                
                System.out.print("Column: " + columnName + ", Type: " + dataType);
                if (columnSize > 0) {
                    System.out.print("(" + columnSize);
                    if (decimalDigits > 0) {
                        System.out.print(", " + decimalDigits);
                    }
                    System.out.print(")");
                }
                System.out.print(", Nullable: " + nullable);
                if (defaultValue != null) {
                    System.out.print(", Default: " + defaultValue);
                }
                System.out.println();
            }
            columns.close();
        } else {
            System.out.println(tableName + " table does not exist in schema APP.");
        }
        tables.close();
    }
}