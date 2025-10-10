package org.lanhu.druemagenbackend.Service;

import org.lanhu.druemagenbackend.DTO.LoginRequest;
import org.lanhu.druemagenbackend.Entity.User;
import org.lanhu.druemagenbackend.VO.UserLoginVo;

public interface UserService {




    void register(User user) throws Exception;

    User login(LoginRequest userloginrequest);

    void logout(String token);
}
