const estadoDiv = document.getElementById('estado');

function mostrarEstado(mostrar, texto = 'Procesando...') {
    estadoDiv.textContent = texto;
    estadoDiv.className = mostrar ? 'estado-visible' : 'estado-oculto';
}

// Función reutilizable para Unir PDF e Imágenes a PDF
async function procesarMultiple(endpoint, inputId, nombreDescarga) {
    const input = document.getElementById(inputId);
    if (input.files.length === 0) {
        alert('Por favor, seleccioná al menos un archivo.');
        return;
    }

    const formData = new FormData();
    for (const archivo of input.files) {
        formData.append('archivos', archivo);
    }

    await enviarYDescargar(endpoint, formData, nombreDescarga);
}

// Función para Dividir / Extraer página
async function procesarDividir() {
    const input = document.getElementById('inputDividir');
    const pagina = document.getElementById('numPagina').value;

    if (input.files.length === 0) {
        alert('Seleccioná un archivo PDF.');
        return;
    }

    const formData = new FormData();
    formData.append('archivo', input.files[0]);
    formData.append('pagina', pagina);

    await enviarYDescargar('/api/pdf/dividir', formData, `pagina_${pagina}.pdf`);
}

// Envía el FormData a Spring Boot y fuerza la descarga del Blob recibido
async function enviarYDescargar(url, formData, nombreArchivo) {
    mostrarEstado(true, 'Procesando documento en el servidor...');
    try {
        const respuesta = await fetch(url, {
            method: 'POST',
            body: formData
        });

        if (!respuesta.ok) {
            throw new Error('Error en el servidor al procesar el PDF.');
        }

        const blob = await respuesta.blob();
        const urlDescarga = window.URL.createObjectURL(blob);
        const enlace = document.createElement('a');
        enlace.href = urlDescarga;
        enlace.download = nombreArchivo;
        document.body.appendChild(enlace);
        enlace.click();
        enlace.remove();
        window.URL.revokeObjectURL(urlDescarga);
    } catch (error) {
        alert('Ocurrió un error: ' + error.message);
    } finally {
        mostrarEstado(false);
    }
}
