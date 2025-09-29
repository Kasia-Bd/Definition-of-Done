package com.DoD.definitionOfDone.repositories;

import com.DoD.definitionOfDone.models.ActiveProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActiveProjectRepository extends JpaRepository<ActiveProject, Long> {

    @Query("SELECT ap FROM ActiveProject ap WHERE ap.activeProjectName = :activeProjectName")
    Optional<ActiveProject> findByActiveProjectName(@Param("activeProjectName") String activeProjectName);

    @Query("SELECT ap FROM ActiveProject ap WHERE ap.user.idUser = :userId")
    List<ActiveProject> getAllProjectsByIdUser(@Param("userId") Long userId);

    @Query("SELECT ap FROM ActiveProject ap WHERE ap.user.idUser = :userId AND ap.activeProjectName = :activeProjectName")
    Optional<ActiveProject> findByNameAndUserId(@Param("activeProjectName") String activeProjectName, @Param("userId") Long userId);
}
