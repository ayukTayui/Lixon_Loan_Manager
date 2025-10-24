package com.ledger.database;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {
    private static final String CONFIG_FILE = "/database.properties";
    
    private final String url;
    private final String username;
    private final String password;
    private final String driver;
    
    public DatabaseConfig() {
        Properties props = new Properties();
        
        try (InputStream input = getClass().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new RuntimeException("Unable to find " + CONFIG_FILE);
            }
            
            props.load(input);
            
            this.url = props.getProperty("db.url");
            this.username = props.getProperty("db.username");
            this.password = props.getProperty("db.password");
            this.driver = props.getProperty("db.driver", "org.sqlite.JDBC");
            
        } catch (IOException e) {
            throw new RuntimeException("Error loading database configuration", e);
        }
    }
    
    public String getUrl() {
        return url;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public String getDriver() {
        return driver;
    }
}
