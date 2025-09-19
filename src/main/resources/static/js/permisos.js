document.addEventListener("DOMContentLoaded", function () {
    // Obtener los permisos del usuario desde un atributo Thymeleaf
    let permisosUsuario = /*[[${#authentication.authorities.![authority]}]]*/ [];

    // Convertir la lista de permisos en un Set para búsqueda rápida
    let permisosSet = new Set(permisosUsuario);

    // Ocultar los elementos que el usuario no tenga permiso para ver
    document.querySelectorAll("[data-permiso]").forEach(elemento => {
        let permiso = elemento.getAttribute("data-permiso");
        if (!permisosSet.has(permiso)) {
            elemento.style.display = "none";
        }
    });
});


