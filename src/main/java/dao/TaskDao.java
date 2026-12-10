package dao;

import model.Task;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskDao {

    Task insert(Task task);
    boolean update(Task task);
    boolean deleteById(int id);
    Optional<Task> findById(int id);
    List<Task>findByTitle(String title);
    List<Task> findByDueDate(LocalDate dueDate);
    List<Task> findAll();
}
