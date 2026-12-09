import { apiRequest } from "/js/api.js";

const modal = document.getElementById("trip-modal");
const closeButton = document.getElementById("close-modal");
const tripMessage = document.getElementById("trip-message");
const tripDetails = document.getElementById("trip-details");

const parameters = new URLSearchParams(window.location.search);
const tripId = parameters.get("id");

function displayTrip(trip)
{
    document.getElementById("trip-route").textContent =
        `${trip.from.name} → ${trip.to.name}`;

    const departureTime = new Date(trip.departureTime);

    document.getElementById("departure-time").textContent =
        departureTime.toLocaleString("en-GB",
        {
            weekday: "short",
            day: "numeric",
            month: "short",
            year: "numeric",
            hour: "2-digit",
            minute: "2-digit"
        });

    document.getElementById("driver-name").textContent =
        trip.ownTrip ? `You (${trip.driverName})` : trip.driverName;

    document.getElementById("from-address").textContent =
        `${trip.from.name} campus · ${trip.from.address}`;

    document.getElementById("to-address").textContent =
        `${trip.to.name} campus · ${trip.to.address}`;

    document.getElementById("free-seats").textContent =
        trip.freeSeats;

    document.getElementById("driver-seats").textContent =
        `Seats left: ${trip.freeSeats}`;

    displayRole(trip.ownTrip);

    tripMessage.hidden = true;
    tripDetails.hidden = false;
}


function displayRole(ownTrip)
{
    document.getElementById("approval-message").hidden =
        ownTrip;

    document.getElementById("driver-message").hidden =
        !ownTrip;

    document.getElementById("driver-seats").hidden =
        !ownTrip;

    document.getElementById("seats-label").hidden =
        ownTrip;

    document.getElementById("free-seats").hidden =
        ownTrip;

    document.getElementById("driver-actions").hidden =
        !ownTrip;
}


function displayError(message)
{
    tripDetails.hidden = true;

    tripMessage.textContent = message;
    tripMessage.hidden = false;
}


async function loadTrip()
{
    if (!tripId || !/^[1-9]\d*$/.test(tripId))
    {
        displayError("Invalid trip ID.");
        return;
    }

    try
    {
        const response = await apiRequest(`/api/trips/${tripId}`);

        if (response.status === 401)
        {
            window.location.replace("/oauth2/authorization/school");
            return;
        }

        if (response.status === 404)
        {
            displayError("Trip not found.");
            return;
        }

        if (!response.ok)
        {
            displayError("Could not load trip details.");
            return;
        }

        const trip = await response.json();

        displayTrip(trip);
    }
    catch (error)
    {
        displayError("Something went wrong while loading the trip.");
        console.error(error);
    }
}


closeButton.addEventListener("click", () =>
{
    modal.close();
});


modal.addEventListener("close", () =>
{
    window.location.href = "/home.html";
});


modal.showModal();
await loadTrip();
