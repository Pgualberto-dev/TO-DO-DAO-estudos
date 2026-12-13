package application;

import model.Task;
import model.TaskStatus;
import service.TaskService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleMenu {



    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void run(Scanner sc, TaskService taskService) {
        boolean exit = false;
        while (!exit) {
            System.out.println("_______________");
            System.out.println("    MY TO_DO   ");
            System.out.println("_______________");
            System.out.println("[1] - Create Task");
            System.out.println("[2] - Show Tasks");
            System.out.println("[3] - Update Task");
            System.out.println("[4] - Delete Task");
            System.out.println("[0] - Exit");
            String choice = sc.nextLine();
            try {
                switch (choice) {
                    case "1" -> createTaskComp(sc, taskService);
                    case "2" -> showTasks(sc, taskService);
                    case "3" -> updateTask(sc, taskService);
                    case "4" -> deleteTask(sc, taskService);
                    case "0" -> exit = true;
                    default -> System.out.println("Invalid choice");
                }
            } catch (DateTimeParseException | InputMismatchException | IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            }
        }

    }
    private void createTaskComp(Scanner sc, TaskService taskService) {
        System.out.println("Enter Task title: ");
        String title = sc.nextLine();
        System.out.println("Enter task description: ");
        String description = sc.nextLine();
        System.out.println("Enter task date: dd/MM/yyyy");
        LocalDate dueDate = LocalDate.parse(sc.nextLine(), fmt);
        taskService.createTask(title, description, dueDate);
    }
    private void showTasks(Scanner sc, TaskService taskService) {
        boolean exit = false;
        System.out.println("_______________________");
        System.out.println("  SELECT SEARCH METHOD ");
        System.out.println("_______________________");
        System.out.println("[1] - FIND BY ID");
        System.out.println("[2] - FIND BY TITLE");
        System.out.println("[3] - FIND BY DATE");
        System.out.println("[4] - FIND ALL TASKS");
        System.out.println("[0] - Exit");
        while (!exit) {
            int choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {

                case 1:
                    System.out.println("Enter Task ID: ");
                    int id = sc.nextInt();
                    Optional<Task> found = taskService.findTaskById(id);
                    if (found.isPresent()) {
                        System.out.println(found.get());
                    } else {
                        System.out.println("Task not found.");
                    }
                    break;
                case 2:
                    System.out.println("Enter Task title: ");
                    String title = sc.nextLine();
                    List<Task> tasksForTitle = taskService.findByTitle(title);
                    System.out.println("___________________");
                    System.out.println("List of tasks found");
                    System.out.println("___________________");
                    for (Task task : tasksForTitle) {
                        System.out.println(task);
                    }
                    break;
                case 3:
                    System.out.println("Enter task date: dd/MM/yyyy");
                    LocalDate dueDate = LocalDate.parse(sc.nextLine(), fmt);
                    List<Task> tasksForDate = taskService.findByDueDate(dueDate);
                    System.out.println("___________________");
                    System.out.println("List of tasks found");
                    System.out.println("___________________");
                    for (Task task : tasksForDate) {
                        System.out.println(task);
                    }
                    break;
                case 4:
                    List<Task> tasks = taskService.findAllTasks();
                    System.out.println("___________________");
                    System.out.println("List of tasks found");
                    System.out.println("___________________");
                    for (Task task : tasks) {
                        System.out.println(task);
                    }
                    break;
                case 0:
                    exit = true;
                    break;
                default:
                    System.out.println("Invalid choice.");
                    break;

            }
        }

    }
    private void updateTask(Scanner sc, TaskService taskService) {
        List<Task> tasks = taskService.findAllTasks();
        System.out.println("______________________");
        System.out.println("Where task for update:");
        System.out.println("______________________");
        for (Task task : tasks) {
            System.out.println(task);
        }
        System.out.println("Enter Task ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        Optional<Task> found = taskService.findTaskById(id);
        if (found.isPresent()) {
            Task task = found.get();
            System.out.println("What would you like to change?");
            System.out.println("[ 1 ] - title");
            System.out.println("[ 2 ] - description");
            System.out.println("[ 3 ] - date");
            System.out.println("[ 4 ] - status");
            int choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {
                case 1:
                    System.out.println("Enter Task new title: ");
                    task.setTitle(sc.nextLine());
                    break;
                case 2:
                    System.out.println("Enter Task new description: ");
                    task.setDescription(sc.nextLine());
                    break;
                case 3:
                    System.out.println("Enter Task new date: dd/MM/yyyy");
                    LocalDate newdueDate = LocalDate.parse(sc.nextLine(), fmt);
                    task.setDueDate(newdueDate);
                    break;
                case 4:
                    System.out.println("Enter Task new status: ");
                    System.out.println("Accepted statuses");
                    System.out.println("Pending");
                    System.out.println("In Progress");
                    System.out.println("Completed");
                    String status = sc.nextLine();
                    try {
                        task.setStatus(TaskStatus.fromDisplayName(status));
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                        return;
                    }
                    break;
                default:
                    System.out.println("Invalid choice.");
                    return;

            }
            boolean result = taskService.updateTask(task);

            if (result) {
                System.out.println("Task updated successfully.");
            } else {
                System.out.println("Task update failed.");
            }

        } else {
            System.out.println("Task not found.");
        }
    }
    private void deleteTask(Scanner sc, TaskService taskService) {
        List<Task> tasks = taskService.findAllTasks();
        System.out.println("______________________");
        System.out.println("Where task for delete:");
        System.out.println("______________________");
        for (Task task : tasks) {
            System.out.println(task);
        }
        System.out.println("Enter Task ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        boolean deleted = taskService.deleteTask(id);
        if (deleted) {
            System.out.println("Task deleted successfully.");
        } else {
            System.out.println("Task delete failed.");
        }
    }
}
