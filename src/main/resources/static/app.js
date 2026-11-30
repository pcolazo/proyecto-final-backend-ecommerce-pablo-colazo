/* TechLab - Frontend mínimo que consume la API REST (Spring Boot).
 * - Servido por Spring Boot (http://localhost:8080) usa rutas relativas: no necesita CORS.
 * - Abierto desde otro origen (Live Server, etc.) llama a http://localhost:8080 y usa la configuración CORS del backend. */
"use strict";

const ORIGEN_API = location.port === "8080" ? "" : "http://localhost:8080";
const API = ORIGEN_API + "/api";
const peso = new Intl.NumberFormat("es-AR", { style: "currency", currency: "ARS" });
const SIGUIENTES = {
    PENDIENTE: ["CONFIRMADO", "CANCELADO"],
    CONFIRMADO: ["ENVIADO", "CANCELADO"],
    ENVIADO: ["ENTREGADO"],
    ENTREGADO: [],
    CANCELADO: []
};

const estado = { usuarios: [], categorias: [], usuario: null, vista: "productos" };
const $vista = document.getElementById("vista");

/* ---------- utilidades ---------- */
function esc(valor) {
    return String(valor ?? "").replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}
function imagen(url) {
    if (!url) return "";
    return url.startsWith("/") ? ORIGEN_API + url : url;
}
function aviso(mensaje, tipo = "ok", detalles = []) {
    const div = document.createElement("div");
    div.className = "aviso " + tipo;
    div.innerHTML = esc(mensaje) + (detalles.length ? "<ul>" + detalles.map(d => "<li>" + esc(d) + "</li>").join("") + "</ul>" : "");
    document.getElementById("avisos").appendChild(div);
    setTimeout(() => div.remove(), tipo === "error" ? 7000 : 3500);
}

/** Llama a la API. Si responde con error lanza un Error con el mensaje que mandó el backend. */
async function api(ruta, opciones = {}) {
    const config = { method: opciones.method || "GET", headers: {} };
    if (opciones.body !== undefined) {
        config.headers["Content-Type"] = "application/json";
        config.body = JSON.stringify(opciones.body);
    }
    let respuesta;
    try {
        respuesta = await fetch(API + ruta, config);
    } catch (e) {
        throw new Error("No se pudo conectar con la API. ¿Está el backend corriendo en " + (ORIGEN_API || location.origin) + "?");
    }
    if (respuesta.status === 204) return null;
    let datos = null;
    try { datos = await respuesta.json(); } catch (e) { /* sin cuerpo */ }
    if (!respuesta.ok) {
        const error = new Error(datos && datos.message ? datos.message : "Error " + respuesta.status);
        error.detalles = datos && datos.detalles ? datos.detalles : [];
        error.status = respuesta.status;
        throw error;
    }
    return datos;
}

/** Ejecuta una acción mostrando los errores como avisos en vez de romper la pantalla. */
async function intentar(accion) {
    try { return await accion(); }
    catch (e) { aviso(e.message, "error", e.detalles || []); return undefined; }
}

function requiereUsuario() {
    if (estado.usuario) return true;
    $vista.innerHTML = '<div class="panel vacio">Elegí un usuario en la parte superior para usar esta opción.</div>';
    return false;
}

/* ---------- inicio y menú ---------- */
async function iniciar() {
    document.getElementById("menu").addEventListener("click", e => {
        const boton = e.target.closest("button[data-vista]");
        if (boton) irA(boton.dataset.vista);
    });
    document.getElementById("selUsuario").addEventListener("change", e => {
        estado.usuario = estado.usuarios.find(u => String(u.id) === e.target.value) || null;
        try { sessionStorage.setItem("usuarioId", e.target.value); } catch (_) { /* ignorar */ }
        actualizarBadge();
        irA(estado.vista === "salir" ? "productos" : estado.vista);
    });
    await recargarUsuarios();
    await recargarCategorias();
    irA("productos");
}

async function recargarUsuarios() {
    const usuarios = await intentar(() => api("/usuarios"));
    estado.usuarios = usuarios || [];
    let guardado = null;
    try { guardado = sessionStorage.getItem("usuarioId"); } catch (_) { /* ignorar */ }
    const sel = document.getElementById("selUsuario");
    sel.innerHTML = '<option value="">-- sin sesión --</option>' +
        estado.usuarios.map(u => `<option value="${u.id}">${esc(u.nombre)} (${esc(u.rol)})</option>`).join("");
    const actual = estado.usuarios.find(u => String(u.id) === String(guardado)) || null;
    estado.usuario = actual;
    sel.value = actual ? String(actual.id) : "";
    actualizarBadge();
}

