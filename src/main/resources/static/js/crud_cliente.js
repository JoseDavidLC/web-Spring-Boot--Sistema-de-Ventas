
    document.getElementById("clienteForm").addEventListener("submit", function (e) {
    e.preventDefault();

    const formData = new FormData(this);
    const data = Object.fromEntries(formData.entries());

    fetch("/clientes/api/store", {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(data)
    })
    .then(res => {
      if (!res.ok) throw new Error("Error al crear cliente");
      return res.json();
    })
    .then(cliente => {
      const datalist = document.getElementById("clientesList");
      const option = document.createElement("option");
      option.value = cliente.datosPersona.numeroDocumento;
      option.setAttribute("data-id", cliente.id);
      datalist.appendChild(option);

      document.getElementById("clienteInput").value = cliente.datosPersona.numeroDocumento;

      const modal = bootstrap.Modal.getInstance(document.getElementById("clienteModal"));
      modal.hide();
      this.reset();
    })
    .catch(err => {
      alert("Ocurrió un error al crear el cliente");
      console.error(err);
    });
    });

