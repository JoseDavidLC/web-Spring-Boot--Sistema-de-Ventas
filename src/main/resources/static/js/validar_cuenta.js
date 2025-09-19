
document.addEventListener("DOMContentLoaded", function() {
    const emailInput = document.getElementById("email");
    const userInput = document.getElementById("nombreUser");
    const cuentaId = document.getElementById("cuentaId")?.value;

    function esCorreoValido(correo) {
        const regex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return regex.test(correo);
    }


    function mostrarError(input, mensaje) {
        input.style.borderColor = "red";
        input.setCustomValidity(mensaje);
        input.reportValidity(); // 🟢 muestra solo la burbuja flotante del navegador
    }

    function limpiarError(input) {
        input.style.borderColor = "";
        input.setCustomValidity("");
    }


    function validarCampo(input, campo, mensajeError, campoParam) {
        const valorOriginal = input.dataset.original?.trim();

        input.addEventListener("blur", function () {
            const valor = input.value.trim();

            if (campo === "email" && !esCorreoValido(valor)) {
                mostrarError(input, "Formato de correo no válido.");
                return;
            }

            if (!valor || valor === valorOriginal) {
                limpiarError(input);
                return;
            }

            const url = `/api/cuentas/validar/${campo}?${campoParam}=${valor}` +
                        (cuentaId ? `&id=${cuentaId}` : "");

            fetch(url)
                .then(response => response.json())
                .then(existe => {
                    if (existe) {
                        mostrarError(input, mensajeError);
                        input.value = "";
                    } else {
                        limpiarError(input);
                    }
                });
        });
    }

    validarCampo(emailInput, "email", "Este correo ya está registrado.", "email");
    validarCampo(userInput, "usuario", "Este nombre de usuario ya está en uso.", "nombreUser");


    // ✅ ESTA LÍNEA FALTABA
    const passwordInputs = document.querySelectorAll('input[type="password"]');

    // Validar contraseña
    passwordInputs.forEach(passwordInput => {
    passwordInput.addEventListener("focus", function () {
        mostrarError(passwordInput, "La contraseña debe tener al menos 8 caracteres.");
    });

    passwordInput.addEventListener("blur", function () {
        const valor = passwordInput.value.trim();

        if (valor && valor.length < 8) {
            mostrarError(passwordInput, "Contraseña demasiado corta. Intente con al menos 8 caracteres.");
            passwordInput.value = ""; // Limpiar input
        } else {
            limpiarError(passwordInput);
        }
    });
    });

});


