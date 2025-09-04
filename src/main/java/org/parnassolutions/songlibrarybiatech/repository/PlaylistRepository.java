package org.parnassolutions.songlibrarybiatech.repository;

import org.parnassolutions.songlibrarybiatech.entity.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {
}
