package dao;

import java.sql.Connection;
import java.sql.DatabaseMetaData;

public class TestDB {
    public static void main(String[] args) {
        System.out.println("Testing connection to database...");
        try (Connection conn = DBContext.getConnection()) {
            if (conn != null) {
                DatabaseMetaData dm = (DatabaseMetaData) conn.getMetaData();
                System.out.println("SUCCESS: Connected to database '" + conn.getCatalog() + "'");
                System.out.println("Driver name: " + dm.getDriverName());
                System.out.println("Driver version: " + dm.getDriverVersion());
                System.out.println("Product name: " + dm.getDatabaseProductName());
                System.out.println("Product version: " + dm.getDatabaseProductVersion());
            } else {
                System.out.println("FAILURE: Failed to make connection!");
            }
        } catch (Exception e) {
            System.out.println("EXCEPTION: Connection failed!");
            e.printStackTrace();
        }
    }
}
