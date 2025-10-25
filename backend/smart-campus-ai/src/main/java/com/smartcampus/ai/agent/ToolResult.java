package com.smartcampus.ai.agent;

import lombok.Data;

@Data
public class ToolResult {
    private boolean success;
    private String message;
    private Object data;
    private String status;
    private String userMessage;
    private long executionTime;
    private Object error;
    private String confirmToken;

    public static ToolResult success(Object data) {
        ToolResult result = new ToolResult();
        result.setSuccess(true);
        result.setMessage("执行成功");
        result.setData(data);
        return result;
    }

    public static ToolResult error(String message) {
        ToolResult result = new ToolResult();
        result.setSuccess(false);
        result.setMessage(message);
        return result;
    }

    public static ToolResult denied(String message) {
        ToolResult result = new ToolResult();
        result.setSuccess(false);
        result.setMessage(message);
        return result;
    }

    public static ToolResult failed(String message) {
        ToolResult result = new ToolResult();
        result.setSuccess(false);
        result.setMessage(message);
        return result;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private boolean success;
        private String message;
        private Object data;
        private String status;
        private String userMessage;
        private long executionTime;
        private String confirmToken;

        public Builder success(boolean success) {
            this.success = success;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder data(Object data) {
            this.data = data;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public Builder userMessage(String userMessage) {
            this.userMessage = userMessage;
            return this;
        }

        public Builder executionTime(long executionTime) {
            this.executionTime = executionTime;
            return this;
        }

        public Builder confirmToken(String confirmToken) {
            this.confirmToken = confirmToken;
            return this;
        }

        public Builder error(String message) {
            this.success = false;
            this.message = message;
            return this;
        }

        public ToolResult build() {
            ToolResult result = new ToolResult();
            result.setSuccess(success);
            result.setMessage(message);
            result.setData(data);
            result.setStatus(status);
            result.setUserMessage(userMessage);
            result.setExecutionTime(executionTime);
            result.setConfirmToken(confirmToken);
            return result;
        }
    }
}
