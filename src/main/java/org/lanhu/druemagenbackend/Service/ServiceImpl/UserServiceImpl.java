package org.lanhu.druemagenbackend.Service.ServiceImpl;

import org.lanhu.druemagenbackend.DTO.LoginRequest;
import org.lanhu.druemagenbackend.Entity.User;
import org.lanhu.druemagenbackend.exception.AccountLockedException;
import org.lanhu.druemagenbackend.exception.AccountNotFoundException;
import org.lanhu.druemagenbackend.exception.PasswordErrorException;
import org.lanhu.druemagenbackend.mapper.UserMapper;
import org.lanhu.druemagenbackend.Service.UserService;
import org.lanhu.druemagenbackend.constant.MessageConstant;
import org.lanhu.druemagenbackend.constant.StatusConstant;
import org.lanhu.druemagenbackend.properties.JwtProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private JwtProperties jwtProperties;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();


    @Override
    public void register(User user) throws Exception {
        // 检查用户名是否已存在
        if (userMapper.getByUsername(user.getUsername()) != null) {
            throw new Exception("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (userMapper.findByEmail(user.getEmail()) != null) {
            throw new Exception("邮箱已被注册");
        }

        // 密码加密
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String encodedPassword = encoder.encode(user.getPassword());
        user.setPassword(encodedPassword);

        user.setStatus(StatusConstant.ENABLE);

        int result = userMapper.insert(user);
        if(result != 1) {
            // 插入失败处理
            throw new RuntimeException("注册失败");
        }
    }

    @Override
    public User login(LoginRequest loginRequest) {
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();

        //1、根据用户名查询数据库中的数据
        User user = userMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (user == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //密码比对

        if (!passwordEncoder.matches(password, user.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (user.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return user;
    }

    // UserServiceImpl.java
    @Override
    public void logout(String token) {
        //todo
        // 实现token失效逻辑
        // 例如：将token加入黑名单，或设置过期时间
        // 这里可以使用Redis存储已失效的token
//        redisTemplate.opsForValue().set("blacklist:" + token, "invalid", 7 * 24 * 60 * 60, TimeUnit.SECONDS);
    }


}
