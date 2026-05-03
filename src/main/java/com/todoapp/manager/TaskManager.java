package com.todoapp.manager;

import com.todoapp.model.Task;
import com.todoapp.storage.FileStorage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TaskManager {

    private final List<Task> tasks;
    private final FileStorage fileStorage;

    public TaskManager(FileStorage fileStorage) {
        this.fileStorage = fileStorage;
        this.tasks = new ArrayList<>(fileStorage.loadTasks());
    }

    public void addTask(Task task) {
        tasks.add(task);
        fileStorage.saveTasks(tasks);
    }

    public void updateTask(String id, Task updated) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId().equals(id)) {
                tasks.set(i, updated);
                fileStorage.saveTasks(tasks);
                return;
            }
        }
    }

    public void deleteTask(String id) {
        tasks.removeIf(t -> t.getId().equals(id));
        fileStorage.saveTasks(tasks);
    }

    public void markCompleted(String id) {
        getTaskById(id).ifPresent(task -> {
            task.setCompleted(true);
            fileStorage.saveTasks(tasks);
        });
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public List<Task> getCompletedTasks() {
        return tasks.stream()
                .filter(Task::isCompleted)
                .collect(Collectors.toList());
    }

    public List<Task> getActiveTasks() {
        return tasks.stream()
                .filter(t -> !t.isCompleted())
                .collect(Collectors.toList());
    }

    public Optional<Task> getTaskById(String id) {
        return tasks.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst();
    }

    public void saveTasks() {
        fileStorage.saveTasks(tasks);
    }
}
