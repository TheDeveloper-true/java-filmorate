package ru.yandex.practicum.filmorate;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.filmorate.controller.UserController;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.service.user.UserServiceInterface;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserController.class)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserServiceInterface userService;

    @Test
    void addNewUserIsSuccessful() throws Exception {
        User user = new User(1, "newuser@mail.ru", "login", "name",
                LocalDate.of(1930, 1, 30));
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk());
    }

    @Test
    void addNewUser_EmailIsEmpty_returnsValidationError() throws Exception {
        User user = new User(1, "", "login", "name",
                LocalDate.of(1930, 1, 30));
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addNewUser_EmailWithWrongFormat_returnsValidationError() throws Exception {
        User user = new User(1, "WithoutDog", "login", "name",
                LocalDate.of(1930, 1, 30));
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addNewUser_LoginIsEmpty_returnsValidationError() throws Exception {
        User user = new User(1, "user@mail.ru", "", "name",
                LocalDate.of(1930, 1, 30));
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addNewUser_LoginWithBlanks_returnsValidationError() throws Exception {
        User user = new User(1, "user@mail.ru", "Some login", "name",
                LocalDate.of(1930, 1, 30));
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addUser_emptyName_returnsLoginAsName() throws Exception {
        User user = new User(1, "user@mail.ru", "login", "",
                LocalDate.of(1930, 1, 30));

        String json = objectMapper.writeValueAsString(user);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    void addUser_BirthdayInFuture_returnsValidationError() throws Exception {
        User user = new User(1, "user@mail.com", "login", "name",
                LocalDate.of(2277, 1, 30));
        String json = objectMapper.writeValueAsString(user);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}
