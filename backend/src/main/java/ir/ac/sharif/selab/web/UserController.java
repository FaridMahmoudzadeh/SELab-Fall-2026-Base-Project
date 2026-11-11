package ir.ac.sharif.selab.web;

import ir.ac.sharif.selab.domain.AppUser;
import ir.ac.sharif.selab.repository.AppUserRepository;
import ir.ac.sharif.selab.web.dto.UserDto;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AppUserRepository users;

    public UserController(AppUserRepository users) {
        this.users = users;
    }

    @GetMapping
    public List<UserDto> list() {
        return users.findAll(Sort.by("id")).stream()
                .map(this::toDto)
                .toList();
    }

    private UserDto toDto(AppUser user) {
        return new UserDto(user.getId(), user.getFullName(), user.getRole());
    }
}
