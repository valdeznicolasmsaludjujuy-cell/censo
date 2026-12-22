import { getSession, renewSession } from "@/lib/auth";

export const API_URL = import.meta.env["VITE_API_URL"] ?? "http://localhost:8080/api";

export interface ApiErrorBody {
  status: number;
  mensaje: string;
  campos?: Record<string, string> | null;
  timestamp?: string;
}

export class ApiError extends Error {
  readonly status: number;
  readonly campos: Record<string, string> | null;

  constructor(body: ApiErrorBody) {
    super(body.mensaje);
    this.name = "ApiError";
    this.status = body.status;
    this.campos = body.campos ?? null;
  }
}

function sessionUnavailable(path: string): never {
  console.warn("[api] no se pudo renovar la sesión al llamar", path);
  throw new ApiError({
    status: 401,
    mensaje: "No se pudo renovar la sesión. Reintentá la operación.",
    campos: null,
  });
}

function authHeaders(token: string, options: RequestInit): HeadersInit {
  return {
    "Content-Type": "application/json",
    Authorization: `Bearer ${token}`,
    ...(options.headers ?? {}),
  };
}

export async function apiRequest<T>(path: string, options: RequestInit = {}): Promise<T> {
  const renewed = await renewSession(false);
  const currentToken = renewed?.token ?? getSession()?.token;
  if (!currentToken) return sessionUnavailable(path);

  let response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: authHeaders(currentToken, options),
  });

  // Si el token venció entre la renovación y la llamada, lo renovamos y repetimos una vez.
  if (response.status === 401) {
    const retryToken = (await renewSession(true))?.token;
    if (!retryToken || retryToken === currentToken) return sessionUnavailable(path);
    response = await fetch(`${API_URL}${path}`, {
      ...options,
      headers: authHeaders(retryToken, options),
    });
  }

  if (response.status === 401) return sessionUnavailable(path);

  if (response.status === 204) return undefined as T;

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  if (!response.ok) {
    throw new ApiError(
      (data as ApiErrorBody | null) ?? {
        status: response.status,
        mensaje: response.statusText || "Error inesperado del servidor",
      },
    );
  }

  return data as T;
}

export interface Persona {
  idPersona: number;
  apellidoNombre: string;
  dni?: string | null;
  cuil?: string | null;
  sexo?: string | null;
  fechaNacimiento?: string | null;
  titulo?: string | null;
  createdAt?: string;
  updatedAt?: string;
}

export interface PersonaRequest {
  apellidoNombre: string;
  dni?: string | undefined;
  cuil?: string | undefined;
  sexo?: string | undefined;
  fechaNacimiento?: string | undefined;
  titulo?: string | undefined;
  legajo?: LegajoRequest | undefined;
  novedad?: NovedadRequest | undefined;
  novedades?: NovedadRequest[] | undefined;
}

export interface AdicionalCatalogo {
  idAdicional: number;
  descripcion: string;
  estado: boolean;
}

export interface TipoAdicionalCatalogo {
  idTipoAdicional: number;
  adicional: AdicionalCatalogo;
  descripcion: string;
  estado: boolean;
}

export interface LegajoAdicionalRequest {
  idAdicional: number;
  idTipoAdicional?: number | undefined;
}

export interface LegajoAdicional {
  id: number;
  adicional: AdicionalCatalogo;
  tipoAdicional?: TipoAdicionalCatalogo | null;
}

export interface LegajoRequest {
  afectado?: boolean | undefined;
  controlado?: boolean | undefined;
  idUdo?: number | undefined;
  idSecretaria?: number | undefined;
  idDireccion?: number | undefined;
  idUnidad?: number | undefined;
  idSector?: number | undefined;
  idRelacionLaboral?: number | undefined;
  idCategoria?: number | undefined;
  idAgrupamiento?: number | undefined;
  idFuncion?: number | undefined;
  idDependencia?: number | undefined;
  idTitulo?: number | undefined;
  fechaDesde?: string | undefined;
  fechaHasta?: string | undefined;
  adicionales?: LegajoAdicionalRequest[] | undefined;
}

export interface NovedadRequest {
  idNovedad?: number | undefined;
  idTipoNovedad: number;
  fechaDesde: string;
  fechaHasta: string;
  observaciones?: string | undefined;
}

export interface NovedadResponse {
  idNovedad: number;
  idTipoNovedad: number;
  tipoNovedad: string;
  fechaDesde: string;
  fechaHasta: string;
  dias: number | null;
  observaciones?: string | null;
}

