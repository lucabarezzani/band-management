package lucabarezzani.bandmanagementbe.controllers;

import lucabarezzani.bandmanagementbe.services.AttendanceService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.services.UserService;
import lucabarezzani.bandmanagementbe.utils.UserFilters;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateUserPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateMyPasswordPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateMyProfilePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdatePasswordAdminPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateUserInstrumentPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateUserPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateUserStatusPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.AttendanceResponsePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.UserPayload;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;




@RestController 
@RequestMapping("/api/users")
public class UserController {

    private final AttendanceService attendanceService;
    private final UserService userService;

    public UserController(UserService userService, AttendanceService attendanceService) {
        this.userService = userService;
        this.attendanceService = attendanceService;
    }

    @GetMapping()
    @PreAuthorize("hasRole('DIRECTOR')")
    public Page<UserPayload> getUsers(
        @Valid UserFilters uf,
        Pageable pageable
    ) {
        return userService.search(uf, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTOR')")
    public UserPayload getUser(@PathVariable UUID id) {
        return userService.findById(id);
    }

    @GetMapping("/me")
    public UserPayload getMe(@AuthenticationPrincipal User currentUser) {
        return userService.findById(currentUser.getId());
    }

    @GetMapping("/me/responses")
    public List<AttendanceResponsePayload> getMyResponses(@AuthenticationPrincipal User currentUser, 
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return attendanceService.getMyResponses(currentUser,from,to);
    }
    
    
    @PostMapping()
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public UserPayload createUser(@RequestBody @Valid CreateUserPayload user) {
        return userService.save(user);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserPayload updateUserFull(@PathVariable UUID id, @RequestBody @Valid UpdateUserPayload user) {
        return userService.updateUserFull(id,user);
    }

    @PutMapping("/me")
    public UserPayload updateMyProfile(@AuthenticationPrincipal User currentUser, 
                                        @RequestBody @Valid UpdateMyProfilePayload user) {
        return userService.updateMyProfile(currentUser.getId(), user);
    }

    @PutMapping(path = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserPayload changeMyAvatar(@AuthenticationPrincipal User currentUser, 
                                        @RequestParam("file") MultipartFile file) {
        return userService.changeMyAvatar(currentUser.getId(), file);
    }

    @PatchMapping("/{id}/instrument")
    @PreAuthorize("hasRole('DIRECTOR')")
    public UserPayload changeInstrument(@PathVariable UUID id,
                                        @RequestBody @Valid UpdateUserInstrumentPayload payload) {
        return userService.changeInstrument(id, payload);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public UserPayload changeStatus(@PathVariable UUID id,
                                        @RequestBody @Valid UpdateUserStatusPayload payload) {
        return userService.changeStatus(id, payload);
    }

    @PatchMapping("/me/password")
    public UserPayload changeMyPassword(@AuthenticationPrincipal User currentUser, 
                                            @RequestBody @Valid UpdateMyPasswordPayload payload) {
        return userService.changeMyPassword(currentUser.getId(), payload);
    }

    @PatchMapping("/{id}/password")
    @PreAuthorize("hasRole('ADMIN')")
    public UserPayload changePassword(@PathVariable UUID id, 
                                            @RequestBody @Valid UpdatePasswordAdminPayload payload) {
        return userService.changePassword(id, payload);
    }

    @DeleteMapping("/{id}/avatar")
    @PreAuthorize("hasRole('ADMIN')")
    public UserPayload deleteAvatar(@PathVariable UUID id) {
        return userService.deleteAvatar(id);
    }

    @DeleteMapping("/me/avatar")
    public UserPayload deleteMyAvatar(@AuthenticationPrincipal User currentUser, @PathVariable UUID id) {
        return userService.deleteAvatar(currentUser.getId());
    }
}
