//Categoria
  document.getElementById("categoriaForm").addEventListener("submit", function (e) {
      e.preventDefault();

      const formData = new FormData(this);
      const data = Object.fromEntries(formData.entries());

      fetch('/categorias/api/store', {
          method: 'POST',
          headers: {
              'Content-Type': 'application/json'
          },
          body: JSON.stringify(data)
      })
      .then(res => {
          if (!res.ok) throw new Error("Error al guardar categoría");
          return res.json();
      })
      .then(nuevaCategoria => {
          const select = document.getElementById("categoriaSelect");
          const option = document.createElement("option");
          option.value = nuevaCategoria.id;
          option.textContent = nuevaCategoria.caracteristica.nombre;
          option.selected = true;
          select.appendChild(option);

          const modal = bootstrap.Modal.getInstance(document.getElementById('categoriaModal'));
          modal.hide();
          document.getElementById("categoriaForm").reset();
      })
      .catch(err => {
          alert("Ocurrió un error al crear la categoría");
          console.error(err);
      });
  });


  // Marca
  document.getElementById("marcaForm").addEventListener("submit", function (e) {
      e.preventDefault();
      const data = Object.fromEntries(new FormData(this).entries());

      fetch('/marcas/api/store', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(data)
      })
      .then(res => {
          if (!res.ok) throw new Error("Error al guardar marca");
          return res.json();
      })
      .then(nuevaMarca => {
          const select = document.getElementById("marcaSelect");
          const option = document.createElement("option");
          option.value = nuevaMarca.id;
          option.textContent = nuevaMarca.caracteristica.nombre;
          option.selected = true;
          select.appendChild(option);

          bootstrap.Modal.getInstance(document.getElementById('marcaModal')).hide();
          this.reset();
      })
      .catch(err => {
          alert("Ocurrió un error al crear la marca");
          console.error(err);
      });
  });

  // Presentación
  document.getElementById("presentacionForm").addEventListener("submit", function (e) {
      e.preventDefault();
      const data = Object.fromEntries(new FormData(this).entries());

      fetch('/presentaciones/api/store', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(data)
      })
      .then(res => {
          if (!res.ok) throw new Error("Error al guardar presentación");
          return res.json();
      })
      .then(nuevaPresentacion => {
          const select = document.getElementById("presentacionSelect");
          const option = document.createElement("option");
          option.value = nuevaPresentacion.id;
          option.textContent = nuevaPresentacion.caracteristica.nombre;
          option.selected = true;
          select.appendChild(option);

          bootstrap.Modal.getInstance(document.getElementById('presentacionModal')).hide();
          this.reset();
      })
      .catch(err => {
          alert("Ocurrió un error al crear la presentación");
          console.error(err);
      });
  });