export interface Legajo {
  idLegajo: number;
  persona: { idPersona: number };
  fechaDesde?: string | null;
  fechaHasta?: string | null;
  afectado: boolean;
  controlado: boolean;
  controladoAt?: string | null;
  udo?: Udo | null;
  udoAnterior?: Udo | null;
  secretaria?: Secretaria | null;
  direccion?: Direccion | null;
  unidad?: UnidadOrganizativa | null;
  sector?: Sector | null;
  relacionLaboral?: { idRelacionLaboral: number; descripcion: string } | null;
  categoria?: Categoria | null;
  agrupamiento?: { idAgrupamiento: number; descripcion: string } | null;
  funcion?: { idFuncion: number; descripcion: string } | null;
  dependenciaRef?: { idDependencia: number } | null;
  titulo?: { idTitulo: number; descripcion: string } | null;
  adicionales?: LegajoAdicional[] | null;
}

export interface TrasladoUdo {
  idTraslado: number;
  idLegajo: number;
  idPersona: number;
  apellidoNombre: string;
  dni?: string | null;
  idUdoAnterior: number;
  udoAnterior: string;
  idUdoActual: number;
  udoActual: string;
  estado: "PENDIENTE" | "ACEPTADO" | "RECHAZADO";
  solicitadoAt: string;
}

export const personasApi = {
  list: () => apiRequest<Persona[]>("/personas"),
  getById: (id: number) => apiRequest<Persona>(`/personas/${id}`),
  getByDni: (dni: string) => apiRequest<Persona>(`/personas/dni/${dni}`),
  getLegajo: (id: number) => apiRequest<Legajo | undefined>(`/legajos/persona/${id}`),
  listLegajos: () => apiRequest<Legajo[]>("/legajos"),
  listNovedades: (id: number) => apiRequest<NovedadResponse[]>(`/novedades/persona/${id}`),
  create: (data: PersonaRequest) =>
    apiRequest<Persona>("/personas", { method: "POST", body: JSON.stringify(data) }),
  update: (id: number, data: PersonaRequest) =>
    apiRequest<Persona>(`/personas/${id}`, { method: "PUT", body: JSON.stringify(data) }),
  setControlado: (id: number, controlado: boolean) =>
    apiRequest<Legajo>(`/personas/${id}/controlado`, {
      method: "PATCH",
      body: JSON.stringify({ controlado }),
    }),
  remove: (id: number) => apiRequest<void>(`/personas/${id}`, { method: "DELETE" }),
};

export const trasladosUdoApi = {
  listPending: () => apiRequest<TrasladoUdo[]>("/legajos/traslados/pendientes"),
  request: (idPersona: number, idUdoDestino: number) =>
    apiRequest<TrasladoUdo>(`/legajos/traslados/persona/${idPersona}`, {
      method: "POST",
      body: JSON.stringify({ idUdoDestino, afectado: true }),
    }),
  decide: (idTraslado: number, aceptado: boolean) =>
    apiRequest<TrasladoUdo>(`/legajos/traslados/${idTraslado}/decision`, {
      method: "POST",
      body: JSON.stringify({ aceptado }),
    }),
};

export interface Usuario {
  idUsuario: number;
  username: string;
  apellidoNombre: string;
  enabled: boolean;
  mustChangePassword: boolean;
  idUdo?: number | null;
  udoDescripcion?: string | null;
  todasUdos: boolean;
  roles: string[];
}

export interface UsuarioRequest {
  username: string;
  apellidoNombre: string;
  password?: string | undefined;
  enabled: boolean;
  mustChangePassword: boolean;
  idUdo?: number | undefined;
  todasUdos?: boolean | undefined;
  roles: string[];
}

export interface Rol {
  idRol: number;
  codigo: string;
  nombre: string;
  descripcion: string;
  permisos: string[];
}

export interface Permiso {
  codigo: string;
  descripcion: string;
}

