package com.personal.devDictionary.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignUpRequest(
    @NotBlank(message = "이름을 입력해주시오")
    @Size(max=50)
    String name,

    @NotBlank(message = "이메일을 입력해주시오")
    @Size(max=200, message = "이메일은 200자 이하여야 합니다.")
    @Email
    String email,

    @NotBlank(message = "비밀번호를 입력해주시오")
    @Size(min=8, max=50, message = "비번은 앞뒤 공백 제외하고 8~50자여야 합니다.")
    String password
) {

    @AssertTrue(message = "비밀번호는 영문 대소문자, 숫자, 특수문자를 포함한 8~50자여야 합니다.")
    public boolean isPasswordLengthValid() {
        String regex =
                "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[~!@#$%^&*()+|=])"
                        + "[A-Za-z\\d~!@#$%^&*()+|=]{8,50}$";

        return password == null || password.matches(regex);
    }

}
