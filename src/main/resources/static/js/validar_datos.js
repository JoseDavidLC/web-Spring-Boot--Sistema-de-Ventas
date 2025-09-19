document.addEventListener("DOMContentLoaded", function () {
    const emailInput = document.getElementById("email");
    const celularInput = document.getElementById("numeroCelular");
    const documentoInput = document.getElementById("numeroDocumento");
    const personaId = document.getElementById("personaId")?.value;

    function esCorreoValido(correo) {
        const regex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return regex.test(correo);
    }

    function validarCampo(input, campo, mensajeExistente, tipo) {
        input.addEventListener("blur", function () {
            const valor = input.value.trim();
            if (!valor) return;

            let mensajeError = "";

            // Validaciones específicas
            if (tipo === "email" && !esCorreoValido(valor)) {
                mensajeError = "Formato de correo no válido.";
            } else if (tipo === "celular") {
                if (!/^\d{10}$/.test(valor)) {
                    mensajeError = "El número de celular debe tener exactamente 10 dígitos.";
                }
            } else if (tipo === "documento") {
                if (!/^\d{1,10}$/.test(valor)) {
                    mensajeError = "El número de documento no puede tener más de 10 dígitos.";
                }
            }

            if (mensajeError) {
                input.style.borderColor = "red";
                input.setCustomValidity(mensajeError);
                input.reportValidity();
                input.value = "";
                return;
            }

            // Validación contra la API
            const url = `/api/datos-personales/validar/${campo}?${campo}=${valor}` +
                (personaId ? `&id=${personaId}` : "");

            fetch(url)
                .then(response => response.json())
                .then(existe => {
                    if (existe) {
                        input.style.borderColor = "red";
                        input.setCustomValidity(mensajeExistente);
                        input.reportValidity();
                        input.value = "";
                    } else {
                        input.style.borderColor = "";
                        input.setCustomValidity("");
                    }
                });
        });
    }

    // Inicializar validaciones
    validarCampo(emailInput, "email", "Este correo ya está registrado.", "email");
    validarCampo(celularInput, "celular", "Este número de celular ya está en uso.", "celular");
    validarCampo(documentoInput, "documento", "Este número de documento ya está en uso.", "documento");
});
