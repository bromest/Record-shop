package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

// Business logic for creating, retrieving, and updating customer profiles
@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    // Insert a new profile (called automatically during user registration)
    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    // Load a user's profile by user_id (returns null when not found)
    public Profile getByUserId(int userId)
    {
        return profileRepository.findById(userId).orElse(null);
    }

    // Update all profile fields for the given user_id (or create if previously deleted)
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

    // Delete a user's profile row by user_id
    public void delete(int userId)
    {
        profileRepository.deleteById(userId);
    }
}