async function recargarCategorias() {
    estado.categorias = (await intentar(() => api("/categorias"))) || [];
}

async function actualizarBadge() {
    const badge = document.getElementById("badgeCarrito");
    if (!estado.usuario) { badge.hidden = true; return; }
    try {
        const carrito = await api(`/usuarios/${estado.usuario.id}/carrito`);
        badge.textContent = carrito.cantidadItems;
        badge.hidden = carrito.cantidadItems === 0;
    } catch (e) { badge.hidden = true; }
}

function irA(vista) {
    if (vista === "salir") {
        estado.usuario = null;
        document.getElementById("selUsuario").value = "";
        try { sessionStorage.removeItem("usuarioId"); } catch (_) { /* ignorar */ }
        actualizarBadge();
        aviso("Sesión finalizada. ¡Hasta pronto!");
        vista = "productos";
    }
    estado.vista = vista;
    document.querySelectorAll("#menu button[data-vista]").forEach(b => b.classList.toggle("activo", b.dataset.vista === vista));
    const vistas = { productos: vistaProductos, categorias: vistaCategorias, carrito: vistaCarrito,
                     pedido: vistaRealizarPedido, historial: vistaHistorial, admin: vistaAdmin };
    vistas[vista]();
}

/* ---------- 1) Productos ---------- */
async function vistaProductos(filtros = {}) {
    const opcionesCat = '<option value="">Todas las categorías</option>' +
        estado.categorias.map(c => `<option value="${c.id}" ${String(filtros.categoriaId) === String(c.id) ? "selected" : ""}>${esc(c.nombre)}</option>`).join("");
    $vista.innerHTML = `
        <h2>Gestión de productos</h2>
        <div class="panel barra-herramientas">
            <input id="fNombre" placeholder="Buscar por nombre" value="${esc(filtros.nombre || "")}">
            <select id="fCategoria">${opcionesCat}</select>
            <button class="btn" id="btnBuscar">Buscar</button>
            <button class="btn sec" id="btnRefrescar">Actualizar lista</button>
            <span style="flex:1"></span>
            <input id="fId" type="number" min="1" placeholder="ID">
            <button class="btn sec" id="btnPorId">Buscar por ID</button>
            <button class="btn ok" id="btnNuevo">+ Agregar producto</button>
        </div>
        <div id="formProducto"></div>
        <div id="listaProductos" class="grilla"><div class="vacio">Cargando...</div></div>`;

    document.getElementById("btnBuscar").onclick = () => vistaProductos({
        nombre: document.getElementById("fNombre").value, categoriaId: document.getElementById("fCategoria").value });
    document.getElementById("btnRefrescar").onclick = () => vistaProductos();
    document.getElementById("btnNuevo").onclick = () => formularioProducto();
    document.getElementById("btnPorId").onclick = async () => {
        const id = document.getElementById("fId").value;
        if (!id) { aviso("Ingresá un ID para buscar", "error"); return; }
        const p = await intentar(() => api("/productos/" + id));
        if (p) pintarProductos([p]);
        else document.getElementById("listaProductos").innerHTML = `<div class="vacio panel">No existe un producto con ID ${esc(id)}.</div>`;
    };

    const params = new URLSearchParams();
    if (filtros.nombre) params.set("nombre", filtros.nombre);
    if (filtros.categoriaId) params.set("categoriaId", filtros.categoriaId);
    const productos = await intentar(() => api("/productos" + (params.toString() ? "?" + params : "")));
    if (productos) pintarProductos(productos);
    else document.getElementById("listaProductos").innerHTML = '<div class="vacio panel">No se pudo cargar el catálogo.</div>';
}

