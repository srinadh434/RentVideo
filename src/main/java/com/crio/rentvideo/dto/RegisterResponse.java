
package com.crio.rentvideo.dto;

import com.crio.rentvideo.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RegisterResponse {

    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;
}
