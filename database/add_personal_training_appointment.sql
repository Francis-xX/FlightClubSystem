CREATE TABLE IF NOT EXISTS personal_training_appointment (
    appointment_id INT PRIMARY KEY AUTO_INCREMENT,
    member_account VARCHAR(50) NOT NULL,
    coach_account INT NOT NULL,
    appointment_date VARCHAR(20) NOT NULL,
    start_time VARCHAR(10) NOT NULL,
    end_time VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    remarks VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_pta_member FOREIGN KEY (member_account) REFERENCES member(member_account) ON DELETE CASCADE,
    CONSTRAINT fk_pta_coach FOREIGN KEY (coach_account) REFERENCES employee(employee_account) ON DELETE CASCADE
);

CREATE INDEX idx_pta_member_account ON personal_training_appointment(member_account);
CREATE INDEX idx_pta_coach_schedule ON personal_training_appointment(coach_account, appointment_date, start_time, end_time);
