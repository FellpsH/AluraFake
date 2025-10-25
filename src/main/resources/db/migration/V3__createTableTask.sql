-- Tabela para Tasks (Single Table Inheritance)
CREATE TABLE task (
    id BIGINT(20) NOT NULL AUTO_INCREMENT,
    task_type VARCHAR(20) NOT NULL,
    statement VARCHAR(255) NOT NULL,
    task_order INT NOT NULL,
    course_id BIGINT(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT FK_Task_Course FOREIGN KEY (course_id) REFERENCES Course(id) ON DELETE CASCADE,
    CONSTRAINT UC_Task_Order UNIQUE (course_id, task_order),
    CONSTRAINT UC_Task_Statement UNIQUE (course_id, statement)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;

-- Tabela para opções de questões (Single Choice e Multiple Choice)
CREATE TABLE task_option (
    id BIGINT(20) NOT NULL AUTO_INCREMENT,
    text VARCHAR(80) NOT NULL,
    correct BOOLEAN NOT NULL DEFAULT FALSE,
    task_id BIGINT(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT FK_TaskOption_Task FOREIGN KEY (task_id) REFERENCES task(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC;