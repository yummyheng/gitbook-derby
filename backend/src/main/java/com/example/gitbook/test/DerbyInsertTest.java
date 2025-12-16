package com.example.gitbook.test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

/**
 * 测试Derby数据库插入操作
 */
public class DerbyInsertTest {
    public static void main(String[] args) {
        String url = "jdbc:derby:/Users/hengzai/javaAIProject/debugProject/gitbook-derby/backend/gitbook-derby.db;create=true";
        String username = "app";
        String password = "app";
        
        try {
            // 加载驱动
            Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
            
            // 获取连接
            try (Connection conn = DriverManager.getConnection(url, username, password)) {
                System.out.println("Successfully connected to Derby database");
                
                // 直接执行MyBatis Plus生成的SQL语句
                String sql = "INSERT INTO ARTICLE_CONTENT (title, content, category_id, create_time, update_time) VALUES (?, ?, ?, ?, ?)";
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    // 设置参数
                    pstmt.setString(1, "测试文章");
                    pstmt.setString(2, "# 测试内容\n这是一篇测试文章");
                    pstmt.setLong(3, 1);
                    
                    Date now = new Date();
                    Timestamp timestamp = new Timestamp(now.getTime());
                    pstmt.setTimestamp(4, timestamp);
                    pstmt.setTimestamp(5, timestamp);
                    
                    System.out.println("Executing SQL: " + sql);
                    System.out.println("Parameters: 测试文章, # 测试内容\n这是一篇测试文章, 1, " + timestamp + ", " + timestamp);
                    
                    // 执行插入
                    int rowsAffected = pstmt.executeUpdate();
                    System.out.println("Rows affected: " + rowsAffected);
                    
                    // 获取生成的ID
                    try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            long generatedId = generatedKeys.getLong(1);
                            System.out.println("Generated ID: " + generatedId);
                        } else {
                            System.out.println("Failed to get generated ID");
                        }
                    }
                    
                } catch (SQLException e) {
                    System.out.println("Error executing prepared statement: " + e.getMessage());
                    e.printStackTrace();
                }
                
                // 调试：检查表结构
                try (ResultSet rs = conn.getMetaData().getColumns(null, "APP", "ARTICLE_CONTENT", "ID")) {
                    if (rs.next()) {
                        System.out.println("\nARTICLE_CONTENT.ID column details:");
                        System.out.println("  COLUMN_NAME: " + rs.getString("COLUMN_NAME"));
                        System.out.println("  DATA_TYPE: " + rs.getInt("DATA_TYPE"));
                        System.out.println("  COLUMN_DEF: " + rs.getString("COLUMN_DEF"));
                        System.out.println("  IS_AUTOINCREMENT: " + rs.getString("IS_AUTOINCREMENT"));
                        System.out.println("  IS_NULLABLE: " + rs.getString("IS_NULLABLE"));
                    } else {
                        System.out.println("\nARTICLE_CONTENT.ID column not found!");
                    }
                } catch (SQLException e) {
                    System.out.println("\nError checking table structure: " + e.getMessage());
                    e.printStackTrace();
                }
                
            } catch (SQLException e) {
                System.out.println("Error connecting to database: " + e.getMessage());
                e.printStackTrace();
            }
            
        } catch (ClassNotFoundException e) {
            System.out.println("Derby driver not found: " + e.getMessage());
            e.printStackTrace();
        }
    }
}