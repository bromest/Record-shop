let profileService;

class ProfileService
{
    profile = {};
    isNewProfile = true;

    hasSavedData(data)
    {
        if (!data) return false;
        const fields = ["firstName", "lastName", "phone", "email", "address", "city", "state", "zip"];
        return fields.some(field => data[field] && String(data[field]).trim().length > 0);
    }

    render(data, startInEditMode = false)
    {
        this.profile = data || {};
        this.isNewProfile = !this.hasSavedData(this.profile);

        templateBuilder.build("profile", this.profile, "main", () => {
            if (this.isNewProfile || startInEditMode)
            {
                this.showForm();
            }
            else
            {
                this.showSummary();
            }
        });
    }

    showSummary()
    {
        const viewEl = document.getElementById("profile-view");
        const formEl = document.getElementById("profile-form");
        if (viewEl) viewEl.classList.remove("hidden");
        if (formEl) formEl.classList.add("hidden");
    }

    showForm()
    {
        const viewEl = document.getElementById("profile-view");
        const formEl = document.getElementById("profile-form");
        const saveBtn = document.getElementById("profile-save-btn");
        const cancelBtn = document.getElementById("profile-cancel-btn");

        if (viewEl) viewEl.classList.add("hidden");
        if (formEl) formEl.classList.remove("hidden");

        if (saveBtn)
        {
            saveBtn.innerText = this.isNewProfile ? "Save profile" : "Update profile";
        }
        if (cancelBtn)
        {
            cancelBtn.classList.toggle("hidden", this.isNewProfile);
        }
    }

    loadProfile()
    {
        const url = `${config.baseUrl}/profile`;

        axios.get(url)
             .then(response => {
                 this.render(response.data, false);
             })
             .catch(error => {
                 if (error.response && error.response.status === 404)
                 {
                     // No profile row yet (or previously deleted): show empty Save form
                     this.render({}, true);
                     return;
                 }

                 const data = {
                     error: "Load profile failed."
                 };

                 templateBuilder.append("error", data, "errors")
             })
    }

    updateProfile(profile)
    {
        const url = `${config.baseUrl}/profile`;
        const wasNew = this.isNewProfile;

        axios.put(url, profile)
             .then(response => {
                 const saved = response.data || profile;
                 this.render(saved, false);

                 const data = {
                     message: wasNew ? "Profile saved." : "Profile updated."
                 };

                 templateBuilder.append("message", data, "errors")
             })
             .catch(error => {
                 const data = {
                     error: "Save profile failed."
                 };

                 templateBuilder.append("error", data, "errors")
             })
    }

    deleteProfile()
    {
        const url = `${config.baseUrl}/profile`;

        axios.delete(url)
             .then(() => {
                 hideModalForm();
                 this.profile = {};
                 this.isNewProfile = true;

                 // Account is deleted on the server, so log the user out immediately
                 if (userService)
                 {
                     userService.logout();
                 }

                 const data = {
                     message: "Account and all associated data deleted."
                 };

                 templateBuilder.append("message", data, "errors");
             })
             .catch(error => {
                 const data = {
                     error: "Delete account failed."
                 };

                 templateBuilder.append("error", data, "errors");
             });
    }
}

document.addEventListener("DOMContentLoaded", () => {
   profileService = new ProfileService();
});
