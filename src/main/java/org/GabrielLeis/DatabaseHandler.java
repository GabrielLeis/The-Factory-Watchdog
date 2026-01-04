package org.GabrielLeis;

import java.sql.*;

public class DatabaseHandler {
    private static final String DB_URL = System.getenv("DB_URL");
    private static final String USER = System.getenv("USER");
    private static final String PASS = System.getenv("PASS");

    //Método para inicializar la base de datos.
    public void initDB(){
        try(Connection conn = DriverManager.getConnection(DB_URL,USER,PASS);
            Statement stmt = conn.createStatement()) {

            //Creamos tabla SQL si no existe
            String sql = "CREATE TABLE IF NOT EXISTS production_logs (id INT AUTO_INCREMENT PRIMARY KEY, machine_id VARCHAR(50), " +
                    "temp DOUBLE, status VARCHAR(20))";
            stmt.executeUpdate(sql);
            System.out.println("Base de datos conectada y lista creada");

        } catch (SQLException e){
            e.printStackTrace();
        }
    }
    //Método para insertar reporte en la base de datos.
    public void insertReport(MachineReport report){
        String sql = "INSERT INTO production_logs (machine_id, temp, status) VALUES (?,?,?)";

        try(Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, report.getMachineId());
            pstmt.setDouble(2, report.getTemperature());
            pstmt.setString(3, report.getStatus());

            pstmt.executeUpdate();
            System.out.println("Insertado en DB: " + report);
        } catch (SQLException e){
            e.printStackTrace();
        }
    }
}
