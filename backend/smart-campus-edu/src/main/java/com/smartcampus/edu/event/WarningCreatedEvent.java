package com.smartcampus.edu.event;

import com.smartcampus.edu.entity.StudentWarning;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class WarningCreatedEvent extends ApplicationEvent {

    private static final long serialVersionUID = 1L;

    private final StudentWarning studentWarning;

    public WarningCreatedEvent(Object source, StudentWarning studentWarning) {
        super(source);
        this.studentWarning = studentWarning;
    }
}