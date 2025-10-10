package org.lanhu.druemagenbackend.Entity;


import lombok.Data;

import java.util.Date;

@Data
public class User {
    private Long id;
    private String username;
    private String email;
    private String password;
    private Date createdAt;
    private Date updatedAt;
    private int status;

}