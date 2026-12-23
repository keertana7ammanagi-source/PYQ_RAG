// Stops a too-large file before it is sent. Add data-max-mb="20" to a file input to use it.
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('input[type="file"][data-max-mb]').forEach(function (input) {
        var maxMb = parseFloat(input.dataset.maxMb);
        var maxBytes = maxMb * 1024 * 1024;

        var note = document.createElement('p');
        note.className = 'field-error';
        note.hidden = true;
        input.insertAdjacentElement('afterend', note);

        function tooBig() {
            return input.files.length > 0 && input.files[0].size > maxBytes;
        }

        input.addEventListener('change', function () {
            if (tooBig()) {
                var sizeMb = (input.files[0].size / 1048576).toFixed(1);
                note.textContent = 'This file is ' + sizeMb + ' MB. The maximum is '
                        + maxMb + ' MB, so please choose a smaller file.';
                note.hidden = false;
                input.value = '';
            } else {
                note.hidden = true;
            }
        });

        if (input.form) {
            input.form.addEventListener('submit', function (event) {
                if (tooBig()) {
                    event.preventDefault();
                }
            });
        }
    });
});