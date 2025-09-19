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