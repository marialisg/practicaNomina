package com.example.demo1.Basededatos;

import javax.swing.*;
import java.sql.*;

public class Conexion {

    // Datos de conexion
    private static final String usuario    = "marialisG";
    private static final String contrasena = "1dominos";
    private static final String db         = "dominospizza_RA5";
    private static final String server     = "localhost";
    private static final String puerto     = "1433";

    private static Connection connection = null;

    public static Connection establecerConexion() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            String cadena = "jdbc:sqlserver://" + server + ":" + puerto + ";"
                    + "databaseName="        + db + ";"
                    + "encrypt=true;"
                    + "trustServerCertificate=true";
            connection = DriverManager.getConnection(cadena, usuario, contrasena);
        } catch (Exception e) {
            System.out.println(e.toString());
            JOptionPane.showMessageDialog(null, "Error en la conexión: " + e.toString());
        }
        return connection;
    }

    public void leerDato(int i) {
    }
}
