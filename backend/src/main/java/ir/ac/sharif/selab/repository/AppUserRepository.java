package ir.ac.sharif.selab.repository;

import ir.ac.sharif.selab.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
}
