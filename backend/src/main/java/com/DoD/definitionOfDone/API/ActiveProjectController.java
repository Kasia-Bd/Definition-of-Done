package com.DoD.definitionOfDone.API;

import com.DoD.definitionOfDone.models.ActiveProject;
import com.DoD.definitionOfDone.models.DTO.ActiveProjectDTO;
import com.DoD.definitionOfDone.services.ActiveProjectService;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/activeprojects")
@RequiredArgsConstructor
public class ActiveProjectController {

    private final ActiveProjectService activeProjectService;

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getAllByUserId/{userId}")
    public ResponseEntity<List<ActiveProjectDTO>> getAllProjectsForAUser(@PathVariable Long userId){
        if (userId != null){
            log.info("Controller: Getting all projects for the user " + userId);
            return ResponseEntity.status(HttpStatus.OK).body(activeProjectService.getAllProjectsForAUser(userId));
        } else {
            log.error("Controller: Getting all projects for the user " + userId);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getById/{activeProjectId}")
    public ResponseEntity<ActiveProjectDTO> findActiveProjectById(@PathVariable Long activeProjectId){
        if (activeProjectId != null){
            log.info("Controller: Getting active project entry by id: {}", activeProjectId);
            return ResponseEntity.status(HttpStatus.OK).body(activeProjectService.findActiveProjectById(activeProjectId));
        } else {
            log.error("Controller: Getting active project - no id provided");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getByNameAndUser/{activeProjectName}/{userId}")
    public ResponseEntity<ActiveProjectDTO> findActiveProjectByNameAndUser(@PathVariable String activeProjectName,
                                                                  @PathVariable Long userId){
        if (!StringUtils.isEmpty(activeProjectName)){
            log.info("Controller: Getting active project by name: {}", activeProjectName);
            return ResponseEntity.status(HttpStatus.OK).body(activeProjectService.findActiveProjectByNameAndUser(
                    activeProjectName, userId));
        } else {
            log.error("Controller: Getting active project - no activeProjectName provided");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/getByName/{activeProjectName}")
    public ResponseEntity<ActiveProjectDTO> findActiveProjectByName(@PathVariable String activeProjectName){
        if (!StringUtils.isEmpty(activeProjectName)){
            log.info("Controller: Getting active project by name: {}", activeProjectName);
            return ResponseEntity.status(HttpStatus.OK).body(activeProjectService.findActiveProjectByName(activeProjectName));
        } else {
            log.error("Controller: Getting active project - no activeProjectName provided");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/add/{userId}")
    public ResponseEntity<ActiveProjectDTO> createActiveProject(@RequestBody ActiveProject activeProject, @PathVariable Integer userId){
        log.info("Controller: adding - Received Request: {}", activeProject);

        if (activeProject == null || activeProject.getActiveProjectName() == null || activeProject.getActiveProjectName().trim().isEmpty()) {
            log.info("Controller: Creating new active project, null entries");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        ActiveProjectDTO activeProjectNew = activeProjectService.createActiveProject(activeProject, userId);
        if (activeProjectNew != null){
            log.info("Controller: Creating new active project entry: {} {}", activeProjectNew.getActiveProjectId(), activeProjectNew.getActiveProjectName());
            return ResponseEntity.status(HttpStatus.CREATED).body(activeProjectNew);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/copy/{activeProjectId}/{newName}")
    public ResponseEntity<ActiveProjectDTO> copyActiveProject(@PathVariable Long activeProjectId, @PathVariable String newName){
        log.info("Controller: copy - Received Request: {}", activeProjectId);

        if (activeProjectId == null || newName.trim().isEmpty()) {
            log.info("Controller: Copy active project - no id provided");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        ActiveProjectDTO activeProjectDTO = activeProjectService.copyActiveProject(activeProjectId, newName);
        return ResponseEntity.status(HttpStatus.CREATED).body(activeProjectDTO);

    }

    @PreAuthorize("hasRole('USER')")
    @DeleteMapping("/delete/{activeProjectId}")
    public ResponseEntity<ActiveProjectDTO> deleteActiveProject(@PathVariable Long activeProjectId){
        log.info("Controller: Deleting active project entry: {}", activeProjectId);
        return ResponseEntity.status(HttpStatus.OK).body(activeProjectService.deleteActiveProject(activeProjectId));
    }

}
