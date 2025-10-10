package org.lanhu.druemagenbackend.Controller;

import lombok.extern.slf4j.Slf4j;
import org.lanhu.druemagenbackend.DTO.LoginRequest;
import org.lanhu.druemagenbackend.Entity.User;
import org.lanhu.druemagenbackend.Service.UserService;
import org.lanhu.druemagenbackend.VO.UserLoginVo;
import org.lanhu.druemagenbackend.constant.JwtClaimsConstant;
import org.lanhu.druemagenbackend.properties.JwtProperties;
import org.lanhu.druemagenbackend.result.Result;
import org.lanhu.druemagenbackend.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private JwtProperties jwtProperties;

    //注册功能
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody User user) {
        System.out.println("接收到注册请求：" + user);
        try {
            userService.register(user);
            return ResponseEntity.ok("注册成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // 新增登录接口
    @PostMapping("/login")
    public Result<UserLoginVo> login(@RequestBody LoginRequest loginRequest){

        log.info("员工登录：{}", loginRequest);

        User user = userService.login(loginRequest);

        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getUserSecretKey(),
                jwtProperties.getUserTtl(),
                claims);

        UserLoginVo userLoginVo = UserLoginVo.builder()
                .id(user.getId())
                .userName(user.getUsername())
                .token(token)
                .build();

        return Result.success(userLoginVo);



    }

    /**
     * 退出登录
     * @param token
     * @return
     */
    @PostMapping("/logout")
    public Result<String> logout(@RequestHeader("token") String token) {
        try {
            // 清除或使token失效的逻辑
            userService.logout(token);
            return Result.success("退出登录成功");
        } catch (Exception e) {
            return Result.error("退出登录失败：" + e.getMessage());
        }
    }

    // UserController.java
    @PostMapping("/switch-account")
    public Result<String> switchAccount(@RequestHeader("token") String token,
                                        @RequestBody Map<String, Object> accountInfo) {
        try {
            // 获取新账号信息
            String newUsername = (String) accountInfo.get("username");
            String newPassword = (String) accountInfo.get("password");

            // 验证新账号
            User newUser = userService.login(new LoginRequest(newUsername, newPassword));

            // 生成新token
            Map<String, Object> claims = new HashMap<>();
            claims.put(JwtClaimsConstant.USER_ID, newUser.getId());
            String newToken = JwtUtil.createJWT(
                    jwtProperties.getUserSecretKey(),
                    jwtProperties.getUserTtl(),
                    claims);

            // 返回新token
            return Result.success(newToken);
        } catch (Exception e) {
            return Result.error("账号切换失败：" + e.getMessage());
        }
    }

}