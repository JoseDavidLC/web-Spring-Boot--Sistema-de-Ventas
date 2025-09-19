// Carrito
let carrito = {};
let tipoSuministro = "";
let carritoIndex = 0; // Contador para índices consecutivos



document.getElementById("tipoOrden").addEventListener("change", function () {
    tipoSuministro = this.value.toUpperCase();
    // limpiar carrito si cambia el tipo
    carrito = {};
    document.getElementById("carrito-contenedor").innerHTML = '';
    actualizarTotal();
});

function reindexarCarrito() {
  const items = document.querySelectorAll('#carrito-contenedor .card');
  carrito = {};

  items.forEach((item, newIndex) => {
    const inputs = item.querySelectorAll('input[name], select[name]');
    inputs.forEach(input => {
      input.name = input.name.replace(/producto\[\d+\]/, `producto[${newIndex}]`);
    });

    const cantidadInput = item.querySelector('input[type="number"]');
    if (cantidadInput) {
      cantidadInput.setAttribute('onchange', `actualizarCantidad('${newIndex}', this.value)`);
    }

    const loteSelect = item.querySelector('select.lote-select');
    if (loteSelect) {
      loteSelect.setAttribute('onchange', `actualizarLote('${newIndex}', this.value)`);
    }

    const btnCerrar = item.querySelector('button.btn-close');
    if (btnCerrar) {
      btnCerrar.setAttribute('onclick', `eliminarDelCarrito('${newIndex}')`);
    }

    const subtotalSpan = item.querySelector(`[id^="subtotal-"]`);
    if (subtotalSpan) {
      subtotalSpan.id = `subtotal-${newIndex}`;
    }

    const inputProductoId = item.querySelector(`input[type="hidden"][name^="producto["][name$=".productoId"]`);
    const productoIdReal = inputProductoId ? inputProductoId.value : null;

    const nombre = item.querySelector('strong').textContent.trim();
    const precioInput = item.querySelector(`input[id^="precio-"]`);
        if (precioInput) {
      precioInput.id = `precio-${newIndex}`;
    }
    const precio = precioInput ? parseFloat(precioInput.value) : 0;
    const cantidad = cantidadInput ? parseInt(cantidadInput.value) : 1;

    carrito[newIndex] = {
      index: newIndex,
      cantidad: cantidad,
      loteId: loteSelect ? loteSelect.value : null,
      productoId: productoIdReal,
      nombre: nombre,
      precio: precio
    };
  });

  // Esta línea actualiza el índice para el próximo producto
  carritoIndex = Object.keys(carrito).length;

  actualizarTotal();
}


function agregarAlCarrito(id, nombre, imagen, tipoProducto, precio, presentacion) {

    if (tipoProducto.toUpperCase() !== tipoSuministro && tipoSuministro !== "") {
        Swal.fire({
            icon: 'error',
            title: 'Oops...',
            text: 'Solo puedes agregar productos del tipo: ' + tipoSuministro,
        });
        return;
    }


    /*
    if (carrito[id]) {
        alert("Este producto ya está en el carrito");
        return;
    }
    */

    const index = carritoIndex++; // Usa índice consecutivo

    const template = document.getElementById("template-carrito-item").innerHTML;
    const html = template
        .replaceAll(/__id__/g, index)          // reemplaza __id__ por índice consecutivo
        .replaceAll(/__productoId__/g, id)     // para el value real del productoId (necesitarás cambiar el template)
        .replaceAll("__nombre__", nombre)
        .replaceAll("__imagen__", imagen)
        .replaceAll("__precio__", precio)
        .replaceAll("__presentacion__", presentacion);

    document.getElementById("carrito-contenedor").insertAdjacentHTML("beforeend", html);

    carrito[index] = {
        index: index,
        cantidad: 1,
        loteId: null,
        productoId: id,
        nombre: nombre,
        precio: parseFloat(precio),
        presentacion: presentacion
    };

    cargarLotes(index, id);
    actualizarTotal();
}

// Modificar función de eliminación
function eliminarDelCarrito(id) {
  delete carrito[id];
  const item = document.querySelector(`[name="producto[${id}].productoId"]`).closest(".card");
  if (item) item.remove();
  reindexarCarrito(); // Reindexamos el carrito después de eliminar
}
/*
function eliminarDelCarrito(id) {
    delete carrito[id];
    document.querySelector(`[name="producto[${id}].productoId"]`).closest(".card").remove();
    actualizarTotal();
}
*/

function actualizarCantidad(index, cantidad) {
    if (carrito[index]) {
        carrito[index].cantidad = parseInt(cantidad) || 1;
        actualizarTotal();
    }
}

/*
function actualizarCantidad(id, cantidad) {
    carrito[id].cantidad = parseInt(cantidad);
    actualizarTotal();
}
*/

function actualizarLote(id, loteId) {
    carrito[id].loteId = loteId;
}

function actualizarTotal() {
    let total = 0;

    for (let id in carrito) {
        const item = carrito[id];
        const cantidad = item.cantidad || 1;
        const precio = item.precio || 0;
        const subtotal = cantidad * precio;

        // Mostrar subtotal en el DOM
        const subtotalEl = document.getElementById(`subtotal-${id}`);
        if (subtotalEl) subtotalEl.textContent = subtotal.toFixed(2);

        total += subtotal;
    }

    document.getElementById("total").innerText = total.toFixed(2);
    document.getElementById("input-total").value = total.toFixed(2);

    document.querySelector("form button[type='submit']").disabled = Object.keys(carrito).length === 0;
}


