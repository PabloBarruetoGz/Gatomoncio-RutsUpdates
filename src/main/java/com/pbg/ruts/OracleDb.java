package com.pbg.ruts;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OracleDb {
    private static HikariDataSource ds;

    public static void init() {
        String user = getenvRequired("ORACLE_USER");
        String pass = getenvRequired("ORACLE_PASSWORD");
        String connect = getenvRequired("ORACLE_CONNECT_STRING"); // host:1521/servicio

        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl("jdbc:oracle:thin:@" + connect);
        cfg.setUsername(user);
        cfg.setPassword(pass);
        cfg.setMaximumPoolSize(5);
        cfg.setMinimumIdle(1);
        cfg.setDriverClassName("oracle.jdbc.OracleDriver");

        ds = new HikariDataSource(cfg);
        System.out.println("[DB] Pool Oracle listo");
    }

    public static List<String> queryRuts(String patternUpperOrNull, int limit) throws SQLException {
        String sql =
                "SELECT RUT FROM USUARIOS " +
                        "WHERE (? IS NULL OR RUT LIKE ? OR UPPER(NOMBRE) LIKE ?) " +
                        "AND ROWNUM <= ?";

        List<String> out = new ArrayList<>();
        try (Connection c = ds.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (patternUpperOrNull == null || patternUpperOrNull.isBlank()) {
                ps.setNull(1, Types.VARCHAR);
                ps.setNull(2, Types.VARCHAR);
                ps.setNull(3, Types.VARCHAR);
            } else {
                String p = "%" + patternUpperOrNull + "%";
                ps.setString(1, patternUpperOrNull);
                ps.setString(2, p);
                ps.setString(3, p);
            }
            ps.setInt(4, limit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(rs.getString("RUT"));
                }
            }
        }
        return out;
    }

    private static String getenvRequired(String k) {
        String v = System.getenv(k);
        if (v == null || v.isBlank()) {
            throw new IllegalStateException("Falta variable de entorno: " + k);
        }
        return v;
    }
}
