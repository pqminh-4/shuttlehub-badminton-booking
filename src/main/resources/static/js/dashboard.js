/**
 * ShuttleHub — Admin Dashboard Charts (Chart.js)
 */
(function () {
    const dailyCanvas = document.getElementById('dailyRevenueChart');
    const courtCanvas = document.getElementById('courtRevenueChart');
    if (typeof Chart === 'undefined') return;

    if (dailyCanvas && window.SH_DASHBOARD_DATA) {
        const data = window.SH_DASHBOARD_DATA;
        new Chart(dailyCanvas, {
            type: 'bar',
            data: {
                labels: data.dailyLabels,
                datasets: [{
                    label: 'Doanh thu đã thu (VNĐ)',
                    data: data.dailyRevenues,
                    backgroundColor: 'rgba(4, 120, 87, 0.82)',
                    borderColor: '#064E3B',
                    borderWidth: 1,
                    borderRadius: 8,
                    maxBarThickness: 44
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false },
                    tooltip: {
                        callbacks: {
                            label: ctx => Number(ctx.parsed.y || 0).toLocaleString('vi-VN') + ' đ'
                        }
                    }
                },
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: {
                            callback: val => (Number(val) / 1000).toLocaleString('vi-VN') + 'k'
                        },
                        grid: { color: '#F1F5F9' }
                    },
                    x: { grid: { display: false } }
                }
            }
        });
    }

    if (courtCanvas && window.SH_DASHBOARD_DATA) {
        const data = window.SH_DASHBOARD_DATA;
        const palette = ['#047857', '#10B981', '#84CC16', '#F59E0B', '#0EA5E9', '#6366F1'];
        new Chart(courtCanvas, {
            type: 'doughnut',
            data: {
                labels: data.courtLabels.length ? data.courtLabels : ['Chưa có dữ liệu'],
                datasets: [{
                    data: data.courtRevenues.length ? data.courtRevenues : [1],
                    backgroundColor: data.courtRevenues.length ? palette : ['#E2E8F0'],
                    borderWidth: 2,
                    borderColor: '#FFFFFF'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: '62%',
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: { boxWidth: 10, padding: 8, font: { size: 11 } }
                    },
                    tooltip: {
                        callbacks: {
                            label: ctx => {
                                if (!data.courtRevenues.length) return 'Chưa có doanh thu';
                                return `${ctx.label}: ${Number(ctx.parsed || 0).toLocaleString('vi-VN')} đ`;
                            }
                        }
                    }
                }
            }
        });
    }
})();
