package org.example.springboot.dto;

import lombok.Data;

/** 管理员创建（导入）学生账号：username 为学号 */
@Data
public class CreateUserRequest {
    private String username;
    private String password;
    private String realName;
    private String role;
}