export const adminApi = {
  usuarios: {
    list: () => apiRequest<Usuario[]>("/admin/usuarios"),
    getById: (id: number) => apiRequest<Usuario>(`/admin/usuarios/${id}`),
    create: (data: UsuarioRequest) =>
      apiRequest<Usuario>("/admin/usuarios", { method: "POST", body: JSON.stringify(data) }),
    update: (id: number, data: UsuarioRequest) =>
      apiRequest<Usuario>(`/admin/usuarios/${id}`, { method: "PUT", body: JSON.stringify(data) }),
    remove: (id: number) => apiRequest<void>(`/admin/usuarios/${id}`, { method: "DELETE" }),
  },
  roles: {
    list: () => apiRequest<Rol[]>("/admin/roles"),
  },
  permisos: {
    list: () => apiRequest<Permiso[]>("/admin/permisos"),
  },
};

// Generic catalog
export interface Catalogo {
  id: number;
  descripcion: string;
  estado: boolean;
  [k: string]: unknown;
}
export interface CatalogoRequest {
  descripcion: string;
  estado: boolean;
}
export interface Escalafon {
  idEscalafon: number;
  descripcion: string;
  estado: boolean;
  createdAt?: string | undefined;
}

function catalogApi(base: string, idField: string) {
  return {
    list: () => apiRequest<Array<Record<string, unknown>>>(base),
    create: (data: CatalogoRequest) =>
      apiRequest<Record<string, unknown>>(base, { method: "POST", body: JSON.stringify(data) }),
    update: (id: number, data: CatalogoRequest) =>
      apiRequest<Record<string, unknown>>(`${base}/${id}`, {
        method: "PUT",
        body: JSON.stringify(data),
      }),
    remove: (id: number) => apiRequest<void>(`${base}/${id}`, { method: "DELETE" }),
    idField,
  };
}

export const agrupamientosApi = catalogApi("/agrupamientos", "idAgrupamiento");
export const escalafonesApi = catalogApi("/escalafones", "idEscalafon");
export const funcionesApi = catalogApi("/funciones", "idFuncion");
export const relacionesLaboralesApi = catalogApi("/relaciones-laborales", "idRelacionLaboral");
export const tiposNovedadApi = catalogApi("/tipos-novedad", "idTipoNovedad");
export const titulosApi = catalogApi("/titulos", "idTitulo");
export const adicionalesApi = catalogApi("/adicionales", "idAdicional");

export const tiposAdicionalesApi = {
  list: () => apiRequest<TipoAdicionalCatalogo[]>("/tipos-adicionales"),
  create: (data: { idAdicional: number; descripcion: string; estado: boolean }) =>
    apiRequest<TipoAdicionalCatalogo>("/tipos-adicionales", {
      method: "POST",
      body: JSON.stringify(data),
    }),
  update: (id: number, data: { idAdicional: number; descripcion: string; estado: boolean }) =>
    apiRequest<TipoAdicionalCatalogo>(`/tipos-adicionales/${id}`, {
      method: "PUT",
      body: JSON.stringify(data),
    }),
  remove: (id: number) => apiRequest<void>(`/tipos-adicionales/${id}`, { method: "DELETE" }),
};

export interface Udo {
  idUdo: number;
  codigo: string;
  descripcion: string;
  estado: boolean;
}
export interface UdoRequest {
  codigo: string;
  descripcion: string;
  estado: boolean;
}
export const udosApi = {
  list: () => apiRequest<Udo[]>("/udos"),
  listTransferDestinations: () => apiRequest<Udo[]>("/udos/destinos-traslado"),
  create: (data: UdoRequest) =>
    apiRequest<Udo>("/udos", { method: "POST", body: JSON.stringify(data) }),
  update: (id: number, data: UdoRequest) =>
    apiRequest<Udo>(`/udos/${id}`, { method: "PUT", body: JSON.stringify(data) }),
  remove: (id: number) => apiRequest<void>(`/udos/${id}`, { method: "DELETE" }),
};

export interface Secretaria {
  idSecretaria: number;
  nombre: string;
  estado: boolean;
  udo?: Udo;
}
export interface SecretariaRequest {
  idUdo: number;
  nombre: string;
  estado: boolean;
}
export const secretariasApi = {
  list: (idUdo?: number) =>
    apiRequest<Secretaria[]>(`/secretarias${idUdo ? `?idUdo=${idUdo}` : ""}`),
  create: (data: SecretariaRequest) =>
    apiRequest<Secretaria>("/secretarias", { method: "POST", body: JSON.stringify(data) }),
  update: (id: number, data: SecretariaRequest) =>
    apiRequest<Secretaria>(`/secretarias/${id}`, { method: "PUT", body: JSON.stringify(data) }),
  remove: (id: number) => apiRequest<void>(`/secretarias/${id}`, { method: "DELETE" }),
};

