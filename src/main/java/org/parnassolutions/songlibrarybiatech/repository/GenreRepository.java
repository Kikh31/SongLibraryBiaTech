package org.parnassolutions.songlibrarybiatech.repository;

import org.parnassolutions.songlibrarybiatech.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GenreRepository extends JpaRepository<Genre, Long> {
}
