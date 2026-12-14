/**
 * ShuttleHub — Interactive Court Booking Grid Controller
 * Cho phep chon 1 hoac nhieu khung gio tren cung 1 san, tinh tien tu dong
 * theo quy tac gia dong (Gio thuong / Gio vang / Cuoi tuan) + dich vu di kem.
 */
(function () {
    const matrix = document.getElementById('scheduleMatrix');
    if (!matrix) return;

    let selectedCourtId = null;
    let selectedCourtName = '';
    const selectedSlots = new Map(); // hour -> { hour, timeLabel, price, pricingLabel }

    const summaryEmpty = document.getElementById('summaryEmpty');
    const summaryActive = document.getElementById('summaryActive');
    const summaryCourtName = document.getElementById('summaryCourtName');
    const summarySlotsList = document.getElementById('summarySlotsList');
    const summaryCourtAmount = document.getElementById('summaryCourtAmount');
    const summaryServiceAmount = document.getElementById('summaryServiceAmount');
    const summaryTotalAmount = document.getElementById('summaryTotalAmount');
    const hiddenCourtId = document.getElementById('hiddenCourtId');
    const hiddenHoursContainer = document.getElementById('hiddenHoursContainer');
    const submitBtn = document.getElementById('submitBookingBtn');
    const clearBtn = document.getElementById('clearSelectionBtn');
    const switchNotice = document.getElementById('courtSwitchNotice');

    function formatVnd(amount) {
        return Number(amount || 0).toLocaleString('vi-VN') + ' đ';
    }

    function clearSelection() {
        document.querySelectorAll('.slot-btn.slot-selected').forEach(btn => {
            btn.classList.remove('slot-selected');
            btn.classList.add('slot-available');
        });
        selectedCourtId = null;
        selectedCourtName = '';
        selectedSlots.clear();
        if (switchNotice) switchNotice.classList.add('d-none');
        renderSummary();
    }

    function calculateServiceTotal() {
        let total = 0;
        document.querySelectorAll('.addon-qty-input').forEach(input => {
            const qty = parseInt(input.value, 10) || 0;
            const price = parseInt(input.dataset.price, 10) || 0;
            if (qty > 0) {
                total += qty * price;
            }
        });
        return total;
    }

    function renderSummary() {
        const count = selectedSlots.size;
        if (count === 0) {
            if (summaryEmpty) summaryEmpty.classList.remove('d-none');
            if (summaryActive) summaryActive.classList.add('d-none');
            if (submitBtn) submitBtn.disabled = true;
            if (hiddenCourtId) hiddenCourtId.value = '';
            if (hiddenHoursContainer) hiddenHoursContainer.innerHTML = '';
            return;
        }

        if (summaryEmpty) summaryEmpty.classList.add('d-none');
        if (summaryActive) summaryActive.classList.remove('d-none');
        if (summaryCourtName) summaryCourtName.textContent = selectedCourtName;
        if (hiddenCourtId) hiddenCourtId.value = selectedCourtId;

        const sortedHours = Array.from(selectedSlots.keys()).sort((a, b) => a - b);
        let courtTotal = 0;
        let badgesHtml = '';
        let inputsHtml = '';

        sortedHours.forEach(hour => {
            const item = selectedSlots.get(hour);
            courtTotal += item.price;
            badgesHtml += `
                <div class="d-flex justify-content-between align-items-center py-1 border-bottom small">
                    <div>
                        <span class="badge bg-success-subtle text-success fw-semibold me-1">${item.timeLabel}</span>
                        <span class="text-muted">${item.pricingLabel}</span>
                    </div>
                    <span class="fw-semibold">${formatVnd(item.price)}</span>
                </div>`;
            inputsHtml += `<input type="hidden" name="selectedHours" value="${hour}">`;
        });

        const serviceTotal = calculateServiceTotal();
        const grandTotal = courtTotal + serviceTotal;

        if (summarySlotsList) summarySlotsList.innerHTML = badgesHtml;
        if (hiddenHoursContainer) hiddenHoursContainer.innerHTML = inputsHtml;
        if (summaryCourtAmount) summaryCourtAmount.textContent = formatVnd(courtTotal);
        if (summaryServiceAmount) summaryServiceAmount.textContent = formatVnd(serviceTotal);
        if (summaryTotalAmount) summaryTotalAmount.textContent = formatVnd(grandTotal);
        if (submitBtn) submitBtn.disabled = false;
    }

    matrix.addEventListener('click', function (e) {
        const btn = e.target.closest('.slot-btn');
        if (!btn || btn.disabled) return;

        const courtId = btn.dataset.courtId;
        const courtName = btn.dataset.courtName;
        const hour = parseInt(btn.dataset.hour, 10);
        const timeLabel = btn.dataset.timeLabel;
        const price = parseInt(btn.dataset.price, 10);
        const pricingLabel = btn.dataset.pricingLabel;

        // Neu nguoi dung chon o thuoc san khac -> tu dong chuyen sang san moi
        if (selectedCourtId !== null && selectedCourtId !== courtId) {
            clearSelection();
            if (switchNotice) {
                switchNotice.textContent = `Đã chuyển lựa chọn sang ${courtName} (mỗi đơn áp dụng cho 1 sân).`;
                switchNotice.classList.remove('d-none');
            }
        }

        if (selectedSlots.has(hour)) {
            selectedSlots.delete(hour);
            btn.classList.remove('slot-selected');
            btn.classList.add('slot-available');
            if (selectedSlots.size === 0) {
                selectedCourtId = null;
                selectedCourtName = '';
            }
        } else {
            if (selectedSlots.size >= 6) {
                alert('Mỗi đơn chỉ được chọn tối đa 6 khung giờ.');
                return;
            }
            selectedCourtId = courtId;
            selectedCourtName = courtName;
            selectedSlots.set(hour, { hour, timeLabel, price, pricingLabel });
            btn.classList.remove('slot-available');
            btn.classList.add('slot-selected');
        }

        renderSummary();
    });

    document.querySelectorAll('.addon-qty-input').forEach(input => {
        input.addEventListener('input', renderSummary);
        input.addEventListener('change', function () {
            const max = parseInt(input.max, 10) || 20;
            let val = parseInt(input.value, 10) || 0;
            if (val < 0) val = 0;
            if (val > max) val = max;
            input.value = val;
            renderSummary();
        });
    });

    document.querySelectorAll('.addon-step-btn').forEach(btn => {
        btn.addEventListener('click', function () {
            const targetId = btn.dataset.target;
            const delta = parseInt(btn.dataset.delta, 10);
            const input = document.getElementById(targetId);
            if (!input) return;
            const max = parseInt(input.max, 10) || 20;
            let val = (parseInt(input.value, 10) || 0) + delta;
            if (val < 0) val = 0;
            if (val > max) val = max;
            input.value = val;
            renderSummary();
        });
    });

    if (clearBtn) {
        clearBtn.addEventListener('click', clearSelection);
    }

    renderSummary();
})();
