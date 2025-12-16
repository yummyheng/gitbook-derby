package com.example.gitbook.test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.DatabaseMetaData;

public class CheckTableStructure {
    public static void main(String[] args) {
        // 使用Spring Boot配置的数据库连接
        String url = "jdbc:derby:/Users/hengzai/javaAIProject/debugProject/gitbook-derby/backend/gitbook-derby.db;create=true";
        String user = "app";
        String password = "app";
        
        try {
            // 加载Derby驱动
            Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
            System.out.println("Derby驱动加载成功");
        } catch (ClassNotFoundException e) {
            System.err.println("加载Derby驱动失败: " + e.getMessage());
            return;
        }
        
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            
            System.out.println("成功连接到数据库");
            
            // 获取数据库元数据
            DatabaseMetaData metaData = conn.getMetaData();
            String schema = "APP"; // Derby默认schema
            
            // 检查ARTICLE_CATEGORY表结构
            System.out.println("\n=== ARTICLE_CATEGORY表结构 ===");
            checkTableColumns(metaData, schema, "ARTICLE_CATEGORY");
            
            // 检查ARTICLE_CONTENT表结构
            System.out.println("\n=== ARTICLE_CONTENT表结构 ===");
            checkTableColumns(metaData, schema, "ARTICLE_CONTENT");
            
            // 特别检查我们修改的字段
            System.out.println("\n=== 重点字段检查 ===");
            checkSpecificColumn(metaData, schema, "ARTICLE_CATEGORY", "LABEL");
            checkSpecificColumn(metaData, schema, "ARTICLE_CONTENT", "TITLE");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void checkTableColumns(DatabaseMetaData metaData, String schema, String tableName) throws Exception {
        ResultSet rs = metaData.getColumns(null, schema, tableName, null);
        
        while (rs.next()) {
            String columnName = rs.getString("COLUMN_NAME");
            String columnType = rs.getString("TYPE_NAME");
            int columnSize = rs.getInt("COLUMN_SIZE");
            String nullable = rs.getString("IS_NULLABLE");
            String defaultValue = rs.getString("COLUMN_DEF");
            
            System.out.println("列名: " + columnName + ", 类型: " + columnType + "(" + columnSize + "), 是否可为空: " + nullable);
            if (defaultValue != null) {
                System.out.println("  默认值: " + defaultValue);
            }
        }
        rs.close();
    }
    
    private static void checkSpecificColumn(DatabaseMetaData metaData, String schema, String tableName, String columnName) throws Exception {
        ResultSet rs = metaData.getColumns(null, schema, tableName, columnName);
        
        if (rs.next()) {
            String type = rs.getString("TYPE_NAME");
            int size = rs.getInt("COLUMN_SIZE");
            System.out.println(tableName + "." + columnName + ": " + type + "(" + size + ")");
            
            // 检查是否达到我们期望的长度
            if (size >= 1000) {
                System.out.println("  ✓ 字段长度符合要求 (>= 1000字符)");
            } else {
                System.out.println("  ✗ 字段长度不足，需要至少1000字符");
            }
        } else {
            System.out.println("未找到字段: " + tableName + "." + columnName);
        }
        rs.close();
    }
}