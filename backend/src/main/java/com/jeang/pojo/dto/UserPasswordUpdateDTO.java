package com.jeang.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserPasswordUpdateDTO {

    @NotBlank(message = "旧密码不能为空")
    private String oldPwd;

    @NotBlank(message = "新密码不能为空")
    @Size(min = 5, max = 16, message = "密码长度必须在 5-16 之间")
    private String newPwd;

    @NotBlank(message = "确认密码不能为空")
    private String rePwd;
}
