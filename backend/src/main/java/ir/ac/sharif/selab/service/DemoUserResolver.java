package ir.ac.sharif.selab.service;

import ir.ac.sharif.selab.domain.AppUser;
import ir.ac.sharif.selab.domain.Role;
import ir.ac.sharif.selab.repository.AppUserRepository;
import ir.ac.sharif.selab.web.BadRequestException;
import ir.ac.sharif.selab.web.ForbiddenException;
import ir.ac.sharif.selab.web.NotFoundException;
import org.springframework.stereotype.Component;

@Component
public class DemoUserResolver {

    private final AppUserRepository users;

    public DemoUserResolver(AppUserRepository users) {
        this.users = users;
    }

    public AppUser require(Long userId) {
        if (userId == null) {
            throw new BadRequestException("کاربر آزمایشی انتخاب نشده است");
        }
        return users.findById(userId)
                .orElseThrow(() -> new NotFoundException("کاربر آزمایشی یافت نشد"));
    }

    public AppUser requireRole(Long userId, Role role) {
        AppUser user = require(userId);
        if (user.getRole() != role) {
            throw new ForbiddenException("این عملیات برای نقش فعلی مجاز نیست");
        }
        return user;
    }

    public AppUser requireStudent(Long userId) {
        return requireRole(userId, Role.STUDENT);
    }

    public AppUser requireInstructor(Long userId) {
        return requireRole(userId, Role.INSTRUCTOR);
    }

    public void requireOwner(AppUser instructor, Long instructorId) {
        if (!instructor.getId().equals(instructorId)) {
            throw new ForbiddenException("شما به این درس دسترسی ندارید");
        }
    }
}
