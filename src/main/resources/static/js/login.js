document.addEventListener("DOMContentLoaded", function () {
    const body = document.body;

    // Obtener valores desde atributos HTML
    const exceptionMessage = body.getAttribute("data-exception-message");
    const showError = body.getAttribute("data-show-error");

    if (showError === "true") {
        let errorMessage = "Credenciales incorrectas";

        if (exceptionMessage && exceptionMessage.includes("desactivada")) {
            errorMessage = "Tu cuenta está desactivada. Contacta al administrador.";
        }

        Swal.fire({
            icon: 'error',
            title: 'Error de Inicio de Sesión',
            text: errorMessage,
            confirmButtonText: 'Entendido'
        });
    }

    // Mostrar/ocultar contraseña
    const toggleBtn = document.getElementById("togglePassword");
    const passwordInput = document.getElementById("password");
    const toggleIcon = document.getElementById("toggleIcon");

    toggleBtn.addEventListener("click", () => {
        const isHidden = passwordInput.type === "password";
        passwordInput.type = isHidden ? "text" : "password";
        toggleIcon.textContent = isHidden ? "visibility" : "visibility_off";
    });



        /*
        let fondoIndex = 0;
            function cambiarFondo() {
                fondoIndex = (fondoIndex % 9) + 1;
                document.body.style.backgroundImage = `url('/img/fondos/fondo${fondoIndex}.jpg')`;
            }
            setInterval(cambiarFondo, 10000); // Cambia cada 10 segundos
            cambiarFondo(); // Primera carga
        */
        const imagenesFondos = [
                'fondo1.jpg', 'fondo2.jpg', 'fondo3.jpg', 'fondo4.png',
                'fondo5.jpg', 'fondo6.jpg', 'fondo7.jpg', 'fondo8.jpg', 'fondo9.jpg', 'fondo10.jpg'
            ];

            function cambiarFondo() {
                const indiceAleatorio = Math.floor(Math.random() * imagenesFondos.length);
                document.body.style.backgroundImage = `url('/img/fondos/${imagenesFondos[indiceAleatorio]}')`;
            }

            setInterval(cambiarFondo, 10000); // Cambia cada 10 segundos
            cambiarFondo(); // Primera carga
});
