
  document.getElementById("proveedorForm").addEventListener("submit", function (e) {
    e.preventDefault();

    const formData = new FormData(this);
    const data = Object.fromEntries(formData.entries());

    fetch("/proveedores/api/store", {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(data)
    })
    .then(res => {
      if (!res.ok) throw new Error("Error al crear proveedor");
      return res.json();
    })
    .then(proveedor => {
      const datalist = document.getElementById("proveedoresList");
      const option = document.createElement("option");
      option.value = proveedor.datosPersona.razonSocial;
      option.setAttribute("data-id", proveedor.id);
      datalist.appendChild(option);

      document.getElementById("proveedorInput").value = proveedor.datosPersona.razonSocial;

      const modal = bootstrap.Modal.getInstance(document.getElementById("proveedorModal"));
      modal.hide();
      this.reset();
    })
    .catch(err => {
      alert("Ocurrió un error al crear el proveedor");
      console.error(err);
    });
  });