function pintarProductos(productos) {
    const cont = document.getElementById("listaProductos");
    if (!productos.length) { cont.innerHTML = '<div class="vacio panel">No hay productos para mostrar.</div>'; return; }
    cont.innerHTML = productos.map(p => `
        <article class="tarjeta" data-id="${p.id}">
            ${p.imagenUrl ? `<img src="${esc(imagen(p.imagenUrl))}" alt="">` : ""}
            <strong>#${p.id} · ${esc(p.nombre)}</strong>
            <span><span class="chip">${esc(p.categoria)}</span></span>
            <small>${esc(p.descripcion || "")}</small>
            <span class="precio">${peso.format(p.precio)}</span>
            <span>Stock: ${p.stock} ${p.stockBajo ? '<span class="chip bajo">stock bajo</span>' : ""}</span>
            <div class="acciones">
                <input type="number" min="1" max="${Math.max(p.stock, 1)}" value="1" class="cant" aria-label="Cantidad">
                <button class="btn" data-acc="carrito" ${p.stock === 0 ? "disabled" : ""}>Agregar al carrito</button>
                <button class="btn sec" data-acc="editar">Editar</button>
                <button class="btn peligro" data-acc="eliminar">Eliminar</button>
            </div>
        </article>`).join("");
    cont.onclick = async e => {
        const boton = e.target.closest("button[data-acc]");
        if (!boton) return;
        const tarjeta = boton.closest(".tarjeta");
        const id = tarjeta.dataset.id;
        const producto = productos.find(x => String(x.id) === id);
        if (boton.dataset.acc === "carrito") {
            if (!requiereUsuarioAviso()) return;
            const cantidad = parseInt(tarjeta.querySelector(".cant").value, 10);
            const ok = await intentar(() => api(`/usuarios/${estado.usuario.id}/carrito/items`, { method: "POST", body: { productoId: Number(id), cantidad } }));
            if (ok) { aviso(`Agregado al carrito: ${producto.nombre}`); actualizarBadge(); }
        } else if (boton.dataset.acc === "editar") {
            formularioProducto(producto);
        } else if (boton.dataset.acc === "eliminar") {
            if (!confirm(`¿Eliminar "${producto.nombre}"?`)) return;
            const ok = await intentar(async () => { await api("/productos/" + id, { method: "DELETE" }); return true; });
            if (ok) { aviso("Producto eliminado"); vistaProductos(); }
        }
    };
}

function requiereUsuarioAviso() {
    if (!estado.usuario) { aviso("Primero elegí un usuario (arriba a la derecha)", "error"); return false; }
    return true;
}

function formularioProducto(p) {
    const editando = Boolean(p);
    const cont = document.getElementById("formProducto");
    cont.innerHTML = `
        <form class="panel" id="frmProducto">
            <h3>${editando ? "Actualizar producto #" + p.id : "Agregar producto"}</h3>
            <div class="formulario">
                <label>Nombre <input name="nombre" required maxlength="150" value="${esc(p?.nombre)}"></label>
                <label>Categoría <select name="categoriaId" required>
                    ${estado.categorias.map(c => `<option value="${c.id}" ${p && p.categoriaId === c.id ? "selected" : ""}>${esc(c.nombre)}</option>`).join("")}
                </select></label>
                <label>Precio <input name="precio" type="number" step="0.01" min="0.01" required value="${p ? p.precio : ""}"></label>
                <label>Stock <input name="stock" type="number" min="0" required value="${p ? p.stock : ""}"></label>
                <label>Stock mínimo (alerta) <input name="stockMinimo" type="number" min="0" value="${p ? p.stockMinimo : 5}"></label>
                <label>URL de imagen <input name="imagenUrl" maxlength="300" value="${esc(p?.imagenUrl)}"></label>
                <label class="ancho">Descripción <textarea name="descripcion" maxlength="500" rows="2">${esc(p?.descripcion)}</textarea></label>
            </div>
            <p><button class="btn ok" type="submit">Guardar</button>
               <button class="btn sec" type="button" id="btnCancelarForm">Cancelar</button></p>
        </form>`;
    document.getElementById("btnCancelarForm").onclick = () => { cont.innerHTML = ""; };
    document.getElementById("frmProducto").onsubmit = async e => {
        e.preventDefault();
        const f = new FormData(e.target);
        const cuerpo = {
            nombre: f.get("nombre"), descripcion: f.get("descripcion"), precio: Number(f.get("precio")),
            stock: Number(f.get("stock")), stockMinimo: f.get("stockMinimo") === "" ? null : Number(f.get("stockMinimo")),
            imagenUrl: f.get("imagenUrl") || null, categoriaId: Number(f.get("categoriaId"))
        };
        const ok = await intentar(() => editando
            ? api("/productos/" + p.id, { method: "PUT", body: cuerpo })
            : api("/productos", { method: "POST", body: cuerpo }));
        if (ok) { aviso(editando ? "Producto actualizado" : "Producto creado"); vistaProductos(); }
    };
    cont.scrollIntoView({ behavior: "smooth" });
}

