package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

/**
 * Business logic for creating, retrieving, updating, and deleting customer profiles.
 */
@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    /**
     * Creates a new ProfileService.
     *
     * @param profileRepository repository for profile persistence
     */
    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    /**
     * Inserts a new profile row (called automatically during user registration).
     *
     * @param profile profile to save
     * @return the persisted profile
     */
    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    /**
     * Loads a user's profile by {@code userId}.
     *
     * @param userId ID of the user
     * @return the matching profile, or {@code null} when not found
     */
    public Profile getByUserId(int userId)
    {
        return profileRepository.findById(userId).orElse(null);
    }

    /**
     * Updates all profile fields for a user, creating a fresh row if previously deleted.
     *
     * @param userId ID of the user
     * @param profile updated profile values
     * @return the saved profile
     */
    public Profile update(int userId, Profile profile)
    {
        Profile existing = profileRepository.findById(userId).orElseGet(() -> {
            Profile created = new Profile();
            created.setUserId(userId);
            return created;
        });
        existing.setFirstName(profile.getFirstName());
        existing.setLastName(profile.getLastName());
        existing.setPhone(profile.getPhone());
        existing.setEmail(profile.getEmail());
        existing.setAddress(profile.getAddress());
        existing.setCity(profile.getCity());
        existing.setState(profile.getState());
        existing.setZip(profile.getZip());
        return profileRepository.save(existing);
    }

    /**
     * Deletes a user's profile row by {@code userId}.
     *
     * @param userId ID of the user
     */
    public void delete(int userId)
    {
        profileRepository.deleteById(userId);
    }
}
