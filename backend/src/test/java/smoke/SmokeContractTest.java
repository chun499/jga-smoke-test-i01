package smoke;

import java.sql.DriverManager;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import static org.junit.jupiter.api.Assertions.*;

class SmokeContractTest {
    @Test
    void serviceMarker() {
        assertEquals("SMOKE_OK", SmokeService.marker());
    }

    @Test
    void postgres17MigrationAndReadback() throws Exception {
        try (PostgreSQLContainer<?> db = new PostgreSQLContainer<>(
                DockerImageName.parse("postgres:17-alpine"))) {
            db.start();
            System.out.println("PostgreSQL container: " + db.getContainerId());
            var result = Flyway.configure()
                    .dataSource(db.getJdbcUrl(), db.getUsername(), db.getPassword())
                    .locations("classpath:db/migration")
                    .load().migrate();
            assertEquals(1, result.migrationsExecuted);
            try (var conn = DriverManager.getConnection(db.getJdbcUrl(), db.getUsername(), db.getPassword())) {
                try (var stmt = conn.prepareStatement("SELECT current_setting('server_version_num')::integer" );
                     var rows = stmt.executeQuery()) {
                    assertTrue(rows.next());
                    int version = rows.getInt(1);
                    assertTrue(version >= 170000 && version < 180000);
                    System.out.println("PostgreSQL server_version_num: " + version);
                }
                try (var stmt = conn.prepareStatement("INSERT INTO smoke_probe (id, marker) VALUES (?, ?)")) {
                    stmt.setInt(1, 1);
                    stmt.setString(2, "SMOKE_OK");
                    assertEquals(1, stmt.executeUpdate());
                }
            }
            try (var conn = DriverManager.getConnection(db.getJdbcUrl(), db.getUsername(), db.getPassword());
                 var stmt = conn.prepareStatement("SELECT id, marker FROM smoke_probe ORDER BY id");
                 var rows = stmt.executeQuery()) {
                assertTrue(rows.next());
                assertEquals(1, rows.getInt(1));
                assertEquals("SMOKE_OK", rows.getString(2));
                assertFalse(rows.next());
            }
        }
    }
}