/* ---------- 2) Categorías ---------- */
async function vistaCategorias() {
    await recargarCategorias();
    $vista.innerHTML = `
        <h2>Gestión de categorías</h2>
        <form class="panel barra-herramientas" id="frmCategoria">
            <input name="nombre" placeholder="Nombre" required maxlength="80">
            <input name="descripcion" placeholder="Descripción" maxlength="255" style="flex:1">
            <button class="btn ok" type="submit">+ Agregar categoría</button>
        </form>
        <table><thead><tr><th>ID</th><th>Nombre</th><th>Descripción</th><th></th></tr></thead>
        <tbody>${estado.categorias.map(c => `
            <tr data-id="${c.id}"><td>${c.id}</td><td>${esc(c.nombre)}</td><td>${esc(c.descripcion || "")}</td>
            <td class="num"><button class="btn sec" data-acc="editar">Editar</button>
                <button class="btn peligro" data-acc="eliminar">Eliminar</button></td></tr>`).join("")}
        </tbody></table>`;
    document.getElementById("frmCategoria").onsubmit = async e => {
        e.preventDefault();
        const f = new FormData(e.target);
        const ok = await intentar(() => api("/categorias", { method: "POST", body: { nombre: f.get("nombre"), descripcion: f.get("descripcion") } }));
        if (ok) { aviso("Categoría creada"); vistaCategorias(); }
    };
    $vista.querySelector("tbody").onclick = async e => {
        const boton = e.target.closest("button[data-acc]");
        if (!boton) return;
        const id = boton.closest("tr").dataset.id;
        const cat = estado.categorias.find(c => String(c.id) === id);
        if (boton.dataset.acc === "editar") {
            const nombre = prompt("Nuevo nombre", cat.nombre);
            if (nombre === null) return;
            const descripcion = prompt("Nueva descripción", cat.descripcion || "");
            if (descripcion === null) return;
            const ok = await intentar(() => api("/categorias/" + id, { method: "PUT", body: { nombre, descripcion } }));
            if (ok) { aviso("Categoría actualizada"); vistaCategorias(); }
        } else {
            if (!confirm(`¿Eliminar la categoría "${cat.nombre}"?`)) return;
            const ok = await intentar(async () => { await api("/categorias/" + id, { method: "DELETE" }); return true; });
            if (ok) { aviso("Categoría eliminada"); vistaCategorias(); }
        }
    };
}

/* ---------- 3) Carrito ---------- */
async function vistaCarrito() {
    if (!requiereUsuario()) return;
    const carrito = await intentar(() => api(`/usuarios/${estado.usuario.id}/carrito`));
    if (!carrito) return;
    actualizarBadge();
    if (!carrito.items.length) {
        $vista.innerHTML = '<h2>Carrito de compras</h2><div class="panel vacio">Tu carrito está vacío. Agregá productos desde "Gestionar Productos".</div>';
        return;
    }
    $vista.innerHTML = `
        <h2>Carrito de compras de ${esc(estado.usuario.nombre)}</h2>
        <table><thead><tr><th>Producto</th><th class="num">Precio</th><th>Cantidad</th><th class="num">Subtotal</th><th></th></tr></thead>
        <tbody>${carrito.items.map(i => `
            <tr data-id="${i.productoId}"><td>${esc(i.producto)}<br><small>Stock disponible: ${i.stockDisponible}</small></td>
            <td class="num">${peso.format(i.precioUnitario)}</td>
            <td><input type="number" min="1" value="${i.cantidad}" class="cant"></td>
            <td class="num">${peso.format(i.subtotal)}</td>
            <td class="num"><button class="btn sec" data-acc="actualizar">Actualizar</button>
                <button class="btn peligro" data-acc="quitar">Quitar</button></td></tr>`).join("")}
        </tbody>
        <tfoot><tr><th colspan="3" class="num">Total</th><th class="num">${peso.format(carrito.total)}</th><th></th></tr></tfoot></table>
        <p><button class="btn ok" id="btnIrPedido">Realizar pedido</button>
           <button class="btn peligro" id="btnVaciar">Vaciar carrito</button></p>`;
    $vista.querySelector("tbody").onclick = async e => {
        const boton = e.target.closest("button[data-acc]");
        if (!boton) return;
        const fila = boton.closest("tr");
        const id = fila.dataset.id;
        const base = `/usuarios/${estado.usuario.id}/carrito/items/${id}`;
        const ok = await intentar(() => boton.dataset.acc === "quitar"
            ? api(base, { method: "DELETE" })
            : api(base, { method: "PUT", body: { cantidad: parseInt(fila.querySelector(".cant").value, 10) } }));
        if (ok) vistaCarrito();
    };
    document.getElementById("btnIrPedido").onclick = () => irA("pedido");
    document.getElementById("btnVaciar").onclick = async () => {
        if (!confirm("¿Vaciar el carrito?")) return;
        const ok = await intentar(() => api(`/usuarios/${estado.usuario.id}/carrito`, { method: "DELETE" }));
        if (ok) vistaCarrito();
    };
}

