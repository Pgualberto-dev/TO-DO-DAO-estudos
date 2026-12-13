package service;

import dao.TaskDao;
import model.Task;
import model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    private InMemoryTaskDao taskDao;
    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskDao = new InMemoryTaskDao();
        taskService = new TaskService(taskDao);
    }

    @Test
    void createTaskShouldAssignIdAndDefaultToPending() {
        LocalDate dueDate = LocalDate.now().plusDays(1);

        Task created = taskService.createTask("Study Java", "Review JDBC", dueDate);

        assertEquals(1, created.getId());
        assertEquals("Study Java", created.getTitle());
        assertEquals(TaskStatus.PENDING, created.getStatus());
        assertEquals(Optional.of(created), taskService.findTaskById(created.getId()));
    }

    @Test
    void createTaskShouldRejectBlankTitle() {
        assertThrows(IllegalArgumentException.class,
                () -> taskService.createTask("  ", "Description", LocalDate.now().plusDays(1)));
    }

    @Test
    void createTaskShouldRejectNullOrPastDueDate() {
        assertThrows(IllegalArgumentException.class,
                () -> taskService.createTask("Task", "Description", null));
        assertThrows(IllegalArgumentException.class,
                () -> taskService.createTask("Task", "Description", LocalDate.now().minusDays(1)));
    }

    @Test
    void updateTaskShouldPersistChangedTask() {
        Task task = taskService.createTask("Old title", "Description", LocalDate.now().plusDays(2));
        task.setTitle("New title");
        task.setStatus(TaskStatus.IN_PROGRESS);

        boolean updated = taskService.updateTask(task);

        assertTrue(updated);
        Task saved = taskService.findTaskById(task.getId()).orElseThrow();
        assertEquals("New title", saved.getTitle());
        assertEquals(TaskStatus.IN_PROGRESS, saved.getStatus());
    }

    @Test
    void updateTaskShouldRejectInvalidIdTitleDateAndStatus() {
        Task invalidId = new Task(0, "Task", "Description", LocalDate.now().plusDays(1), TaskStatus.PENDING);
        Task blankTitle = new Task(1, " ", "Description", LocalDate.now().plusDays(1), TaskStatus.PENDING);
        Task pastDate = new Task(1, "Task", "Description", LocalDate.now().minusDays(1), TaskStatus.PENDING);
        Task noStatus = new Task(1, "Task", "Description", LocalDate.now().plusDays(1), null);

        assertThrows(IllegalArgumentException.class, () -> taskService.updateTask(null));
        assertThrows(IllegalArgumentException.class, () -> taskService.updateTask(invalidId));
        assertThrows(IllegalArgumentException.class, () -> taskService.updateTask(blankTitle));
        assertThrows(IllegalArgumentException.class, () -> taskService.updateTask(pastDate));
        assertThrows(IllegalArgumentException.class, () -> taskService.updateTask(noStatus));
    }

    @Test
    void deleteTaskShouldReturnTrueAndRemoveExistingTask() {
        Task created = taskService.createTask("Task", "Description", LocalDate.now().plusDays(1));

        assertTrue(taskService.deleteTask(created.getId()));
        assertTrue(taskService.findTaskById(created.getId()).isEmpty());
    }

    @Test
    void deleteTaskShouldReturnFalseForUnknownId() {
        assertFalse(taskService.deleteTask(999));
    }

    @Test
    void findMethodsShouldReturnMatchingTasks() {
        LocalDate dueDate = LocalDate.now().plusDays(3);
        Task first = taskService.createTask("Study Java", "Collections", dueDate);
        taskService.createTask("Buy groceries", "Milk", LocalDate.now().plusDays(1));

        assertEquals(List.of(first), taskService.findByTitle("Java"));
        assertEquals(List.of(first), taskService.findByDueDate(dueDate));
        assertEquals(2, taskService.findAllTasks().size());
    }

    @Test
    void findMethodsShouldRejectInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> taskService.findTaskById(0));
        assertThrows(IllegalArgumentException.class, () -> taskService.findByTitle(" "));
        assertThrows(IllegalArgumentException.class, () -> taskService.findByDueDate(null));
    }

    private static class InMemoryTaskDao implements TaskDao {
        private final Map<Integer, Task> tasks = new LinkedHashMap<>();
        private int nextId = 1;

        @Override
        public Task insert(Task task) {
            Task saved = new Task(nextId++, task.getTitle(), task.getDescription(), task.getDueDate(), task.getStatus());
            tasks.put(saved.getId(), saved);
            return saved;
        }

        @Override
        public boolean update(Task task) {
            if (!tasks.containsKey(task.getId())) {
                return false;
            }
            tasks.put(task.getId(), task);
            return true;
        }

        @Override
        public boolean deleteById(int id) {
            return tasks.remove(id) != null;
        }

        @Override
        public Optional<Task> findById(int id) {
            return Optional.ofNullable(tasks.get(id));
        }

        @Override
        public List<Task> findByTitle(String title) {
            String query = title.toLowerCase();
            return tasks.values().stream()
                    .filter(task -> task.getTitle().toLowerCase().contains(query))
                    .toList();
        }

        @Override
        public List<Task> findByDueDate(LocalDate dueDate) {
            return tasks.values().stream()
                    .filter(task -> task.getDueDate().equals(dueDate))
                    .toList();
        }

        @Override
        public List<Task> findAll() {
            List<Task> result = new ArrayList<>(tasks.values());
            result.sort(Comparator.comparing(Task::getDueDate));
            return result;
        }
    }
}
