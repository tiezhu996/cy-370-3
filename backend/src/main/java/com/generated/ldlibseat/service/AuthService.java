package com.generated.ldlibseat.service;

import com.generated.ldlibseat.exception.ApiException;
import com.generated.ldlibseat.model.dto.LoginRequest;
import com.generated.ldlibseat.model.dto.LoginResponse;
import com.generated.ldlibseat.model.entity.User;
import com.generated.ldlibseat.repository.UserRepository;
import com.generated.ldlibseat.security.JwtTokenUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

  private static final Logger log = LoggerFactory.getLogger(AuthService.class);

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtTokenUtil jwtTokenUtil;

  @Autowired
  public AuthService(
    UserRepository userRepository,
    PasswordEncoder passwordEncoder,
    JwtTokenUtil jwtTokenUtil
  ) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtTokenUtil = jwtTokenUtil;
  }

  @Transactional
  public LoginResponse login(LoginRequest request) {
    User user = userRepository.findByUsername(request.username())
      .orElseThrow(() -> new ApiException("用户名或密码错误", 401));

    if (!passwordEncoder.matches(request.password(), user.getPassword())) {
      throw new ApiException("用户名或密码错误", 401);
    }

    String token = jwtTokenUtil.generateToken(user.getId(), user.getUsername());

    log.info("用户 {} 登录成功", user.getUsername());

    return new LoginResponse(
      token,
      "Bearer",
      jwtTokenUtil.getExpiration(),
      user.getId(),
      user.getUsername(),
      user.getRealName()
    );
  }

  @Transactional(readOnly = true)
  public User getCurrentUser() {
    Long userId = com.generated.ldlibseat.security.CurrentUser.requireUserId();
    return userRepository.findById(userId)
      .orElseThrow(() -> new ApiException("用户不存在", 404));
  }
}
