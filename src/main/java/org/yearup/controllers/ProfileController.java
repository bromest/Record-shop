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

/**
 * REST controller for viewing, updating, and deleting the authenticated user's profile/account at {@code /profile}.
 */
@RestController
@RequestMapping("profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController
{
    private final ProfileService profileService;
    private final UserService userService;

    /**
     * Creates a new ProfileController.
     *
     * @param profileService service managing profile persistence
     * @param userService service managing user lookup and full account deletion
     */
    public ProfileController(ProfileService profileService, UserService userService)
    {
        this.profileService = profileService;
        this.userService = userService;
    }

    /**
     * Resolves the authenticated JWT principal to a database user ID.
     *
     * @param principal authenticated security principal
     * @return the user's database ID
     */
    private int getCurrentUserId(Principal principal)
    {
        User user = userService.getByUserName(principal.getName());

        if (user == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        return user.getId();
    }

    /**
     * Returns the authenticated user's profile.
     *
     * @param principal authenticated security principal
     * @return the user's profile, or 404 if not found
     */
    @GetMapping("")
    public Profile getProfile(Principal principal)
    {
        int userId = getCurrentUserId(principal);
        Profile profile = profileService.getByUserId(userId);

        if (profile == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found.");

        return profile;
    }

    /**
     * Updates the authenticated user's profile (creating a row if previously deleted).
     *
     * @param principal authenticated security principal
     * @param profile updated profile payload
     * @return the saved profile
     */
    @PutMapping("")
    public Profile updateProfile(Principal principal, @RequestBody Profile profile)
    {
        int userId = getCurrentUserId(principal);
        return profileService.update(userId, profile);
    }

    /**
     * Deletes the authenticated user's entire account, profile, cart, and order history.
     *
     * @param principal authenticated security principal
     * @return 204 No Content
     */
    @DeleteMapping("")
    public ResponseEntity<Void> deleteProfile(Principal principal)
    {
        int userId = getCurrentUserId(principal);
        userService.deleteAccount(userId);
        return ResponseEntity.noContent().build();
    }
}