function cargarLotes(index, productoIdReal) {
    fetch(`/api/info-producto/lotes/${productoIdReal}`)
        .then(res => res.json())
        .then(data => {
            const select = document.querySelector(`[name="producto[${index}].loteId"]`);
            select.innerHTML = '<option value="">Seleccione lote</option>';
            data.forEach(lote => {
                const option = document.createElement("option");
                option.value = lote.id;
                option.text = `#${lote.nombre} - vence: ${lote.fechaVencimiento} - stock: ${lote.stockLote}`;
                select.appendChild(option);
            });
        }).catch(err => {
            console.error("Error cargando lotes", err);
        });
}


// Filtro de productos
  // Mostrar / ocultar filtros
  function toggleFiltros() {
    const filtros = document.getElementById("contenedor-filtros");
    filtros.classList.toggle("d-none");
  }

  // ----------- Limpiar filtros -------------------------

  function limpiarFiltros() {
    document.getElementById("filtro-marca").value = "";
    document.getElementById("filtro-categoria").value = "";
    document.getElementById("filtro-presentacion").value = "";
    document.getElementById("filtro-tipo-Producto").value = "";
    filtrarProductos(); // Vuelve a mostrar todos los productos
  }

  const filtroMarca = document.getElementById("filtro-marca");
  const filtroCategoria = document.getElementById("filtro-categoria");
  const filtroPresentacion = document.getElementById("filtro-presentacion");
  const filtroTipoProducto = document.getElementById("filtro-tipo-Producto");
  const productos = document.querySelectorAll("#productos-lista .col-md-4");
  const mensajeNoProductos = document.getElementById("mensaje-no-productos");

  function filtrarProductos() {
    const marca = filtroMarca.value.toLowerCase();
    const categoria = filtroCategoria.value.toLowerCase();
    const presentacion = filtroPresentacion.value.toLowerCase();
    const tipoProducto = filtroTipoProducto.value.toLowerCase();

    let productosVisibles = 0;

    productos.forEach(prod => {
      const m = prod.dataset.marca?.toLowerCase() || "";
      const c = prod.dataset.categoria?.toLowerCase() || "";
      const p = prod.dataset.presentacion?.toLowerCase() || "";
      const t = prod.dataset.tipo_producto?.toLowerCase() || "";

      const visible =
        (marca === "" || m === marca) &&
        (categoria === "" || c === categoria) &&
        (presentacion === "" || p === presentacion) &&
        (tipoProducto === "" || t === tipoProducto);

      prod.style.display = visible ? "block" : "none";
      if (visible) productosVisibles++;
    });
    // Mostrar mensaje si no hay productos visibles
    mensajeNoProductos.style.display = productosVisibles === 0 ? "block" : "none";
  }

  filtroMarca.addEventListener("change", filtrarProductos);
  filtroCategoria.addEventListener("change", filtrarProductos);
  filtroPresentacion.addEventListener("change", filtrarProductos);
  filtroTipoProducto.addEventListener("change", filtrarProductos);



// -------------Modal de producto------------------------
let modalInstance; // instancia globa

  function eliminarBackdrops() {
  document.querySelectorAll('.modal-backdrop').forEach(el => el.remove());
  document.body.classList.remove('modal-open'); // Quita clase que bloquea scroll e interacción
}


document.addEventListener("DOMContentLoaded", function () {
  const modalElement = document.getElementById('modalDetallesProducto');
  modalInstance = new bootstrap.Modal(modalElement);

  // Al cerrar modal, eliminar backdrop y quitar clase modal-open
  modalElement.addEventListener('hidden.bs.modal', () => {
    eliminarBackdrops();
  });
});


  async function mostrarDetallesProducto(productoId) {
    try {
      // Limpiar backdrops antes de abrir modal para evitar bloqueos
      document.querySelectorAll('.modal-backdrop').forEach(el => el.remove());

      // Obtener info producto
      const resProducto = await fetch(`/api/info-producto/productos/${productoId}/info-producto`);
      if (!resProducto.ok) throw new Error("Error al obtener info producto");
      const producto = await resProducto.json();

      // Obtener lotes
      const resLotes = await fetch(`/api/info-producto/lotes/${productoId}`);
      if (!resLotes.ok) throw new Error("Error al obtener lotes");
      const lotes = await resLotes.json();

      // Cargar info producto
      document.getElementById('modalProductoImagen').src = producto.imagenPath || '/images/no-image.png';
      document.getElementById('modalProductoNombre').textContent = producto.nombre;
      document.getElementById('modalProductoPresentacion').textContent = producto.presentacion;
      document.getElementById('modalProductoPrecioCompra').textContent = producto.precioCompra.toFixed(2);
      document.getElementById('modalProductoStockTotal').textContent = producto.stockTotal;
      document.getElementById('modalProductoEstadoStock').textContent = producto.estadoStock ? 'Disponible' : 'Bajo stock';


      // Llenar tabla lotes
      const tbody = document.getElementById('modalLotesBody');
      tbody.innerHTML = '';
      if (lotes.length === 0) {
        tbody.innerHTML = '<tr><td colspan="3" class="text-center">No hay lotes asociados</td></tr>';
      } else {
        lotes.forEach(lote => {
          const tr = document.createElement('tr');
          tr.innerHTML = `
            <td>${lote.nombre}</td>
            <td>${lote.fechaVencimiento}</td>
            <td>${lote.stockLote}</td>
          `;
          tbody.appendChild(tr);
        });
      }
      // Por si acaso, también limpia luego de abrir (ej: modal persistente)
      setTimeout(() => {
        eliminarBackdrops();
      }, 500);

      // Mostrar modal usando la instancia única
      modalInstance.show();


    } catch (error) {
      console.error(error);
      alert('Error al cargar detalles del producto');
    }
  }