// register.js - show error/success messages on register page
document.addEventListener('DOMContentLoaded', function () {
    const params = new URLSearchParams(window.location.search);
    const msgBox = document.getElementById('msgBox');
    const error  = params.get('error');

    if (error) {
        msgBox.classList.remove('hidden', 'success');
        msgBox.classList.add('error');

        if (error === 'exists') {
            msgBox.textContent = '❌ Ye email already registered hai. Login karo ya dusri email use karo.';
        } else if (error === 'empty') {
            msgBox.textContent = '⚠️ Sab fields fill karo please.';
        } else {
            msgBox.textContent = '❌ Registration failed. Dobara try karo.';
        }
    }
});
