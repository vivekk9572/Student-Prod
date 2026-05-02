// login.js - handle URL messages and error display

document.addEventListener('DOMContentLoaded', function () {
    const params = new URLSearchParams(window.location.search);
    const msgBox = document.getElementById('msgBox');

    const errorMsg = params.get('error');
    const infoMsg  = params.get('msg');

    if (errorMsg) {
        msgBox.classList.remove('hidden', 'success');
        msgBox.classList.add('error');

        if (errorMsg === 'invalid') {
            msgBox.textContent = '❌ Wrong email or password. Try again.';
        } else if (errorMsg === 'empty') {
            msgBox.textContent = '⚠️ Please fill in all fields.';
        } else {
            msgBox.textContent = '❌ Something went wrong. Try again.';
        }
    }

    if (infoMsg === 'registered') {
        msgBox.classList.remove('hidden', 'error');
        msgBox.classList.add('success');
        msgBox.textContent = '✅ Account created! Login karo ab.';
    }

    if (infoMsg === 'logout') {
        msgBox.classList.remove('hidden', 'error');
        msgBox.classList.add('success');
        msgBox.textContent = '👋 Logged out successfully!';
    }
});
