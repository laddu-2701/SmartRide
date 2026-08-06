async function fetchJson(url, options = {}) {
    const token = localStorage.getItem('smartRideToken');
    const shouldAttachToken = token && !url.startsWith('/api/auth/');
    const response = await fetch(url, {
        headers: {
            'Content-Type': 'application/json',
            ...(shouldAttachToken ? { Authorization: `Bearer ${token}` } : {}),
            ...(options.headers || {})
        },
        ...options
    });

    if (!response.ok) {
        const text = await response.text();
        const contentType = response.headers.get('content-type') || '';
        if (contentType.includes('application/json')) {
            try {
                const json = JSON.parse(text);
                throw new Error(json.message || text || 'Request failed');
            } catch {
                throw new Error(text || 'Request failed');
            }
        }
        throw new Error(text || 'Request failed');
    }

    const contentType = response.headers.get('content-type') || '';
    if (contentType.includes('application/json')) {
        return response.json();
    }

    return response.text();
}

function renderRides(rides) {
    const container = document.getElementById('ridesList');
    if (!container) {
        return;
    }

    if (!rides.length) {
        container.innerHTML = '<p class="meta">No rides added yet.</p>';
        return;
    }

    container.innerHTML = rides.map((ride) => `
        <article class="item">
            <strong>${ride.sourceCity} to ${ride.destinationCity}</strong>
            <div class="meta">Ride ID: ${ride.id} | Driver: ${ride.driverName}</div>
            <div class="meta">Date: ${ride.rideDate} | Time: ${ride.departureTime || '-'} | Seats: ${ride.availableSeats}</div>
            <div class="meta">Distance: ${ride.distanceKm ?? '-'} km | Status: ${ride.routeStatus || '-'} | Location: ${ride.currentLocation || '-'}</div>
            <div class="meta">Price: Rs.${ride.price}</div>
        </article>
    `).join('');
}

function renderBookings(bookings) {
    const container = document.getElementById('bookingsList');
    if (!container) {
        return;
    }

    if (!bookings.length) {
        container.innerHTML = '<p class="meta">No bookings found.</p>';
        return;
    }

    container.innerHTML = bookings.map((booking) => `
        <article class="item">
            <strong>Booking #${booking.id}</strong>
            <div class="meta">Ride ID: ${booking.rideId}</div>
            <div class="meta">Passenger: ${booking.passengerName}</div>
            <div class="meta">Seats booked: ${booking.seatsBooked}</div>
            <div class="meta">Fare: Rs.${booking.fareAmount ?? '-'}</div>
            <div class="meta">Payment: ${booking.paymentStatus || '-'} | ${booking.paymentMethod || '-'}</div>
            <div class="meta">Reference: ${booking.paymentReference || '-'}</div>
            <div class="meta">Booked at: ${booking.bookedAt}</div>
        </article>
    `).join('');
}

function renderReviews(reviews) {
    const container = document.getElementById('reviewsList');
    if (!container) {
        return;
    }

    if (!reviews.length) {
        container.innerHTML = '<p class="meta">No reviews yet.</p>';
        return;
    }

    container.innerHTML = reviews.map((review) => `
        <article class="item">
            <strong>Ride #${review.rideId} - ${review.rating}/5</strong>
            <div class="meta">Reviewer: ${review.reviewerName}</div>
            <p>${review.comment}</p>
            <div class="meta">Created: ${review.createdAt}</div>
        </article>
    `).join('');
}

function renderNotifications(notifications) {
    const container = document.getElementById('notificationsList');
    if (!container) {
        return;
    }

    if (!notifications.length) {
        container.innerHTML = '<p class="meta">No notifications yet.</p>';
        return;
    }

    container.innerHTML = notifications.map((notification) => `
        <article class="item">
            <strong>${notification.category}</strong>
            <div class="meta">For: ${notification.recipientName}</div>
            <p>${notification.message}</p>
            <div class="meta">Created: ${notification.createdAt} | Read: ${notification.readFlag ? 'Yes' : 'No'}</div>
        </article>
    `).join('');
}

