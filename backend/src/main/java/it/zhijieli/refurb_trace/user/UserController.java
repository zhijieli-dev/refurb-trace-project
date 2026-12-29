package it.zhijieli.refurb_trace.user;

import it.zhijieli.refurb_trace.user.dto.CreateUserRequest;
import it.zhijieli.refurb_trace.user.dto.UserFilter;
import it.zhijieli.refurb_trace.user.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable("id") Long id) {
        UserResponse result = userService.getUserById(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<PagedModel<UserResponse>> getUsers(Pageable pageable, @ModelAttribute UserFilter filter) {
        Page<UserResponse> result = userService.getUsers(pageable, filter);
        return ResponseEntity.ok(new PagedModel<>(result));
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponse result = userService.createUser(request);
        URI location = URI.create("/api/users/" + result.id());
        return ResponseEntity.created(location).body(result);
    }
}
