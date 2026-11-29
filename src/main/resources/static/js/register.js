document.getElementById("registerForm").addEventListener("submit", function(event) {
    let isValid = true;

    // nilai setiap input
    const fullName = document.getElementById("fullName").value.trim();
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;

    // reset pesan error sebelumnya
    document.getElementById("errFullName").textContent = "";
    document.getElementById("errUsername").textContent = "";
    document.getElementById("errPassword").textContent = "";
    document.getElementById("errConfirmPassword").textContent = "";

    // falidasi Full Name
    if (fullName === "") {
        document.getElementById("errFullName").textContent = "Nama lengkap tidak boleh kosong.";
        isValid = false;
    }

    // falidasi Username minimal 4 karakter
    if (username.length < 4) {
        document.getElementById("errUsername").textContent = "Username minimal 4 karakter.";
        isValid = false;
    }

    // falidasi Password minimal 4 karakter
    if (password.length < 4) {
        document.getElementById("errPassword").textContent = "Password minimal 4 karakter.";
        isValid = false;
    }

    // falidasi kesamaan Password dan Confirm Password
    if (password !== confirmPassword) {
        document.getElementById("errConfirmPassword").textContent = "Konfirmasi password tidak cocok.";
        isValid = false;
    }

    // jka ada yang tidak valid, tahan pengiriman form ke server
    if (!isValid) {
        event.preventDefault();
    }
});