async function loadDashboard() {
    const stats = await fetchJson('/api/dashboard');
    document.getElementById('userCount').textContent = stats.users ?? 0;
    document.getElementById('rideCount').textContent = stats.rides ?? 0;
    document.getElementById('bookingCount').textContent = stats.bookings ?? 0;
}

function setText(id, value) {
    const element = document.getElementById(id);
    if (element) {
        element.textContent = value;
    }
}

function renderSimpleList(containerId, items, renderItem, emptyMessage) {
    const container = document.getElementById(containerId);
    if (!container) {
        return;
    }

    if (!items.length) {
        container.innerHTML = `<p class="meta">${emptyMessage}</p>`;
        return;
    }

    container.innerHTML = items.map(renderItem).join('');
}

async function loadAdminSummary() {
    const stats = await fetchJson('/api/admin/summary');
    const users = document.getElementById('adminUsers');
    const rides = document.getElementById('adminRides');
    const bookings = document.getElementById('adminBookings');
    const payments = document.getElementById('adminPayments');
    const reviews = document.getElementById('adminReviews');
    const revenue = document.getElementById('adminRevenue');
    const notifications = document.getElementById('adminNotifications');

    if (users) users.textContent = stats.users ?? 0;
    if (rides) rides.textContent = stats.rides ?? 0;
    if (bookings) bookings.textContent = stats.bookings ?? 0;
    if (payments) payments.textContent = stats.payments ?? 0;
    if (reviews) reviews.textContent = stats.reviews ?? 0;
    if (revenue) revenue.textContent = stats.revenue ?? 0;
    if (notifications) notifications.textContent = stats.notifications ?? 0;
}

async function loadRides(source, destination) {
    const query = new URLSearchParams();
    if (source) query.set('source', source);
    if (destination) query.set('destination', destination);

    const rides = await fetchJson(query.toString() ? `/api/rides/match?${query}` : '/api/rides');
    renderRides(rides);
}

async function loadBookings() {
    const bookings = await fetchJson('/api/bookings');
    renderBookings(bookings);
}

async function loadReviews() {
    const reviews = await fetchJson('/api/reviews');
    renderReviews(reviews);
}

async function loadNotifications() {
    const notifications = await fetchJson('/api/notifications');
    renderNotifications(notifications);
}

async function refreshFareEstimate() {
    const fareEstimate = document.getElementById('fareEstimate');
    const rideIdInput = document.querySelector('#bookingForm [name="rideId"]');
    const seatsInput = document.querySelector('#bookingForm [name="seatsBooked"]');

    if (!fareEstimate || !rideIdInput || !seatsInput || !rideIdInput.value) {
        return;
    }

    try {
        const estimate = await fetchJson(`/api/rides/${rideIdInput.value}/fare?seats=${seatsInput.value || 1}`);
        fareEstimate.textContent = `Estimated fare: Rs.${estimate.estimatedFare}`;
    } catch (error) {
        fareEstimate.textContent = 'Estimated fare will appear here after selecting a valid ride.';
    }
}

function wireRegisterForm() {
    const form = document.getElementById('registerForm');
    if (!form) {
        return;
    }

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const formData = new FormData(form);
        const payload = Object.fromEntries(formData.entries());

        Object.keys(payload).forEach((key) => {
            if (payload[key] === '') {
                delete payload[key];
            }
        });

        if (payload.capacity !== undefined) {
            payload.capacity = Number(payload.capacity);
        }
        if (payload.driverRating !== undefined) {
            payload.driverRating = Number(payload.driverRating);
        }

        if (payload.role === 'Passenger') payload.role = 'PASSENGER';
        if (payload.role === 'Driver') payload.role = 'DRIVER';
        const message = document.getElementById('registerMessage');

        try {
            const response = await fetchJson('/api/auth/register', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            form.reset();
            message.textContent = 'User saved successfully. You can log in now.';
        } catch (error) {
            message.textContent = error.message || 'Could not save user.';
        }
    });
}

