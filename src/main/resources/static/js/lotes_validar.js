
    function actualizarLote(id, loteId) {
        const selectLote = document.querySelector(`[name="producto[${id}].loteId"]`);
        const productoIdActual = carrito[id]?.productoId;

        // Verificar si ese lote ya ha sido seleccionado para el mismo producto
        for (const key in carrito) {
            if (
                key !== id &&  // No comparar con el mismo item
                carrito[key].productoId === productoIdActual &&  // Solo comparar con el mismo producto
                carrito[key].loteId === loteId &&  // Mismo lote
                loteId !== ""
            ) {
                // Mostrar mensaje flotante
                selectLote.setCustomValidity("Este lote ya ha sido seleccionado para este producto.");
                selectLote.reportValidity();

                // Limpiar selección
                selectLote.value = "";
                carrito[id].loteId = null;
                return;
            }
        }

        // Si no hay duplicado, limpiar errores y asignar lote
        selectLote.setCustomValidity("");
        carrito[id].loteId = loteId;
    }
