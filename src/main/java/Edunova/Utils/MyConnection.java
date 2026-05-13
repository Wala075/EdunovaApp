package Edunova.Utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MyConnection {
    private static final String URL   = "jdbc:mysql://localhost:3306/edunova?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&zeroDateTimeBehavior=CONVERT_TO_NULL";
    private static final String LOGIN = "root";
    private static final String PWD   = "";

    private Connection cnx;
    private static MyConnection instance;

    // Constructeur privé
    private MyConnection() {
        try {
            cnx = DriverManager.getConnection(URL, LOGIN, PWD);
            System.out.println("Connexion établie !");
        } catch (SQLException e) {
            System.out.println("Erreur de connexion : " + e.getMessage());
        }
    }

    // Méthode pour obtenir l'instance unique (Singleton)
    public static MyConnection getInstance() {
        if (instance == null) {
            instance = new MyConnection();
        }
        return instance;
    }

    /** Connexion singleton partagée (pour les Services/Notes). */
    public Connection getCnx() {
        return cnx;
    }

    /**
     * Crée une connexion fraîche à chaque appel.
     * À utiliser avec try-with-resources dans les DAO/Login
     * pour éviter de fermer la connexion singleton.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, LOGIN, PWD);
    }
}