function wireLoginForm() {
    const form = document.getElementById('loginForm');
    if (!form) {
        return;
    }

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const formData = new FormData(form);
        const payload = Object.fromEntries(formData.entries());
        const message = document.getElementById('loginMessage');

        try {
            const auth = await fetchJson('/api/auth/login', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            localStorage.setItem('smartRideToken', auth.token);
            localStorage.setItem('smartRideRole', auth.role);
            localStorage.setItem('smartRideName', auth.name);
            message.textContent = 'Login successful. Token saved in browser.';
        } catch (error) {
            message.textContent = 'Login failed.';
        }
    });
}

function wireRideForm() {
    const form = document.getElementById('rideForm');
    if (!form) {
        return;
    }

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const formData = new FormData(form);
        const payload = {
            sourceCity: formData.get('sourceCity'),
            destinationCity: formData.get('destinationCity'),
            rideDate: formData.get('rideDate'),
            departureTime: formData.get('departureTime'),
            distanceKm: Number(formData.get('distanceKm')),
            currentLocation: formData.get('currentLocation'),
            routeStatus: formData.get('routeStatus'),
            price: Number(formData.get('price')),
            availableSeats: Number(formData.get('availableSeats'))
        };
        const message = document.getElementById('rideMessage');

        try {
            await fetchJson('/api/rides', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            form.reset();
            message.textContent = 'Ride posted successfully.';
        } catch (error) {
            message.textContent = 'Could not post ride.';
        }
    });
}

function wireBookingForm() {
    const form = document.getElementById('bookingForm');
    if (!form) {
        return;
    }

    const rideIdInput = form.querySelector('[name="rideId"]');
    const seatsInput = form.querySelector('[name="seatsBooked"]');
    rideIdInput?.addEventListener('input', refreshFareEstimate);
    seatsInput?.addEventListener('input', refreshFareEstimate);

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const formData = new FormData(form);
        const payload = {
            rideId: Number(formData.get('rideId')),
            passengerName: formData.get('passengerName'),
            seatsBooked: Number(formData.get('seatsBooked')),
            paymentMethod: formData.get('paymentMethod')
        };
        const message = document.getElementById('bookingMessage');

        try {
            await fetchJson('/api/bookings', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            form.reset();
            message.textContent = 'Booking confirmed.';
            await loadBookings();
            await loadRides();
        } catch (error) {
            message.textContent = error.message || 'Could not create booking. Please log in and try again.';
        }
    });
}

function wireMatchForm() {
    const form = document.getElementById('searchForm');
    if (!form) {
        return;
    }

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const formData = new FormData(form);
        const query = new URLSearchParams();
        for (const [key, value] of formData.entries()) {
            if (value) {
                query.set(key, value);
            }
        }
        const rides = await fetchJson(`/api/rides/search?${query.toString()}`);
        renderRides(rides);
    });
}

function wireTrackingForm() {
    const form = document.getElementById('trackingForm');
    if (!form) {
        return;
    }

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const formData = new FormData(form);
        const rideId = formData.get('rideId');
        const payload = {
            currentLocation: formData.get('currentLocation'),
            status: formData.get('status')
        };
        const message = document.getElementById('trackingMessage');

        try {
            await fetchJson(`/api/tracking/${rideId}`, {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            form.reset();
            message.textContent = 'Tracking updated.';
            await loadRides();
        } catch (error) {
            message.textContent = 'Could not update tracking.';
        }
    });
}

function wireReviewForm() {
    const form = document.getElementById('reviewForm');
    if (!form) {
        return;
    }

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const formData = new FormData(form);
        const payload = {
            rideId: Number(formData.get('rideId')),
            reviewerName: formData.get('reviewerName'),
            rating: Number(formData.get('rating')),
            comment: formData.get('comment')
        };
        const message = document.getElementById('reviewMessage');

        try {
            await fetchJson('/api/reviews', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            form.reset();
            message.textContent = 'Review submitted.';
            await loadReviews();
        } catch (error) {
            message.textContent = 'Could not save review.';
        }
    });
}

