package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

// REST controller for http://localhost:8080/profile
// only logged in users can view or update their own profile
@RestController
@RequestMapping("profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController
{
    private final ProfileService profileService;
    private final UserService userService;

    public ProfileController(ProfileService profileService, UserService userService)
    {
        this.profileService = profileService;
        this.userService = userService;
    }

    // Resolves the authenticated username from the JWT Principal to its database user_id
    private int getCurrentUserId(Principal principal)
    {
        User user = userService.getByUserName(principal.getName());

        if (user == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        return user.getId();
    }

    // GET /profile - returns the logged-in user's profile (404 if missing)
    @GetMapping("")
    public Profile getProfile(Principal principal)
    {
        int userId = getCurrentUserId(principal);
        Profile profile = profileService.getByUserId(userId);

        if (profile == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found.");

        return profile;
    }

    // PUT /profile - updates the logged-in user's profile (creates a row if previously deleted)
    @PutMapping("")
    public Profile updateProfile(Principal principal, @RequestBody Profile profile)
    {
        int userId = getCurrentUserId(principal);
        return profileService.update(userId, profile);
    }

    // DELETE /profile - deletes the logged-in user's profile (204 No Content, 404 if missing)
    @DeleteMapping("")
    public ResponseEntity<Void> deleteProfile(Principal principal)
    {
        int userId = getCurrentUserId(principal);

        if (profileService.getByUserId(userId) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found.");

        profileService.delete(userId);
        return ResponseEntity.noContent().build();
    }
}
