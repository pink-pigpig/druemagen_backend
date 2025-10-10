package org.lanhu.druemagenbackend.mapper;

import org.apache.ibatis.annotations.*;
import org.lanhu.druemagenbackend.Entity.User;

@Mapper
public interface UserMapper {

    //主键返回
    /**
     * 根据用户名查询员工
     * @param username
     * @return
     */
    @Select("select * from drugmanage.users where username = #{username}")
    User getByUsername(String username);



    int insert(User user);

    /**
     * 根据邮箱查询员工
     * @param email
     * @return
     */
    @Select("select * from drugmanage.users where email = #{email}")
    User findByEmail(String email);
}
