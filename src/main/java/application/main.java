package application;
import config.DatabaseConnection;
import dao.TaskDao;
import dao.jdbc.JDBCTaskDao;
import service.TaskService;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class main {
    public static void main(String[] args) {
        try (Connection connection = DatabaseConnection.getConnection();
             Scanner sc = new Scanner(System.in)) {
            TaskDao taskRepo = new JDBCTaskDao(connection);
            TaskService taskService = new TaskService(taskRepo);
            ConsoleMenu consoleMenu = new ConsoleMenu();
            consoleMenu.run(sc, taskService);
        } catch (SQLException e) {
            System.out.println("Failed to close database connection: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Application error: " + e.getMessage());
        }
    }
}
