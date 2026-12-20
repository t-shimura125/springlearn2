package com.example.todolist.form;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.example.todolist.common.Utils;
import com.example.todolist.entity.Task;
import com.example.todolist.entity.Todo;

import lombok.Data;

@Data
public class TodoData {
    private Integer id;

    @NotBlank
    private String title;

    @NotNull
    private Integer importance;

    @Min(value = 0)
    private Integer urgency;

    private String deadline;
    private String done;

    @Valid
    private List<TaskData> taskList;

    /**
     * 入力データから{@link Todo}エンティティを生成して返す。
     * <p>
     * 変換内容は以下のとおり。
     * <ul>
     *   <li>id・件名・重要度・緊急度・完了フラグはそのまま設定する</li>
     *   <li>期限はyyyy-MM-dd形式として{@link LocalDate}に変換し、
     *       解釈できない場合は{@code null}を設定する</li>
     *   <li>{@code taskList}の各要素を{@link Task}に変換し、
     *       {@link Todo#addTask(Task)}で相互参照を設定したうえで追加する。
     *       {@code taskList}が{@code null}の場合はタスクを追加しない</li>
     * </ul>
     *
     * @return 入力データの内容を反映した{@link Todo}エンティティ
     */
    public Todo toEntity() {
        Todo todo = new Todo();

        // ToDo部分
        todo.setId(id);
        todo.setTitle(title);
        todo.setImportance(importance);
        todo.setUrgency(urgency);
        todo.setDone(done);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        try {
            todo.setDeadline(LocalDate.parse(deadline, formatter));
        } catch (DateTimeParseException e) {
            todo.setDeadline(null);
        }

        // Task部分
        LocalDate date;
        Task task;
        if (taskList != null) {
            for (TaskData taskData : taskList) {
                date = Utils.str2dateOrNull(taskData.getDeadline());
                task = new Task(
                        taskData.getId(), null, taskData.getTitle(), date, taskData.getDone());
                todo.addTask(task);
            }
        }

        return todo;
    }
}
