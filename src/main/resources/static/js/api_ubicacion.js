
document.addEventListener("DOMContentLoaded", function() {
  fetch("http://localhost:8080/api/departamentos")
      .then(response => response.json())
      .then(data => {
          let selectDep = document.getElementById("departamento");
          data.forEach(dep => {
              let option = document.createElement("option");
              option.value = dep;
              option.textContent = dep;
              selectDep.appendChild(option);
          });
      });

  document.getElementById("departamento").addEventListener("change", function() {
      let dep = this.value;
      let ciudadSelect = document.getElementById("ciudad");
      ciudadSelect.innerHTML = "<option value=''>Cargando...</option>";

      fetch(`http://localhost:8080/api/ciudades/${dep}`)
          .then(response => response.json())
          .then(data => {
              ciudadSelect.innerHTML = "<option value=''>Seleccione una ciudad</option>";
              data.forEach(ciudad => {
                  let option = document.createElement("option");
                  option.value = ciudad;
                  option.textContent = ciudad;
                  ciudadSelect.appendChild(option);
              });
          });
  });
});
