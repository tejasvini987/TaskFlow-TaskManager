
package com.example.demo.repository;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Task;

@Repository
public class TaskRepository {

    private final JdbcTemplate jdbcTemplate;

    public TaskRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Map database records to Task object
    private final RowMapper<Task> rowMapper = (rs, rowNum) -> {

        Task task = new Task();

        task.setTaskId(rs.getInt("task_id"));
        task.setTitle(rs.getString("title"));
        task.setDescription(rs.getString("description"));
        task.setStatus(rs.getString("status"));
        task.setPriority(rs.getString("priority"));

        if (rs.getDate("due_date") != null) {
            task.setDueDate(
                rs.getDate("due_date").toLocalDate()
            );
        }

        if (rs.getTimestamp("created_at") != null) {
            task.setCreatedAt(
                rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return task;
    };

    // 1. Add Task
    public int addTask(Task task) {

        String sql = "INSERT INTO tasks "
                + "(title, description, status, priority, due_date) "
                + "VALUES (?, ?, ?, ?, ?)";

        return jdbcTemplate.update(sql,
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate());
    }

    // 2. Get All Tasks
    public List<Task> getAllTasks() {

        String sql = "SELECT * FROM tasks ORDER BY task_id DESC";

        return jdbcTemplate.query(sql, rowMapper);
    }

    // 3. Get Task By ID
    public Optional<Task> getTaskById(int taskId) {

        String sql = "SELECT * FROM tasks WHERE task_id = ?";

        return jdbcTemplate.query(sql, rowMapper, taskId)
                .stream()
                .findFirst();
    }

    // 4. Update Task
    public int updateTask(int taskId, Task task) {

        String sql = "UPDATE tasks SET title = ?, "
                + "description = ?, status = ?, "
                + "priority = ?, due_date = ? "
                + "WHERE task_id = ?";

        return jdbcTemplate.update(sql,
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                taskId);
    }

    // 5. Delete Task
    public int deleteTask(int taskId) {

        String sql = "DELETE FROM tasks WHERE task_id = ?";

        return jdbcTemplate.update(sql, taskId);
    }

    // 6. Search Task By Title
    public List<Task> searchTasks(String title) {

        String sql = "SELECT * FROM tasks WHERE title LIKE ?";

        return jdbcTemplate.query(
                sql, rowMapper, "%" + title + "%");
    }

    // 7. Filter By Status
    public List<Task> filterByStatus(String status) {

        String sql = "SELECT * FROM tasks WHERE status = ?";

        return jdbcTemplate.query(sql, rowMapper, status);
    }

    // 8. Filter By Priority
    public List<Task> filterByPriority(String priority) {

        String sql = "SELECT * FROM tasks WHERE priority = ?";

        return jdbcTemplate.query(sql, rowMapper, priority);
    }

    // 9. Combined Search and Filter
    public List<Task> filterTasks(
            String title, String status, String priority) {

        StringBuilder sql =
                new StringBuilder("SELECT * FROM tasks WHERE 1=1");

        List<Object> params = new ArrayList<>();

        if (title != null && !title.isBlank()) {
            sql.append(" AND title LIKE ?");
            params.add("%" + title + "%");
        }

        if (status != null && !status.isBlank()) {
            sql.append(" AND status = ?");
            params.add(status);
        }

        if (priority != null && !priority.isBlank()) {
            sql.append(" AND priority = ?");
            params.add(priority);
        }

        sql.append(" ORDER BY task_id DESC");

        return jdbcTemplate.query(
                sql.toString(), rowMapper, params.toArray());
    }
}
