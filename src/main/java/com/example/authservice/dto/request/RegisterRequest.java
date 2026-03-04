package com.example.authservice.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterRequest {
    @NotBlank(message = "Имя обязательно!")
    @Size(min = 2, max = 30, message = "Имя от 2 до 30 символов.")
    private String firstName;

    @NotBlank(message = "Фамилия обязательна!")
    @Size(min = 2, max = 30, message = "Фамилия от 2 до 30 символов.")
    private String lastName;

    @NotBlank(message = "Ник пользователя обязателен!")
    @Size(max = 20)
    private String username;

    @NotBlank(message = "Email обязателен!")
    @Email(message = "Не верный формат!")
    @Size(max = 60)
    private String email;

    @NotBlank(message = "Пароль обязателен!")
    @Size(min = 8, max = 120 , message = "Пароль должен быть от 8!")
    private String password;

    @NotBlank(message = "Подтверждение пароля обязательно!")
    private String confirmPassword;

    @AssertTrue
    private boolean isConfirmPasswordValid(){
        return password != null && password.equals(confirmPassword);
    }
}
