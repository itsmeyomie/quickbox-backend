package com.quickbox.repository;

import com.quickbox.model.Task;
import com.quickbox.model.TaskStatus;
import com.quickbox.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByRider(User rider);
    List<Task> findByRiderAndStatus(User rider, TaskStatus status);
    List<Task> findByRiderAndStatusIn(User rider, List<TaskStatus> statuses);
}


