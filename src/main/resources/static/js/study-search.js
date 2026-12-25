document.addEventListener('DOMContentLoaded', function () {
    var scheme = document.getElementById('f_scheme');
    var branch = document.getElementById('f_branch');
    var semester = document.getElementById('f_semester');
    var subject = document.getElementById('f_subject');
    if (!scheme || !branch || !semester || !subject) {
        return;
    }

    function narrow() {
        Array.prototype.forEach.call(subject.options, function (option) {
            if (!option.value) {
                return;   // keep the "-- select --" item
            }
            var matches = (!scheme.value || option.dataset.scheme === scheme.value)
                && (!branch.value || option.dataset.branch === branch.value)
                && (!semester.value || option.dataset.semester === semester.value);
            option.hidden = !matches;
            option.disabled = !matches;
        });

        var chosen = subject.options[subject.selectedIndex];
        if (chosen && chosen.value && chosen.disabled) {
            subject.value = '';
        }
    }

    [scheme, branch, semester].forEach(function (select) {
        select.addEventListener('change', narrow);
    });
    narrow();
});