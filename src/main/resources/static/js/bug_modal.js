  document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll('[data-bs-toggle="modal"]').forEach(button => {
        button.addEventListener("click", function () {
            // Elimina backdrop extra antes de abrir el modal
            document.querySelectorAll('.modal-backdrop').forEach(backdrop => backdrop.remove());
        });
    });
});