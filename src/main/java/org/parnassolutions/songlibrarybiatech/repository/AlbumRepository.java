package org.parnassolutions.songlibrarybiatech.repository;

import org.parnassolutions.songlibrarybiatech.entity.Album;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlbumRepository extends JpaRepository<Album, Long> {
}
