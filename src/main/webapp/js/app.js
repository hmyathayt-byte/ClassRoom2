function togglePassword(inputId, checkbox) {
    var input = document.getElementById(inputId);
    if (input) {
        input.type = checkbox.checked ? 'text' : 'password';
    }
}

function togglePasswordGroup(className, checkbox) {
    var inputs = document.querySelectorAll('.' + className);
    for (var i = 0; i < inputs.length; i++) {
        inputs[i].type = checkbox.checked ? 'text' : 'password';
    }
}
