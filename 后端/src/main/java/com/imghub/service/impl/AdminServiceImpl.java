package com.imghub.service.impl;

import com.imghub.dto.LoginDTO;
import com.imghub.entity.Admin;
import com.imghub.mapper.AdminMapper;
import com.imghub.mapper.CategoryMapper;
import com.imghub.mapper.DownloadLogMapper;
import com.imghub.mapper.ImageMapper;
import com.imghub.service.AdminService;
import com.imghub.util.DailyKeyUtil;
import com.imghub.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private ImageMapper imageMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private DownloadLogMapper downloadLogMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private DailyKeyUtil dailyKey;

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        Admin admin = adminMapper.findByUsername(loginDTO.getUsername());
        if (admin == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        // 密码栏可以填两样东西：自己设的密码，或者今天那串入口密钥
        String input = loginDTO.getPassword() == null ? "" : loginDTO.getPassword().trim();
        if (!passwordMatches(input, admin.getPassword()) && !dailyKey.isValid(input)) {
            throw new RuntimeException("密码不对，也不是今天的密钥");
        }

        String token = jwtUtil.generateToken(admin.getUsername(), JwtUtil.ROLE_ADMIN);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("username", admin.getUsername());
        return result;
    }

    /** 数据库里只存 BCrypt 哈希，不做明文兜底 */
    private boolean passwordMatches(String raw, String stored) {
        return stored != null && stored.startsWith("$2") && passwordEncoder.matches(raw, stored);
    }

    @Override
    public Map<String, Object> loginByKey(String key) {
        if (!dailyKey.isValid(key)) {
            throw new RuntimeException("密钥不对或已过期，回首页重新取一次");
        }
        Admin admin = adminMapper.findFirst();
        if (admin == null) {
            throw new RuntimeException("还没有管理员账号");
        }
        String token = jwtUtil.generateToken(admin.getUsername(), JwtUtil.ROLE_ADMIN);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("username", admin.getUsername());
        return result;
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalImages", imageMapper.countAll());
        stats.put("totalCategories", categoryMapper.countAll());
        stats.put("todayDownloads", downloadLogMapper.countToday());
        stats.put("totalDownloads", downloadLogMapper.countAll());
        return stats;
    }
}
