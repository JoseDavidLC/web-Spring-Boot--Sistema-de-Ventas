document.addEventListener("DOMContentLoaded", function () {
    const emailInput = document.getElementById("email");
    const celularInput = document.getElementById("numeroCelular");
    const documentoInput = document.getElementById("numeroDocumento");
    const personaId = document.getElementById("personaId")?.value;  // ID opcional para la edición

    // Validación del formato de correo
    function esCorreoValido(correo) {
        const regex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return regex.test(correo);
    }

    // Validación de un campo general
    function validarCampo(input, campo, mensajeError, tipo) {
        const valorOriginal = input.dataset.original?.trim(); // Para comprobar si el valor es igual al original

        input.addEventListener("blur", function () {
            const valor = input.value.trim();
            if (!valor || valor === valorOriginal) {
                // No validar si el campo está vacío o si no ha cambiado respecto al valor original
                input.setCustomValidity("");
                input.style.borderColor = "";
                return;
            }

            let mensajeValidacion = "";

            // Validaciones específicas
            if (tipo === "email" && !esCorreoValido(valor)) {
                mensajeValidacion = "Formato de correo no válido.";
            } else if (tipo === "celular" && (!/^\d{10}$/.test(valor))) {
                mensajeValidacion = "El número de celular debe tener exactamente 10 dígitos.";
            } else if (tipo === "documento" && (!/^\d{1,10}$/.test(valor))) {
                mensajeValidacion = "El número de documento no puede tener más de 10 dígitos.";
            }

            // Si hay un error en la validación
            if (mensajeValidacion) {
                input.style.borderColor = "red";
                input.setCustomValidity(mensajeValidacion);
                input.reportValidity();  // Muestra la burbuja flotante
                input.value = "";  // Limpiar el campo de entrada
                return;
            }

            // Validación contra la API para verificar existencia previa
            const url = `/api/datos-personales/validar/${campo}?${campo}=${valor}` +
                        (personaId ? `&id=${personaId}` : "");  // Si es edición, agregar ID

            fetch(url)
                .then(response => response.json())
                .then(existe => {
                    if (existe) {
                        input.style.borderColor = "red";
                        input.setCustomValidity(mensajeError);
                        input.reportValidity();
                        input.value = "";  // Limpiar el campo
                    } else {
                        input.style.borderColor = "";
                        input.setCustomValidity("");  // Limpiar la validación
                    }
                });
        });
    }

    // Inicializar validaciones
    validarCampo(emailInput, "email", "Este correo ya está registrado.", "email");
    validarCampo(celularInput, "celular", "Este número de celular ya está en uso.", "celular");
    validarCampo(documentoInput, "documento", "Este número de documento ya está en uso.", "documento");
});
