package com.cauerast.api_service.service;

import com.cauerast.api_service.domain.Task;
import com.cauerast.api_service.dto.TaskRequest;
import com.cauerast.api_service.dto.TaskResponse;
import com.cauerast.api_service.exception.NotFoundException;
import com.cauerast.api_service.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

  @Mock
  TaskRepository repo;

  @InjectMocks
  TaskService service;

  @Test
  void shouldCreateTask() {
    when(repo.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

    TaskResponse response =
            service.create(new TaskRequest("summary", "Summarize the text", "two sentences", null));

    assertThat(response.category()).isEqualTo("summary");
    assertThat(response.prompt()).isEqualTo("Summarize the text");
    verify(repo).save(any(Task.class));
  }

  @Test
  void shouldThrowWhenTaskDoesNotExist() {
    UUID id = UUID.randomUUID();
    when(repo.findById(id)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.find(id))
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining(id.toString());
  }
}