async function loadDriverDashboard() {
    const data = await fetchJson('/api/dashboard/driver');
    setText('driverProfile', `${data.profile.name} | ${data.profile.vehicleModel || '-'} | ${data.profile.licensePlate || '-'}`);
    setText('driverRideCount', data.rides.length);
    setText('driverBookingCount', data.bookings.length);
    setText('driverNotificationCount', data.notifications.length);
    renderSimpleList('driverRidesList', data.rides, (ride) => `
        <article class="item">
            <strong>${ride.sourceCity} to ${ride.destinationCity}</strong>
            <div class="meta">Ride #${ride.id} | ${ride.rideDate} ${ride.departureTime || ''}</div>
            <div class="meta">Seats: ${ride.availableSeats} | Status: ${ride.routeStatus || '-'}</div>
        </article>
    `, 'No rides found.');
    renderSimpleList('driverBookingsList', data.bookings, (booking) => `
        <article class="item">
            <strong>Booking #${booking.id}</strong>
            <div class="meta">Passenger: ${booking.passengerName}</div>
            <div class="meta">Seats: ${booking.seatsBooked} | Fare: Rs.${booking.fareAmount ?? '-'}</div>
        </article>
    `, 'No bookings yet.');
    renderSimpleList('driverNotificationsList', data.notifications, (notification) => `
        <article class="item">
            <strong>${notification.category}</strong>
            <div class="meta">${notification.message}</div>
        </article>
    `, 'No notifications.');
}

async function loadPassengerDashboard() {
    const data = await fetchJson('/api/dashboard/passenger');
    setText('passengerProfile', `${data.profile.name} | ${data.profile.email || data.profile.phone || '-'}`);
    setText('passengerBookingCount', data.bookings.length);
    setText('passengerPaymentCount', data.payments.length);
    setText('passengerNotificationCount', data.notifications.length);
    renderSimpleList('passengerBookingsList', data.bookings, (booking) => `
        <article class="item">
            <strong>Booking #${booking.id}</strong>
            <div class="meta">Ride ID: ${booking.rideId}</div>
            <div class="meta">Seats: ${booking.seatsBooked} | Status: ${booking.paymentStatus || '-'}</div>
        </article>
    `, 'No bookings yet.');
    renderSimpleList('passengerPaymentsList', data.payments, (payment) => `
        <article class="item">
            <strong>Payment #${payment.id}</strong>
            <div class="meta">Booking ID: ${payment.bookingId}</div>
            <div class="meta">Amount: Rs.${payment.amount} | Ref: ${payment.paymentReference}</div>
        </article>
    `, 'No payments yet.');
    renderSimpleList('passengerNotificationsList', data.notifications, (notification) => `
        <article class="item">
            <strong>${notification.category}</strong>
            <div class="meta">${notification.message}</div>
        </article>
    `, 'No notifications.');
}

async function boot() {
    const page = document.body.dataset.page;

    try {
        if (page === 'home') {
            await loadDashboard();
        }
        if (page === 'driver-dashboard') {
            await loadDriverDashboard();
        }
        if (page === 'passenger-dashboard') {
            await loadPassengerDashboard();
        }
        if (page === 'search-rides') {
            await loadRides();
            await refreshFareEstimate();
        }
        if (page === 'bookings') {
            await loadBookings();
        }
        if (page === 'reviews') {
            await loadReviews();
        }
        if (page === 'notifications') {
            await loadNotifications();
        }
        if (page === 'admin') {
            await loadAdminSummary();
        }
    } catch (error) {
        console.error(error);
    }

    wireRegisterForm();
    wireLoginForm();
    wireRideForm();
    wireBookingForm();
    wireMatchForm();
    wireTrackingForm();
    wireReviewForm();
}

document.addEventListener('DOMContentLoaded', boot);
