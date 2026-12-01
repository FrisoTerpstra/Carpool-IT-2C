// Refresh before writes: login and logout clear the previous CSRF token.
async function csrfToken()
{
    const response = await fetch("/api/csrf", { credentials: "same-origin" });
    if (!response.ok)
    {
        throw new Error("Could not obtain the CSRF token.");
    }

    const cookie = document.cookie.split("; ").find(value =>
    {
        return value.startsWith("XSRF-TOKEN=");
    });
    if (!cookie)
    {
        throw new Error("The CSRF cookie is missing.");
    }
    return decodeURIComponent(cookie.substring("XSRF-TOKEN=".length));
}

// All calls stay on this application's origin, keeping the session cookie private.
export async function apiRequest(path, options = {})
{
    if (!path.startsWith("/api/"))
    {
        throw new Error("Use a local /api/ path.");
    }

    const method = (options.method || "GET").toUpperCase();
    const headers = new Headers(options.headers);
    headers.set("Accept", "application/json");

    if (!["GET", "HEAD", "OPTIONS", "TRACE"].includes(method))
    {
        headers.set("X-XSRF-TOKEN", await csrfToken());
    }

    // Each feature handles 401/403/409 and parses its own response.
    return fetch(path, { ...options, method, headers, credentials: "same-origin" });
}

export async function signOut()
{
    const response = await fetch("/api/csrf", { credentials: "same-origin" });
    if (!response.ok)
    {
        throw new Error("Could not obtain the logout token.");
    }
    const token = await response.json();

    // Use browser navigation, not Fetch, for redirects through Keycloak logout.
    const form = document.createElement("form");
    form.method = "POST";
    form.action = "/logout";
    form.hidden = true;

    const input = document.createElement("input");
    input.type = "hidden";
    input.name = token.parameterName;
    input.value = token.token;
    form.append(input);
    document.body.append(form);
    form.submit();
}