/* ---------- 4) Realizar pedido ---------- */
async function vistaRealizarPedido() {
    if (!requiereUsuario()) return;
    const carrito = await intentar(() => api(`/usuarios/${estado.usuario.id}/carrito`));
    if (!carrito) return;
    if (!carrito.items.length) {
        $vista.innerHTML = '<h2>Realizar pedido</h2><div class="panel vacio">No hay productos en el carrito para pedir.</div>';
        return;
    }
    $vista.innerHTML = `
        <h2>Confirmar pedido</h2>
        <div class="panel">
            <ul>${carrito.items.map(i => `<li>${i.cantidad} × ${esc(i.producto)} — ${peso.format(i.subtotal)}</li>`).join("")}</ul>
            <p><strong>Total: ${peso.format(carrito.total)}</strong></p>
            <button class="btn ok" id="btnConfirmar">Confirmar pedido</button>
            <button class="btn sec" id="btnVolver">Volver al carrito</button>
        </div>`;
    document.getElementById("btnVolver").onclick = () => irA("carrito");
    document.getElementById("btnConfirmar").onclick = async () => {
        const pedido = await intentar(() => api(`/usuarios/${estado.usuario.id}/carrito/checkout`, { method: "POST" }));
        if (!pedido) return;
        actualizarBadge();
        $vista.innerHTML = `<h2>¡Pedido registrado!</h2><div class="panel">
            <p>Pedido <strong>#${pedido.id}</strong> en estado <span class="chip ${pedido.estado}">${pedido.estado}</span>.
            Total: <strong>${peso.format(pedido.total)}</strong>.</p>
            <button class="btn" id="btnHist">Ver historial</button></div>`;
        document.getElementById("btnHist").onclick = () => irA("historial");
    };
}

/* ---------- 5) Historial ---------- */
function tarjetaPedido(p, { admin = false } = {}) {
    const siguientes = SIGUIENTES[p.estado];
    const acciones = admin
        ? siguientes.map(s => `<button class="btn ${s === "CANCELADO" ? "peligro" : "sec"}" data-estado="${s}">${s}</button>`).join(" ")
        : (siguientes.includes("CANCELADO") ? '<button class="btn peligro" data-estado="CANCELADO">Cancelar pedido</button>' : "");
    return `
        <div class="pedido" data-id="${p.id}">
            <header><strong>Pedido #${p.id}</strong>
                <span>${new Date(p.fecha).toLocaleString("es-AR")}</span>
                <span class="chip ${p.estado}">${p.estado}</span>
                ${admin ? `<span>${esc(p.usuario)}</span>` : ""}
                <strong>${peso.format(p.total)}</strong></header>
            <ul>${p.lineas.map(l => `<li>${l.cantidad} × ${esc(l.producto)} (${peso.format(l.precioUnitario)} c/u)</li>`).join("")}</ul>
            <div>${acciones}</div>
        </div>`;
}

function engancharCambioEstado(contenedor, recargar) {
    contenedor.onclick = async e => {
        const boton = e.target.closest("button[data-estado]");
        if (!boton) return;
        const id = boton.closest(".pedido").dataset.id;
        const ok = await intentar(() => api(`/pedidos/${id}/estado`, { method: "PATCH", body: { estado: boton.dataset.estado } }));
        if (ok) { aviso(`Pedido #${id} ahora está ${ok.estado}`); recargar(); }
    };
}

