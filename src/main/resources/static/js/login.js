document.getElementById("loginForm").addEventListener("submit", function(event) {
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value.trim();
    const errorBox = document.getElementById("clientError");

    // cek apakah input kosong sebelum dikirim ke server
    if (username === "" || password === "") {
        event.preventDefault(); // Batalkan pengiriman form
        errorBox.textContent = "Username dan password tidak boleh kosong!";
        errorBox.style.display = "block";
    } else {
        errorBox.style.display = "none";
    }
});
