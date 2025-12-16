package com.example.gitbook;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.DatabaseMetaData;

public class DerbyAutoIncrementTest {
    public static void main(String[] args) {
        try {
            // 连接到Derby数据库
            String url = "jdbc:derby:/Users/hengzai/javaAIProject/debugProject/gitbook-derby/backend/gitbook-derby-test.db;create=true";
            Connection conn = DriverManager.getConnection(url);
            System.out.println("Connected to Derby database successfully.");
            
            // 先删除旧表
            Statement stmt = conn.createStatement();
            try {
                stmt.executeUpdate("DROP TABLE ARTICLE_CONTENT");
                stmt.executeUpdate("DROP TABLE ARTICLE_CATEGORY");
                System.out.println("Dropped existing tables.");
            } catch (Exception e) {
                System.out.println("No existing tables to drop or error dropping tables: " + e.getMessage());
            }
            
            // 创建测试表，使用IDENTITY列
            stmt.executeUpdate("CREATE TABLE ARTICLE_CATEGORY (id BIGINT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1), label VARCHAR(255) NOT NULL, parent_id BIGINT DEFAULT 0, level INTEGER DEFAULT 1, sort INTEGER DEFAULT 0, create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY (id))");
            
            stmt.executeUpdate("CREATE TABLE ARTICLE_CONTENT (id BIGINT NOT NULL GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1), title VARCHAR(255) NOT NULL, content CLOB, category_id BIGINT, create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY (id), CONSTRAINT fk_article_category FOREIGN KEY (category_id) REFERENCES ARTICLE_CATEGORY(id))");
            System.out.println("Created tables successfully.");
            
            // 插入测试数据到ARTICLE_CATEGORY
            String insertCategorySql = "INSERT INTO ARTICLE_CATEGORY (label, parent_id, level, sort) VALUES (?, ?, ?, ?)";
            PreparedStatement categoryStmt = conn.prepareStatement(insertCategorySql, Statement.RETURN_GENERATED_KEYS);
            categoryStmt.setString(1, "测试分类");
            categoryStmt.setLong(2, 0);
            categoryStmt.setInt(3, 1);
            categoryStmt.setInt(4, 0);
            int categoryRows = categoryStmt.executeUpdate();
            System.out.println("Inserted " + categoryRows + " row into ARTICLE_CATEGORY.");
            
            // 获取自动生成的分类ID
            long categoryId = 0;
            try (ResultSet generatedKeys = categoryStmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    categoryId = generatedKeys.getLong(1);
                    System.out.println("Generated category ID: " + categoryId);
                }
            }
            
            // 测试插入数据到ARTICLE_CONTENT
            String insertSql = "INSERT INTO ARTICLE_CONTENT (title, content, category_id) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, "测试文章");
            pstmt.setString(2, "# 测试内容\n这是一篇测试文章");
            pstmt.setLong(3, categoryId);
            
            System.out.println("Executing insert statement...");
            int rows = pstmt.executeUpdate();
            System.out.println("Inserted " + rows + " row into ARTICLE_CONTENT.");
            
            // 获取自动生成的ID
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    long id = generatedKeys.getLong(1);
                    System.out.println("Generated ID: " + id);
                }
            }
            
            // 检查表结构
            DatabaseMetaData metaData = conn.getMetaData();
            try (ResultSet rs = metaData.getColumns(null, null, "ARTICLE_CONTENT", "ID")) {
                if (rs.next()) {
                    System.out.println("ARTICLE_CONTENT.ID column details:");
                    System.out.println("  COLUMN_NAME: " + rs.getString("COLUMN_NAME"));
                    System.out.println("  DATA_TYPE: " + rs.getInt("DATA_TYPE"));
                    System.out.println("  COLUMN_DEF: " + rs.getString("COLUMN_DEF"));
                    System.out.println("  IS_AUTOINCREMENT: " + rs.getString("IS_AUTOINCREMENT"));
                }
            }
            
            // 关闭连接
            pstmt.close();
            categoryStmt.close();
            stmt.close();
            conn.close();
            System.out.println("Test completed successfully.");
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}