document.addEventListener('DOMContentLoaded', function () {
    var canvases = document.querySelectorAll('canvas.js-chart');

    if (typeof Chart === 'undefined') {
        canvases.forEach(function (canvas) {
            var note = document.createElement('p');
            note.textContent = 'The chart library could not be loaded.';
            canvas.parentElement.replaceWith(note);
        });
        return;
    }

    canvases.forEach(function (canvas) {
        var labels = canvas.dataset.labels ? canvas.dataset.labels.split('||') : [];
        var values = canvas.dataset.values ? canvas.dataset.values.split(',').map(Number) : [];
        var horizontal = canvas.dataset.horizontal === 'true';
        var valueAxis = horizontal ? 'x' : 'y';

        if (horizontal) {
            canvas.parentElement.style.height = Math.max(220, labels.length * 34 + 70) + 'px';
        }

        var scales = {};
        scales[valueAxis] = {
            beginAtZero: true,
            ticks: { precision: 0 },
            title: { display: !!canvas.dataset.axis, text: canvas.dataset.axis || '' }
        };

        new Chart(canvas, {
            type: 'bar',
            data: {
                labels: labels,
                datasets: [{
                    label: canvas.dataset.label || 'Papers',
                    data: values,
                    backgroundColor: '#606c38',
                    borderColor: '#283618',
                    borderWidth: 1
                }]
            },
            options: {
                indexAxis: horizontal ? 'y' : 'x',
                responsive: true,
                maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: scales
            }
        });
    });
});