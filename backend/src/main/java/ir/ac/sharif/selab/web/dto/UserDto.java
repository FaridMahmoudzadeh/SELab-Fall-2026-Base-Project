package ir.ac.sharif.selab.web.dto;

import ir.ac.sharif.selab.domain.Role;

public record UserDto(Long id, String fullName, Role role) {
}
