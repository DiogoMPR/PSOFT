package pt.psoft.g1.psoftg1.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
// import org.springframework.stereotype.Component;

@Data
//@Component
@ConfigurationProperties(prefix = "persistence")
public class PersistenceConfigProperties {
    
    private String type = "h2"; // default to current setup
    private CacheConfig cache = new CacheConfig();
    private SqlConfig sql = new SqlConfig();
    private RedisConfig redis = new RedisConfig();
    
    @Data
    public static class CacheConfig {
        private int ttl = 3600; // seconds
        private int maxSize = 1000;
    }
    
    @Data
    public static class SqlConfig {
        private boolean showQueries = false;
        private String ddlAuto = "update";
    }
    
    @Data
    public static class RedisConfig {
        private String host = "localhost";
        private int port = 6379;
        private int database = 0;
    }
    
    // Helper methods
    public boolean isH2Mode() {
        return "h2".equalsIgnoreCase(type);
    }
    
    public boolean isSqlMode() {
        return "sql".equalsIgnoreCase(type);
    }
    
    public boolean isRedisMode() {
        return "redis".equalsIgnoreCase(type);
    }
    
    public boolean isRedisSqlMode() {
        return "redis_sql".equalsIgnoreCase(type);
    }
    
    public boolean isRedisH2Mode() {
        return "redis_h2".equalsIgnoreCase(type);
    }
    
    public boolean isMongoMode() {
        return "mongodb".equalsIgnoreCase(type);
    }
    
    public boolean isRedisMongoMode() {
        return "redis_mongodb".equalsIgnoreCase(type);
    }
    
    public boolean usesRedis() {
        return type.toLowerCase().contains("redis");
    }
    
    public boolean usesSql() {
        return type.toLowerCase().contains("sql") || type.toLowerCase().contains("h2");
    }
    
    public boolean usesMongo() {
        return type.toLowerCase().contains("mongodb");
    }
    
    public boolean isHybridMode() {
        return type.toLowerCase().contains("_");
    }
}