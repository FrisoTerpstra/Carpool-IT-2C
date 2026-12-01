import { apiRequest } from "/js/api.js";

const userName = document.getElementById("user-name");

try
{
    const response = await apiRequest("/api/me");
    if (response.status === 401)
    {
        window.location.replace("/oauth2/authorization/school");
    }
    else if (response.ok)
    {
        const user = await response.json();
        // Display the name as text, so profile data cannot insert HTML.
        userName.textContent = user.name;
    }
    else
    {
        userName.textContent = "unavailable (reload to try again)";
    }
}
catch (error)
{
    userName.textContent = "unavailable (reload to try again)";
}
