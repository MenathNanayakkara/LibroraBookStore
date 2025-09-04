package com.librorabookstore.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        logger.info("Initializing database...");

        try {
            // Check if promotions table exists
            String checkTableQuery = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'promotions'";
            Integer tableCount = jdbcTemplate.queryForObject(checkTableQuery, Integer.class);

            if (tableCount == null || tableCount == 0) {
                logger.info("Promotions table does not exist. Creating it...");
                createPromotionsTable();
                insertSampleData();
            } else {
                logger.info("Promotions table already exists.");
                // Verify table structure
                verifyTableStructure();
            }

        } catch (Exception e) {
            logger.error("Error initializing database: {}", e.getMessage(), e);
            throw e;
        }

        logger.info("Database initialization completed.");
    }

    private void createPromotionsTable() {
        String createTableSql = """
            CREATE TABLE promotions (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                title VARCHAR(100) NOT NULL,
                description TEXT,
                discount_percent DECIMAL(5,2) NOT NULL,
                start_date DATE NOT NULL,
                end_date DATE NOT NULL,
                is_active BOOLEAN DEFAULT FALSE,
                target_books TEXT,
                banner_image VARCHAR(500),
                click_count BIGINT DEFAULT 0,
                conversion_rate DOUBLE DEFAULT 0.0,
                created_by VARCHAR(100) DEFAULT 'admin',
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                INDEX idx_start_date (start_date),
                INDEX idx_end_date (end_date),
                INDEX idx_is_active (is_active),
                INDEX idx_created_at (created_at)
            )
            """;

        jdbcTemplate.execute(createTableSql);
        logger.info("Promotions table created successfully.");
    }

    private void insertSampleData() {
        String insertSampleSql = """
            INSERT INTO promotions (title, description, discount_percent, start_date, end_date, is_active, target_books, banner_image, click_count, conversion_rate, created_by) VALUES
            ('Summer Reading Sale', 'Get 20% off on all fiction books this summer', 20.00, '2024-06-01', '2024-08-31', TRUE, '["fiction", "novels"]', '/placeholder.svg', 1250, 12.5, 'admin'),
            ('Back to School Special', 'Educational books at 15% discount for students', 15.00, '2024-09-01', '2024-09-30', FALSE, '["education", "textbooks"]', '/placeholder.svg', 890, 8.3, 'admin'),
            ('Holiday Classics', '25% off on classic literature for the holidays', 25.00, '2024-12-01', '2024-12-25', FALSE, '["classics", "literature"]', '/placeholder.svg', 2100, 18.7, 'admin')
            """;

        jdbcTemplate.execute(insertSampleSql);
        logger.info("Sample data inserted successfully.");
    }

    private void verifyTableStructure() {
        try {
            String countQuery = "SELECT COUNT(*) FROM promotions";
            Integer count = jdbcTemplate.queryForObject(countQuery, Integer.class);
            logger.info("Promotions table verification: {} records found.", count != null ? count : 0);
        } catch (Exception e) {
            logger.warn("Could not verify table structure: {}", e.getMessage());
        }
    }
}
