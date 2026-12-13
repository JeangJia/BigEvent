package com.jeang.pojo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDTO {

    @NotBlank(message = "昵称不能为空")
    @Size(min = 1, max = 10, message = "昵称长度必须在 1-10 之间")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    @NotEmpty(message = "邮箱不能为空")
    @Size(max = 128, message = "邮箱长度不能超过 128 个字符")
    private String email;
}
