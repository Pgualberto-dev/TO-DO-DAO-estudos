package service;

import dao.TaskDao;
import model.Task;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


public class TaskService {

    private final TaskDao taskDao;

    public TaskService(TaskDao taskDao) {
        this.taskDao = Objects.requireNonNull(taskDao, "TaskDao cannot be null");
    }

    public Task createTask(String title, String description, LocalDate dueDate) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        if(dueDate == null || dueDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Due date cannot be null or in the past");
        }
       return taskDao.insert(new Task(title, description, dueDate)) ;
    }

    public boolean updateTask(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null");
        }
        if (task.getId() <= 0) {
            throw new IllegalArgumentException("Task ID must be greater than zero");
        }
        if (task.getTitle() == null || task.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        if(task.getDueDate() == null || task.getDueDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Due date cannot be null or in the past");
        }
        if ((task.getStatus() == null)){
            throw new IllegalArgumentException("Status cannot be null");
        }

       return taskDao.update(task);
    }

    public boolean deleteTask(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Task ID must be greater than zero");
        }
        return taskDao.deleteById(id);
    }

    public Optional<Task> findTaskById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Task ID must be greater than zero");
        }
        return taskDao.findById(id);
    }

    public List<Task> findByDueDate(LocalDate dueDate) {
        if (dueDate == null) {
            throw new IllegalArgumentException("Due date cannot be null");
        }
        return taskDao.findByDueDate(dueDate);
    }

    public List<Task> findByTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        return taskDao.findByTitle(title);
    }

    public List<Task> findAllTasks() {
        return taskDao.findAll();
    }

}
