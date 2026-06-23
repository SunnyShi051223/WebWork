package com.lab.service;

import com.lab.dto.LoginDTO;
import java.util.Map;

public interface AuthService {

    Map<String, Object> login(LoginDTO loginDTO);

    Map<String, Object> getUserInfo(Long userId);
}
