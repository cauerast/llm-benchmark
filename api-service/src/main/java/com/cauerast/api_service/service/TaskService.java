package com.cauerast.api_service.service;

import com.cauerast.api_service.domain.Task;
import com.cauerast.api_service.dto.TaskRequest;
import com.cauerast.api_service.dto.TaskResponse;
import com.cauerast.api_service.exception.NotFoundException;
import com.cauerast.api_service.repository.TaskRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TaskService {

  private final TaskRepository repo;

  public TaskService(TaskRepository repo) {
    this.repo = repo;
  }

  @Transactional
  public TaskResponse create(TaskRequest req) {
    Task task = repo.save(new Task(req.category(), req.prompt(), req.criteria(), req.evaluationType()));
    return TaskResponse.from(task);
  }

  @Transactional(readOnly = true)
  public TaskResponse find(UUID id) {
    return TaskResponse.from(getOrThrow(id));
  }

  @Transactional(readOnly = true)
  public Page<TaskResponse> list(String category, Pageable pageable) {
    Page<Task> page = (category == null || category.isBlank())
            ? repo.findAll(pageable)
            : repo.findByCategoryIgnoreCase(category, pageable);
    return page.map(TaskResponse::from);
  }

  @Transactional
  public TaskResponse update(UUID id, TaskRequest req) {
    Task task = getOrThrow(id);
    task.update(req.category(), req.prompt(), req.criteria(), req.evaluationType());
    return TaskResponse.from(task);
  }

  @Transactional
  public void delete(UUID id) {
    Task task = getOrThrow(id);
    repo.delete(task);
    repo.flush(); // forces the SQL now, so an integrity error shows up here
  }

  private Task getOrThrow(UUID id) {
    return repo.findById(id)
            .orElseThrow(() -> new NotFoundException("Task not found: " + id));
  }
}