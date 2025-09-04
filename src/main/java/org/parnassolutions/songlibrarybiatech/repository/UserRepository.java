package org.parnassolutions.songlibrarybiatech.repository;

import org.parnassolutions.songlibrarybiatech.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
