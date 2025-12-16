package com.example.gitbook.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import org.springframework.boot.ApplicationArguments;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.DatabaseMetaData;

@Component
public class DatabaseInitializer implements ApplicationRunner {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(ApplicationArguments args) {
        try {
            System.out.println("Starting database initialization...");

            // 检查数据库是否已初始化
            if (!isDatabaseInitialized()) {
                System.out.println("Database not initialized or fields need update, recreating tables...");
                
                // 先删除现有表（如果存在），注意外键约束顺序
                try (Connection conn = dataSource.getConnection();
                     Statement stmt = conn.createStatement()) {
                    // 禁用自动提交
                    conn.setAutoCommit(false);
                    
                    // 使用Derby兼容的方式检查表是否存在并删除
                    DatabaseMetaData metaData = conn.getMetaData();
                    
                    // 先删除有外键的表
                    try (ResultSet rs1 = metaData.getTables(null, "APP", "ARTICLE_CONTENT", new String[] {"TABLE"})) {
                        if (rs1.next()) {
                            stmt.executeUpdate("DROP TABLE ARTICLE_CONTENT");
                            System.out.println("ARTICLE_CONTENT table dropped.");
                        }
                    }
                    
                    // 再删除主表
                    try (ResultSet rs2 = metaData.getTables(null, "APP", "ARTICLE_CATEGORY", new String[] {"TABLE"})) {
                        if (rs2.next()) {
                            stmt.executeUpdate("DROP TABLE ARTICLE_CATEGORY");
                            System.out.println("ARTICLE_CATEGORY table dropped.");
                        }
                    }
                    
                    // 提交事务
                    conn.commit();
                } catch (Exception e) {
                    System.out.println("Error dropping tables: " + e.getMessage());
                    e.printStackTrace();
                }
                
                // 执行建表脚本
                ScriptUtils.executeSqlScript(dataSource.getConnection(), new ClassPathResource("schema.sql"));
                System.out.println("Tables created successfully.");
                
                // 调试：检查表结构
                try (Connection conn = dataSource.getConnection()) {
                    DatabaseMetaData metaData = conn.getMetaData();
                    
                    // 检查ARTICLE_CATEGORY.label字段长度
                    try (ResultSet rs = metaData.getColumns(null, "APP", "ARTICLE_CATEGORY", "LABEL")) {
                        if (rs.next()) {
                            System.out.println("ARTICLE_CATEGORY.LABEL column details:");
                            System.out.println("  COLUMN_NAME: " + rs.getString("COLUMN_NAME"));
                            System.out.println("  TYPE_NAME: " + rs.getString("TYPE_NAME"));
                            System.out.println("  COLUMN_SIZE: " + rs.getInt("COLUMN_SIZE"));
                            int columnSize = rs.getInt("COLUMN_SIZE");
                            if (columnSize >= 1000) {
                                System.out.println("  ✓ LABEL字段长度符合要求 (>= 1000字符)");
                            } else {
                                System.out.println("  ✗ LABEL字段长度不足，需要至少1000字符");
                            }
                        } else {
                            System.out.println("ARTICLE_CATEGORY.LABEL column not found!");
                        }
                    }
                    
                    // 检查ARTICLE_CONTENT.title字段长度
                    try (ResultSet rs = metaData.getColumns(null, "APP", "ARTICLE_CONTENT", "TITLE")) {
                        if (rs.next()) {
                            System.out.println("ARTICLE_CONTENT.TITLE column details:");
                            System.out.println("  COLUMN_NAME: " + rs.getString("COLUMN_NAME"));
                            System.out.println("  TYPE_NAME: " + rs.getString("TYPE_NAME"));
                            System.out.println("  COLUMN_SIZE: " + rs.getInt("COLUMN_SIZE"));
                            int columnSize = rs.getInt("COLUMN_SIZE");
                            if (columnSize >= 1000) {
                                System.out.println("  ✓ TITLE字段长度符合要求 (>= 1000字符)");
                            } else {
                                System.out.println("  ✗ TITLE字段长度不足，需要至少1000字符");
                            }
                        } else {
                            System.out.println("ARTICLE_CONTENT.TITLE column not found!");
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Error checking table structure: " + e.getMessage());
                    e.printStackTrace();
                }
                
                // 执行数据插入脚本
                System.out.println("Inserting initial data...");
                ScriptUtils.executeSqlScript(dataSource.getConnection(), new ClassPathResource("data.sql"));
                System.out.println("Data inserted successfully.");
                System.out.println("Database initialized completely.");
            } else {
                System.out.println("Database already initialized.");
            }
        } catch (Exception e) {
            System.out.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean isDatabaseInitialized() {
        // 暂时返回false，强制重新创建表
        System.out.println("Forcing database reinitialization...");
        return false;
    }
}
