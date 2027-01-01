
package com.smartworkflow;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/projects/{projectId}/members")
public class ProjectMemberController {

    private final ProjectMemberRepository memberRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectMemberController(
            ProjectMemberRepository memberRepository,
            ProjectRepository projectRepository,
            UserRepository userRepository) {

        this.memberRepository = memberRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    // ADD PROJECT MEMBER
    @PostMapping
    public ResponseEntity<?> addMember(
            @PathVariable Long projectId,
            @RequestBody AddProjectMemberRequest request,
            Authentication authentication) {

        User owner = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Project project = projectRepository.findById(projectId)
                .orElse(null);

        if (project == null ||
                !project.getUser().getId().equals(owner.getId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Project not found");
        }

        User member = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        if (member == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        if (member.getId().equals(owner.getId())) {
            return ResponseEntity.badRequest()
                    .body("Project owner is already a member");
        }

        if (memberRepository.existsByProjectIdAndUserId(
                projectId, member.getId())) {
            return ResponseEntity.badRequest()
                    .body("User is already a project member");
        }

        ProjectMember projectMember = new ProjectMember();
        projectMember.setProject(project);
        projectMember.setUser(member);
        projectMember.setRole("MEMBER");

        memberRepository.save(projectMember);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Project member added successfully");
    }

    // GET PROJECT MEMBERS
    @GetMapping
    public ResponseEntity<?> getMembers(
            @PathVariable Long projectId,
            Authentication authentication) {

        User owner = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Project project = projectRepository.findById(projectId)
                .orElse(null);

        if (project == null ||
                !project.getUser().getId().equals(owner.getId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Project not found");
        }

        List<Map<String, Object>> members =
                memberRepository.findByProjectId(projectId)
                .stream()
                .map(member -> Map.<String, Object>of(
                        "id", member.getId(),
                        "userId", member.getUser().getId(),
                        "email", member.getUser().getEmail(),
                        "role", member.getRole()
                ))
                .toList();

        return ResponseEntity.ok(members);
    }

    // REMOVE PROJECT MEMBER
    @DeleteMapping("/{userId}")
    public ResponseEntity<?> removeMember(
            @PathVariable Long projectId,
            @PathVariable Long userId,
            Authentication authentication) {

        User owner = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Project project = projectRepository.findById(projectId)
                .orElse(null);

        if (project == null ||
                !project.getUser().getId().equals(owner.getId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Project not found");
        }

        if (!memberRepository.existsByProjectIdAndUserId(
                projectId, userId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Project member not found");
        }

        memberRepository.deleteByProjectIdAndUserId(projectId, userId);

        return ResponseEntity.ok("Project member removed successfully");
    }
}