export interface Direccion {
  idDireccion: number;
  nombre: string;
  estado: boolean;
  secretaria?: Secretaria;
}
export interface DireccionRequest {
  idSecretaria: number;
  nombre: string;
  estado: boolean;
}
export const direccionesApi = {
  list: (idSecretaria?: number) =>
    apiRequest<Direccion[]>(`/direcciones${idSecretaria ? `?idSecretaria=${idSecretaria}` : ""}`),
  create: (data: DireccionRequest) =>
    apiRequest<Direccion>("/direcciones", { method: "POST", body: JSON.stringify(data) }),
  update: (id: number, data: DireccionRequest) =>
    apiRequest<Direccion>(`/direcciones/${id}`, { method: "PUT", body: JSON.stringify(data) }),
  remove: (id: number) => apiRequest<void>(`/direcciones/${id}`, { method: "DELETE" }),
};

export interface UnidadOrganizativa {
  idUnidad: number;
  nombre: string;
  tipo: string;
  estado: boolean;
  direccion?: Direccion;
}
export interface UnidadOrganizativaRequest {
  idDireccion: number;
  nombre: string;
  tipo: string;
  estado: boolean;
}
export const unidadesApi = {
  list: (idDireccion?: number) =>
    apiRequest<UnidadOrganizativa[]>(
      `/unidades${idDireccion ? `?idDireccion=${idDireccion}` : ""}`,
    ),
  create: (data: UnidadOrganizativaRequest) =>
    apiRequest<UnidadOrganizativa>("/unidades", { method: "POST", body: JSON.stringify(data) }),
  update: (id: number, data: UnidadOrganizativaRequest) =>
    apiRequest<UnidadOrganizativa>(`/unidades/${id}`, {
      method: "PUT",
      body: JSON.stringify(data),
    }),
  remove: (id: number) => apiRequest<void>(`/unidades/${id}`, { method: "DELETE" }),
};

export interface Sector {
  idSector: number;
  nombre: string;
  estado: boolean;
  unidad?: UnidadOrganizativa;
}
export interface SectorRequest {
  idUnidad: number;
  nombre: string;
  estado: boolean;
}
export const sectoresApi = {
  list: (idUnidad?: number) =>
    apiRequest<Sector[]>(`/sectores${idUnidad ? `?idUnidad=${idUnidad}` : ""}`),
  create: (data: SectorRequest) =>
    apiRequest<Sector>("/sectores", { method: "POST", body: JSON.stringify(data) }),
  update: (id: number, data: SectorRequest) =>
    apiRequest<Sector>(`/sectores/${id}`, { method: "PUT", body: JSON.stringify(data) }),
  remove: (id: number) => apiRequest<void>(`/sectores/${id}`, { method: "DELETE" }),
};

export interface Dependencia {
  idDependencia: number;
  codigo?: string;
  descripcion: string;
  estado: boolean;
  udo?: Udo;
}
export interface DependenciaRequest {
  codigo?: string;
  descripcion: string;
  idUdo: number;
  estado: boolean;
}
export const dependenciasApi = {
  list: () => apiRequest<Dependencia[]>("/dependencias"),
  create: (data: DependenciaRequest) =>
    apiRequest<Dependencia>("/dependencias", { method: "POST", body: JSON.stringify(data) }),
  update: (id: number, data: DependenciaRequest) =>
    apiRequest<Dependencia>(`/dependencias/${id}`, { method: "PUT", body: JSON.stringify(data) }),
  remove: (id: number) => apiRequest<void>(`/dependencias/${id}`, { method: "DELETE" }),
};

export interface Categoria {
  idCategoria: number;
  descripcion: string;
  estado: boolean;
  escalafon?: { idEscalafon: number; descripcion: string };
}
export interface CategoriaRequest {
  idEscalafon: number;
  descripcion: string;
  estado: boolean;
}
export const categoriasApi = {
  list: () => apiRequest<Categoria[]>("/categorias"),
  create: (data: CategoriaRequest) =>
    apiRequest<Categoria>("/categorias", { method: "POST", body: JSON.stringify(data) }),
  update: (id: number, data: CategoriaRequest) =>
    apiRequest<Categoria>(`/categorias/${id}`, { method: "PUT", body: JSON.stringify(data) }),
  remove: (id: number) => apiRequest<void>(`/categorias/${id}`, { method: "DELETE" }),
};