async function vistaHistorial() {
    if (!requiereUsuario()) return;
    const pedidos = await intentar(() => api(`/usuarios/${estado.usuario.id}/pedidos`));
    if (!pedidos) return;
    $vista.innerHTML = `<h2>Historial de pedidos de ${esc(estado.usuario.nombre)}</h2>` +
        (pedidos.length ? '<div id="listaPedidos">' + pedidos.map(p => tarjetaPedido(p)).join("") + "</div>"
                        : '<div class="panel vacio">Todavía no realizaste pedidos.</div>');
    const lista = document.getElementById("listaPedidos");
    if (lista) engancharCambioEstado(lista, vistaHistorial);
}

/* ---------- 6) Administración ---------- */
async function vistaAdmin(filtroEstado = "") {
    await recargarUsuarios();
    const [bajos, pedidos] = await Promise.all([
        intentar(() => api("/productos/stock-bajo")),
        intentar(() => api("/pedidos" + (filtroEstado ? "?estado=" + filtroEstado : "")))
    ]);
    $vista.innerHTML = `
        <h2>Administración</h2>
        <h3>Usuarios</h3>
        <form class="panel barra-herramientas" id="frmUsuario">
            <input name="nombre" placeholder="Nombre" required>
            <input name="email" type="email" placeholder="Email" required>
            <select name="rol"><option>CLIENTE</option><option>ADMIN</option></select>
            <button class="btn ok" type="submit">+ Agregar usuario</button>
        </form>
        <table><thead><tr><th>ID</th><th>Nombre</th><th>Email</th><th>Rol</th></tr></thead><tbody>
        ${estado.usuarios.map(u => `<tr><td>${u.id}</td><td>${esc(u.nombre)}</td><td>${esc(u.email)}</td><td>${esc(u.rol)}</td></tr>`).join("")}
        </tbody></table>

        <h3>Alertas de stock bajo</h3>
        ${bajos && bajos.length ? `<table><thead><tr><th>Producto</th><th class="num">Stock</th><th class="num">Mínimo</th><th>Ajustar stock</th></tr></thead>
            <tbody id="tbBajos">${bajos.map(p => `<tr data-id="${p.id}"><td>${esc(p.nombre)}</td><td class="num">${p.stock}</td><td class="num">${p.stockMinimo}</td>
            <td><input type="number" min="0" value="${p.stock}" class="cant"> <button class="btn sec" data-acc="stock">Guardar</button></td></tr>`).join("")}</tbody></table>`
            : '<div class="panel vacio">Ningún producto está en nivel mínimo de stock.</div>'}

        <h3>Pedidos (gestión de estado)</h3>
        <div class="barra-herramientas"><label>Filtrar por estado
            <select id="fEstado"><option value="">Todos</option>
            ${Object.keys(SIGUIENTES).map(s => `<option ${s === filtroEstado ? "selected" : ""}>${s}</option>`).join("")}</select></label></div>
        <div id="listaPedidosAdmin">${pedidos && pedidos.length ? pedidos.map(p => tarjetaPedido(p, { admin: true })).join("") : '<div class="panel vacio">No hay pedidos.</div>'}</div>`;

    document.getElementById("frmUsuario").onsubmit = async e => {
        e.preventDefault();
        const f = new FormData(e.target);
        const ok = await intentar(() => api("/usuarios", { method: "POST", body: { nombre: f.get("nombre"), email: f.get("email"), rol: f.get("rol") } }));
        if (ok) { aviso("Usuario creado"); vistaAdmin(filtroEstado); }
    };
    const tb = document.getElementById("tbBajos");
    if (tb) tb.onclick = async e => {
        const boton = e.target.closest("button[data-acc='stock']");
        if (!boton) return;
        const fila = boton.closest("tr");
        const stock = parseInt(fila.querySelector(".cant").value, 10);
        const ok = await intentar(() => api(`/productos/${fila.dataset.id}/stock`, { method: "PATCH", body: { stock } }));
        if (ok) { aviso("Stock actualizado"); vistaAdmin(filtroEstado); }
    };
    document.getElementById("fEstado").onchange = e => vistaAdmin(e.target.value);
    engancharCambioEstado(document.getElementById("listaPedidosAdmin"), () => vistaAdmin(filtroEstado));
}

iniciar();
