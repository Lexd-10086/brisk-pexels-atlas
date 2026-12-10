package com.imghub.service.impl;

import com.imghub.dto.LoginDTO;
import com.imghub.dto.PageResult;
import com.imghub.dto.RegisterDTO;
import com.imghub.entity.User;
import com.imghub.mapper.UserMapper;
import com.imghub.service.UserService;
import com.imghub.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class UserServiceImpl implements UserService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_\\u4e00-\\u9fa5]{3,20}$");

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public Map<String, Object> register(RegisterDTO dto) {
        String username = dto.getUsername() == null ? "" : dto.getUsername().trim();
        String password = dto.getPassword() == null ? "" : dto.getPassword();

        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new RuntimeException("用户名需为 3-20 位字母、数字、下划线或中文");
        }
        if (password.length() < 6 || password.length() > 32) {
            throw new RuntimeException("密码长度需为 6-32 位");
        }
        if (userMapper.findByUsername(username) != null) {
            throw new RuntimeException("用户名已被注册");
        }

        User user = new User();
        user.setUsername(username);
        // 只存 BCrypt 哈希，数据库里不出现明文
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(dto.getEmail());
        userMapper.insert(user);

        User saved = userMapper.findById(user.getId());
        userMapper.updateLastLogin(saved.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("token", jwtUtil.generateToken(username, JwtUtil.ROLE_USER));
        result.put("user", saved);
        return result;
    }

    @Override
    public Map<String, Object> login(LoginDTO dto) {
        String username = dto.getUsername() == null ? "" : dto.getUsername().trim();
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用，请联系管理员");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        userMapper.updateLastLogin(user.getId());
        user.setLastLoginAt(java.time.LocalDateTime.now());

        Map<String, Object> result = new HashMap<>();
        result.put("token", jwtUtil.generateToken(username, JwtUtil.ROLE_USER));
        result.put("user", user);
        return result;
    }

    @Override
    public User getByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public void recordDownload(String username) {
        User user = userMapper.findByUsername(username);
        if (user != null) {
            userMapper.incrementDownloadCount(user.getId());
        }
    }

    @Override
    public void changePassword(String username, String oldPassword, String newPassword) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 32) {
            throw new RuntimeException("新密码长度需为 6-32 位");
        }
        userMapper.updatePassword(user.getId(), passwordEncoder.encode(newPassword));
    }

    @Override
    public PageResult<User> pageUsers(String keyword, Integer status, int page, int size) {
        if (page < 1) page = 1;
        if (size < 1 || size > 100) size = 20;
        List<User> list = userMapper.queryList(keyword, status, (page - 1) * size, size);
        long total = userMapper.countList(keyword, status);
        return new PageResult<>(list, total, page, size);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new RuntimeException("状态值不合法");
        }
        userMapper.updateStatus(id, status);
    }

    @Override
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> getUserStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userMapper.countAll());
        stats.put("todayUsers", userMapper.countToday());
        return stats;
    }
}