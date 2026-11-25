package com.fisiofino.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Properties;
import java.sql.Connection;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/**** AQUESTA CLASSE DEFINEIX LA CONNEXIÓ I EL DATASOURCE */

public class Connexio {

    /**************
     * S'HA D'IMPLEMENTAR TOT INCLOSES LES FUNCIONS
     * DEFINIDES A SOTA
     ********************/
    private static HikariDataSource dataSource;
    /**
     * Inicia el pool de connexions amb el fitxer de configuració EXTERN (fora del jar).
     *
     * @param connPropertiesPath ruta del fitxer conn.properties (absoluta o relativa al directori de
     *                           treball). Conté DB_URL, DB_USER, DB_PASSWORD i DB_MAX_POOL; com que
     *                           inclou la contrasenya, no s'ha de pujar al repositori.
     */
    public static void iniciaConnexio(String connPropertiesPath) throws IOException {
        /************* HAS DE COMPLETAR EL CODI ******************/
        Properties p = new Properties();
        try (FileInputStream input = new FileInputStream(connPropertiesPath)) {
            p.load(input);
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(p.getProperty("DB_URL"));
        config.setUsername(p.getProperty("DB_USER"));
        config.setPassword(p.getProperty("DB_PASSWORD"));
        config.setMaximumPoolSize(Integer.parseInt(p.getProperty("DB_MAX_POOL")));

        dataSource = new HikariDataSource(config);
    }

    public static void tancaConnexio() {
        /************* HAS DE COMPLETAR EL CODI ******************/
        dataSource.close();
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

}
