package dao.jdbc;

import dao.TaskDao;
import model.Task;
import model.TaskStatus;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class JDBCTaskDao implements TaskDao {

    private final Connection conn;

    public JDBCTaskDao(Connection conn) {
        this.conn = conn;
    }

    @Override
    public Task insert(Task task) {
        String sql = "INSERT INTO tasks ( title, description,due_date, status )" + " VALUES (?,?,?,?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription());
            stmt.setObject(3, task.getDueDate());
            stmt.setString(4,  task.getStatus().name());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows != 1) {
                throw new RuntimeException("Insert failed");
            }
            try (ResultSet rs = stmt.getGeneratedKeys()){
                if (rs.next()) {
                    int id = rs.getInt(1);
                    return new Task(id, task.getTitle(), task.getDescription(), task.getDueDate());
                }
                throw new RuntimeException("INSERT FAILED");
            }
        }catch (SQLException e){
            throw new RuntimeException("Insert failed", e);
        }
    }

    @Override
    public boolean update(Task task) {
        String sqlUpdate = "UPDATE tasks SET title = ?, description = ?, due_date = ?, status = ?  WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sqlUpdate)){
            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription());
            stmt.setObject(3, task.getDueDate());
            stmt.setString(4, task.getStatus().name());
            stmt.setInt(5, task.getId());
            int affectedRows = stmt.executeUpdate();
            return affectedRows == 1;
        }catch (SQLException e){
            throw new RuntimeException("Error updating task", e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            return affectedRows == 1;
        }catch (SQLException e){
            throw new RuntimeException("Error deleting task", e);
        }
    }

    @Override
    public Optional<Task> findById(int id) {
        String sql = "SELECT id, title, description, due_date, status FROM tasks WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()){
                if(rs.next()){
                    return Optional.of(mapTask(rs));
                }
            }
        }catch (SQLException e){
            throw new RuntimeException("Error finding task by ID", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Task> findByTitle(String title) {
        String sql = "SELECT id, title, description, due_date, status FROM tasks WHERE title LIKE ?";
        List<Task> tasks = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + title + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tasks.add(mapTask(rs));
                }
            }
        }catch (SQLException e) {
            throw new RuntimeException("Error finding tasks by title", e);
        }
            return tasks;
    }

    @Override
    public List<Task> findByDueDate(LocalDate dueDate) {
        String sql = "SELECT id, title, description, due_date, status FROM tasks WHERE due_date = ? ";
        List<Task> tasks = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setObject(1, dueDate);
            try (ResultSet rs = stmt.executeQuery()){
                while (rs.next()) {
                    tasks.add(mapTask(rs));
                }
            }
            return tasks;
        }catch (SQLException e){
            throw new RuntimeException("Error finding tasks by due date", e);
        }
    }

    @Override
    public List<Task> findAll() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT id, title, description, due_date, status FROM tasks ORDER BY due_date ASC";
        try (PreparedStatement stmt = conn.prepareStatement(sql)){
            try (ResultSet rs = stmt.executeQuery()){
                while (rs.next()) {
                    tasks.add(mapTask(rs));
                }
            }
            return tasks;
        }catch (SQLException e){
            throw new RuntimeException("Error finding all tasks", e);
        }
    }

    private Task mapTask(ResultSet rs) throws SQLException {
        return new Task(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getObject("due_date", LocalDate.class),
                TaskStatus.valueOf(rs.getString("status").toUpperCase(Locale.ROOT))
        );
    }
}
