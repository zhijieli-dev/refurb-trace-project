package it.zhijieli.refurb_trace.user;

import it.zhijieli.refurb_trace.security.UserPrincipal;
import it.zhijieli.refurb_trace.user.dto.ChangePasswordRequest;
import it.zhijieli.refurb_trace.user.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class ProfileController {
    private final UserService userService;

    @GetMapping
    public ResponseEntity<UserResponse> getMyProfile(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        Long id = userPrincipal.getId();
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                               @Valid @RequestBody ChangePasswordRequest request) {
        Long id = userPrincipal.getId();
        userService.changePassword(id, request);
        return ResponseEntity.noContent().build();
    }
}

