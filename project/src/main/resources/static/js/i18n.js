const TRANSLATIONS =
    {
        en:
            {
                "nav.search": "Search trips",
                "nav.offerTrip": "Offer a trip",
                "nav.myTrips": "My trips",
                "nav.signOut": "Sign out",
                "common.loading": "Loading...",
                "common.error": "Something went wrong. Reload the page to try again."
            },
        nl:
            {
                "nav.search": "Ritten zoeken",
                "nav.offerTrip": "Rit aanbieden",
                "nav.myTrips": "Mijn ritten",
                "nav.signOut": "Uitloggen",
                "common.loading": "Laden...",
                "common.error": "Er ging iets mis. Herlaad de pagina om het opnieuw te proberen."
            }
    };

const SUPPORTED_LANGUAGES = ["en", "nl"];
const DEFAULT_LANGUAGE = "en";
const STORAGE_KEY = "carpool.language";

export function getLanguage()
{
    const savedLanguage = localStorage.getItem(STORAGE_KEY);
    if (SUPPORTED_LANGUAGES.includes(savedLanguage))
    {
        return savedLanguage;
    }

    if (navigator.language.toLowerCase().startsWith("nl"))
    {
        return "nl";
    }

    return DEFAULT_LANGUAGE;
}

export function setLanguage(language)
{
    if (!SUPPORTED_LANGUAGES.includes(language))
    {
        throw new Error(`Unsupported language: ${language}`);
    }

    localStorage.setItem(STORAGE_KEY, language);
    window.location.reload();
}

export function t(key)
{
    return TRANSLATIONS[getLanguage()][key] ?? key;
}

export function applyTranslations()
{
    document.documentElement.lang = getLanguage();

    const elements = document.querySelectorAll("[data-i18n]");
    for (const element of elements)
    {
        element.textContent = t(element.dataset.i18n);
    }
}