function formatINR(value) {
    const num = Number(value || 0);
    return '₹' + num.toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function useBrowserLocation(callback) {
    if (!navigator.geolocation) {
        alert('Geolocation is not supported by your browser. Please pick your Hyderabad locality from the list.');
        return;
    }
    navigator.geolocation.getCurrentPosition(
        (pos) => callback(pos.coords.latitude, pos.coords.longitude),
        () => alert('Could not get GPS permission. Please choose your Hyderabad locality manually.')
    );
}

// Live Price Estimator on /book page
function initBookingEstimator() {
    const form = document.getElementById('bookingForm');
    if (!form) return;

    const vehicleTypeSelect = document.getElementById('vehicleType');
    const areaSelect = document.getElementById('areaName');
    const branchSelect = document.getElementById('branchId');
    const modeSelect = document.getElementById('serviceMode');
    const urgencySelect = document.getElementById('urgencyLevel');
    const latInput = document.getElementById('latitude');
    const lngInput = document.getElementById('longitude');
    const gpsBtn = document.getElementById('useGpsBtn');
    const checkboxes = Array.from(document.querySelectorAll('.svc-checkbox'));

    function filterServicesByVehicle() {
        const selectedType = vehicleTypeSelect.value;
        checkboxes.forEach(cb => {
            const card = cb.closest('.service-option');
            if (!card) return;
            const matches = card.dataset.vehicleType === selectedType;
            card.style.display = matches ? 'flex' : 'none';
            if (!matches && cb.checked) {
                cb.checked = false;
                card.classList.remove('selected');
            }
        });
    }

    async function refreshEstimate() {
        const selectedIds = checkboxes
            .filter(cb => cb.checked)
            .map(cb => Number(cb.value));

        const summaryContent = document.getElementById('estimateSummary');
        const emptyMsg = document.getElementById('estimateEmpty');
        if (!selectedIds.length) {
            if (summaryContent) summaryContent.style.display = 'none';
            if (emptyMsg) emptyMsg.style.display = 'block';
            return;
        }

        const payload = {
            serviceIds: selectedIds,
            serviceMode: modeSelect.value,
            urgencyLevel: urgencySelect.value,
            branchId: branchSelect.value ? Number(branchSelect.value) : null,
            areaName: areaSelect.value,
            latitude: latInput.value ? Number(latInput.value) : null,
            longitude: lngInput.value ? Number(lngInput.value) : null
        };

        try {
            const res = await fetch('/api/v1/estimate', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            if (!res.ok) {
                const errData = await res.json().catch(() => ({ message: 'Unable to calculate estimate.' }));
                if (emptyMsg) {
                    emptyMsg.style.display = 'block';
                    emptyMsg.style.color = '#fca5a5';
                    emptyMsg.textContent = errData.message || 'Service unavailable at selected hub.';
                }
                if (summaryContent) summaryContent.style.display = 'none';
                return;
            }
            if (emptyMsg) {
                emptyMsg.style.color = '#94a3b8';
            }
            const data = await res.json();

            if (emptyMsg) emptyMsg.style.display = 'none';
            if (summaryContent) summaryContent.style.display = 'block';

            document.getElementById('estBranchName').textContent = data.branchName;
            document.getElementById('estBranchMeta').textContent =
                `${data.distanceKm} km away • ETA ~${data.estimatedArrivalMinutes} mins • ${data.branchPhone}`;
            document.getElementById('estRepairTime').textContent = `~${data.estimatedRepairMinutes} mins`;
            document.getElementById('estSubtotal').textContent = formatINR(data.serviceSubtotal);
            document.getElementById('estDoorstep').textContent = formatINR(data.doorstepCharge);
            document.getElementById('estExpress').textContent = formatINR(data.expressCharge);
            document.getElementById('estGst').textContent = formatINR(data.gstAmount);
            document.getElementById('estTotal').textContent = formatINR(data.totalAmount);
            document.getElementById('estDistanceNote').textContent = data.distanceNote;

            const radiusWarn = document.getElementById('estRadiusWarn');
            if (radiusWarn) {
                radiusWarn.style.display = data.withinServiceRadius ? 'none' : 'block';
            }
        } catch (err) {
            console.error('Estimate error:', err);
        }
    }

    checkboxes.forEach(cb => {
        const card = cb.closest('.service-option');
        if (cb.checked && card) card.classList.add('selected');
        cb.addEventListener('change', () => {
            if (card) card.classList.toggle('selected', cb.checked);
            refreshEstimate();
        });
    });

    vehicleTypeSelect.addEventListener('change', () => {
        filterServicesByVehicle();
        refreshEstimate();
    });
    areaSelect.addEventListener('change', () => {
        latInput.value = '';
        lngInput.value = '';
        refreshEstimate();
    });
    branchSelect.addEventListener('change', refreshEstimate);
    modeSelect.addEventListener('change', refreshEstimate);
    urgencySelect.addEventListener('change', refreshEstimate);

    if (gpsBtn) {
        gpsBtn.addEventListener('click', () => {
            useBrowserLocation((lat, lng) => {
                latInput.value = lat.toFixed(6);
                lngInput.value = lng.toFixed(6);
                gpsBtn.textContent = '✓ GPS Locked';
                refreshEstimate();
            });
        });
    }

    filterServicesByVehicle();
    refreshEstimate();
}

// Home Hero Quick Estimator
function initHeroEstimator() {
    const btn = document.getElementById('heroEstimateBtn');
    if (!btn) return;
    btn.addEventListener('click', async () => {
        const area = document.getElementById('heroArea').value;
        const serviceId = document.getElementById('heroService').value;
        const mode = document.getElementById('heroMode').value;
        const out = document.getElementById('heroEstimateResult');

        try {
            const res = await fetch('/api/v1/estimate', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    serviceIds: [Number(serviceId)],
                    serviceMode: mode,
                    urgencyLevel: 'STANDARD',
                    areaName: area
                })
            });
            if (!res.ok) {
                const errData = await res.json().catch(() => ({ message: 'Unable to calculate estimate.' }));
                out.style.display = 'block';
                out.innerHTML = `<div class="alert alert-danger" style="margin-top:10px;">${errData.message || 'Service unavailable.'}</div>`;
                return;
            }
            const d = await res.json();
            out.style.display = 'block';
            out.innerHTML = `
                <div style="background:#ecfdf5;border:1px solid #6ee7b7;border-radius:10px;padding:12px;margin-top:12px;">
                    <div style="display:flex;justify-content:space-between;align-items:center;">
                        <strong style="color:#065f46;font-size:0.9rem;">Nearest: ${d.branchName} (${d.distanceKm} km)</strong>
                        <strong style="color:#047857;font-size:1.15rem;">${formatINR(d.totalAmount)}</strong>
                    </div>
                    <div style="font-size:0.78rem;color:#065f46;margin-top:4px;">
                        ${d.distanceNote} • Incl. 18% GST • ETA ~${d.estimatedArrivalMinutes} mins
                    </div>
                    <a href="/book?serviceId=${serviceId}&area=${encodeURIComponent(area)}&branchId=${d.branchId}"
                       class="btn btn-primary btn-sm btn-block" style="margin-top:10px;">
                        Book This Mechanic Now →
                    </a>
                </div>
            `;
        } catch (err) {
            console.error(err);
        }
    });
}

// Branch page GPS helper
function initBranchLocator() {
    const gpsBtn = document.getElementById('branchGpsBtn');
    if (!gpsBtn) return;
    gpsBtn.addEventListener('click', () => {
        useBrowserLocation((lat, lng) => {
            window.location.href = `/branches?lat=${lat.toFixed(6)}&lng=${lng.toFixed(6)}&area=Your+GPS+Location`;
        });
    });
}

document.addEventListener('DOMContentLoaded', () => {
    initBookingEstimator();
    initHeroEstimator();
    initBranchLocator();
});
