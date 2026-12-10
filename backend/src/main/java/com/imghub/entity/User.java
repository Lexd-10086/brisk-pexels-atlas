package com.imghub.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class User {
    private Long id;
    private String username;

    /** BCrypt 加密后的密码，永远不会出现在接口返回里 */
    @JsonIgnore
    private String password;

    private String email;
    private String avatar;
    /** 0 禁用 1 正常 */
    private Integer status;
    private Integer downloadCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLoginAt;
}