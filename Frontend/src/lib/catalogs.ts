import {
  agrupamientosApi,
  adicionalesApi,
  categoriasApi,
  dependenciasApi,
  direccionesApi,
  escalafonesApi,
  funcionesApi,
  relacionesLaboralesApi,
  secretariasApi,
  sectoresApi,
  tiposNovedadApi,
  tiposAdicionalesApi,
  titulosApi,
  udosApi,
  unidadesApi,
  type CatalogoRequest,
} from "@/lib/api";

export type RawRecord = Record<string, unknown>;
export type FormValues = Record<string, string | boolean>;
export type SelectOption = { value: string; label: string };

export function compareSpanish(a: string, b: string): number {
  return a.localeCompare(b, "es", { sensitivity: "base", numeric: true });
}

export function sortSelectOptions<T extends SelectOption>(options: readonly T[]): T[] {
  return [...options].sort((a, b) => compareSpanish(a.label, b.label));
}

export type CatalogField = {
  name: string;
  label: string;
  kind: "text" | "select" | "boolean";
  required?: boolean;
  placeholder?: string;
  options?: SelectOption[];
};

export type References = {
  udos: SelectOption[];
  secretarias: SelectOption[];
  direcciones: SelectOption[];
  unidades: SelectOption[];
  escalafones: SelectOption[];
  adicionales: SelectOption[];
};

export const EMPTY_REFERENCES: References = {
  udos: [],
  secretarias: [],
  direcciones: [],
  unidades: [],
  escalafones: [],
  adicionales: [],
};

export type CatalogItem = {
  id: number;
  nombre: string;
  codigo: string;
  descripcion: string;
  estado: boolean;
  raw: RawRecord;
};

export type CatalogConfig = {
  key: string;
  label: string;
  singular: string;
  group: "estructura" | "catalogos";
  idField: string;
  api: {
    list: () => Promise<readonly unknown[]>;
    create: (data: Record<string, unknown>) => Promise<unknown>;
    update: (id: number, data: Record<string, unknown>) => Promise<unknown>;
    remove: (id: number) => Promise<void>;
  };
  toItem: (raw: RawRecord) => CatalogItem;
  emptyForm: () => FormValues;
  toForm: (raw: RawRecord) => FormValues;
  fields: (references: References) => CatalogField[];
  serialize: (form: FormValues) => Record<string, unknown>;
  validate?: (form: FormValues) => string | null;
};

type CrudApi = CatalogConfig["api"];

type TypedApi<TRequest, TItem> = {
  list: () => Promise<TItem[]>;
  create: (data: TRequest) => Promise<unknown>;
  update: (id: number, data: TRequest) => Promise<unknown>;
  remove: (id: number) => Promise<void>;
};

type SimpleApiLike = TypedApi<CatalogoRequest, Record<string, unknown>>;

function adaptApi<TRequest, TItem>(api: TypedApi<TRequest, TItem>): CrudApi {
  return {
    list: () => api.list(),
    create: (data) => api.create(data as unknown as TRequest),
    update: (id, data) => api.update(id, data as unknown as TRequest),
    remove: (id) => api.remove(id),
  };
}

function asString(value: unknown): string {
  return typeof value === "string"
    ? value
    : value === undefined || value === null
      ? ""
      : String(value);
}

function asNumber(value: unknown): number {
  const parsed = Number(value);
  return Number.isFinite(parsed) ? parsed : 0;
}

function asBoolean(value: unknown): boolean {
  return value === true;
}

function toRaw(value: unknown): RawRecord {
  return value !== null && typeof value === "object" ? (value as RawRecord) : {};
}

function describeRelation(value: unknown): string {
  const relation = toRaw(value);
  const codigo = asString(relation["codigo"]);
  const descripcion = asString(relation["descripcion"]);
  const nombre = asString(relation["nombre"]);
  if (codigo && descripcion) return `${codigo} - ${descripcion}`;
  return descripcion || nombre || codigo || "-";
}

function relationId(raw: RawRecord, key: string, idField: string): string {
  return String(asNumber(toRaw(raw[key])[idField]));
}

function simpleConfig(
  key: string,
  label: string,
  singular: string,
  idField: string,
  api: SimpleApiLike,
): CatalogConfig {
  return {
    key,
    label,
    singular,
    group: "catalogos",
    idField,
    api: adaptApi(api),
    toItem: (raw) => ({
      id: asNumber(raw[idField]),
      nombre: asString(raw["descripcion"]) || "Sin descripción",
      codigo: `#${asNumber(raw[idField])}`,
      descripcion: "Catálogo general",
      estado: asBoolean(raw["estado"]),
      raw,
    }),
    emptyForm: () => ({ descripcion: "", estado: true }),
    toForm: (raw) => ({
      descripcion: asString(raw["descripcion"]),
      estado: asBoolean(raw["estado"]),
    }),
    fields: () => [
      { name: "descripcion", label: "Descripción", kind: "text", required: true },
      { name: "estado", label: "Activo", kind: "boolean" },
    ],
    serialize: (form) => ({
      descripcion: asString(form["descripcion"]).trim(),
      estado: asBoolean(form["estado"]),
    }),
  };
}

const udosConfig: CatalogConfig = {
  key: "udos",
  label: "UDO presupuestarias",
  singular: "UDO",
  group: "estructura",
  idField: "idUdo",
  api: adaptApi(udosApi),
  toItem: (raw) => ({
    id: asNumber(raw["idUdo"]),
    nombre: asString(raw["descripcion"]) || "Sin descripción",
    codigo: asString(raw["codigo"]) || "-",
    descripcion: "Unidad de organización presupuestaria",
    estado: asBoolean(raw["estado"]),
    raw,
  }),
  emptyForm: () => ({ codigo: "", descripcion: "", estado: true }),
  toForm: (raw) => ({
    codigo: asString(raw["codigo"]),
    descripcion: asString(raw["descripcion"]),
    estado: asBoolean(raw["estado"]),
  }),
  fields: () => [
    { name: "codigo", label: "Código", kind: "text", required: true },
    { name: "descripcion", label: "Descripción", kind: "text", required: true },
    { name: "estado", label: "Activo", kind: "boolean" },
  ],
  serialize: (form) => ({
    codigo: asString(form["codigo"]).trim(),
    descripcion: asString(form["descripcion"]).trim(),
    estado: asBoolean(form["estado"]),
  }),
};

const secretariasConfig: CatalogConfig = {
  key: "secretarias",
  label: "Secretarías",
  singular: "secretaría",
  group: "estructura",
  idField: "idSecretaria",
  api: adaptApi(secretariasApi),
  toItem: (raw) => ({
    id: asNumber(raw["idSecretaria"]),
    nombre: asString(raw["nombre"]) || "Sin nombre",
    codigo: `#${asNumber(raw["idSecretaria"])}`,
    descripcion: describeRelation(raw["udo"]),
    estado: asBoolean(raw["estado"]),
    raw,
  }),
  emptyForm: () => ({ idUdo: "0", nombre: "", estado: true }),
  toForm: (raw) => ({
    idUdo: relationId(raw, "udo", "idUdo"),
    nombre: asString(raw["nombre"]),
    estado: asBoolean(raw["estado"]),
  }),
  fields: (references) => [
    {
      name: "idUdo",
      label: "UDO presupuestaria",
      kind: "select",
      required: true,
      options: references.udos,
    },
    { name: "nombre", label: "Nombre", kind: "text", required: true },
    { name: "estado", label: "Activo", kind: "boolean" },
  ],
  serialize: (form) => ({
    idUdo: asNumber(form["idUdo"]),
    nombre: asString(form["nombre"]).trim(),
    estado: asBoolean(form["estado"]),
  }),
  validate: (form) => (asNumber(form["idUdo"]) > 0 ? null : "Seleccioná una UDO presupuestaria"),
};

const direccionesConfig: CatalogConfig = {
  key: "direcciones",
  label: "Direcciones",
  singular: "dirección",
  group: "estructura",
  idField: "idDireccion",
  api: adaptApi(direccionesApi),
  toItem: (raw) => ({
    id: asNumber(raw["idDireccion"]),
    nombre: asString(raw["nombre"]) || "Sin nombre",
    codigo: `#${asNumber(raw["idDireccion"])}`,
    descripcion: describeRelation(raw["secretaria"]),
    estado: asBoolean(raw["estado"]),
    raw,
  }),
  emptyForm: () => ({ idSecretaria: "0", nombre: "", estado: true }),
  toForm: (raw) => ({
    idSecretaria: relationId(raw, "secretaria", "idSecretaria"),
    nombre: asString(raw["nombre"]),
    estado: asBoolean(raw["estado"]),
  }),
  fields: (references) => [
    {
      name: "idSecretaria",
      label: "Secretaría",
      kind: "select",
      required: true,
      options: references.secretarias,
    },
    { name: "nombre", label: "Nombre", kind: "text", required: true },
    { name: "estado", label: "Activo", kind: "boolean" },
  ],
  serialize: (form) => ({
    idSecretaria: asNumber(form["idSecretaria"]),
    nombre: asString(form["nombre"]).trim(),
    estado: asBoolean(form["estado"]),
  }),
  validate: (form) => (asNumber(form["idSecretaria"]) > 0 ? null : "Seleccioná una secretaría"),
};

const unidadesConfig: CatalogConfig = {
  key: "unidades",
  label: "Unidades organizativas",
  singular: "unidad",
  group: "estructura",
  idField: "idUnidad",
  api: adaptApi(unidadesApi),
  toItem: (raw) => ({
    id: asNumber(raw["idUnidad"]),
    nombre: asString(raw["nombre"]) || "Sin nombre",
    codigo: asString(raw["tipo"]) || "-",
    descripcion: describeRelation(raw["direccion"]),
    estado: asBoolean(raw["estado"]),
    raw,
  }),
  emptyForm: () => ({ idDireccion: "0", nombre: "", tipo: "UNIDAD", estado: true }),
  toForm: (raw) => ({
    idDireccion: relationId(raw, "direccion", "idDireccion"),
    nombre: asString(raw["nombre"]),
    tipo: asString(raw["tipo"]) || "UNIDAD",
    estado: asBoolean(raw["estado"]),
  }),
  fields: (references) => [
    {
      name: "idDireccion",
      label: "Dirección",
      kind: "select",
      required: true,
      options: references.direcciones,
    },
    { name: "nombre", label: "Nombre", kind: "text", required: true },
    {
      name: "tipo",
      label: "Tipo",
      kind: "select",
      required: true,
      options: ["SUBDIRECCION", "COORDINACION", "UNIDAD", "Instituto"].map((tipo) => ({
        value: tipo,
        label: tipo,
      })),
    },
    { name: "estado", label: "Activo", kind: "boolean" },
  ],
  serialize: (form) => ({
    idDireccion: asNumber(form["idDireccion"]),
    nombre: asString(form["nombre"]).trim(),
    tipo: asString(form["tipo"]) || "UNIDAD",
    estado: asBoolean(form["estado"]),
  }),
  validate: (form) => (asNumber(form["idDireccion"]) > 0 ? null : "Seleccioná una dirección"),
};

const sectoresConfig: CatalogConfig = {
  key: "sectores",
  label: "Sectores",
  singular: "sector",
  group: "estructura",
  idField: "idSector",
  api: adaptApi(sectoresApi),
  toItem: (raw) => ({
    id: asNumber(raw["idSector"]),
    nombre: asString(raw["nombre"]) || "Sin nombre",
    codigo: `#${asNumber(raw["idSector"])}`,
    descripcion: describeRelation(raw["unidad"]),
    estado: asBoolean(raw["estado"]),
    raw,
  }),
  emptyForm: () => ({ idUnidad: "0", nombre: "", estado: true }),
  toForm: (raw) => ({
    idUnidad: relationId(raw, "unidad", "idUnidad"),
    nombre: asString(raw["nombre"]),
    estado: asBoolean(raw["estado"]),
  }),
  fields: (references) => [
    {
      name: "idUnidad",
      label: "Unidad organizativa",
      kind: "select",
      required: true,
      options: references.unidades,
    },
    { name: "nombre", label: "Nombre", kind: "text", required: true },
    { name: "estado", label: "Activo", kind: "boolean" },
  ],
  serialize: (form) => ({
    idUnidad: asNumber(form["idUnidad"]),
    nombre: asString(form["nombre"]).trim(),
    estado: asBoolean(form["estado"]),
  }),
  validate: (form) => (asNumber(form["idUnidad"]) > 0 ? null : "Seleccioná una unidad"),
};

const dependenciasConfig: CatalogConfig = {
  key: "dependencias",
  label: "Dependencias",
  singular: "dependencia",
  group: "catalogos",
  idField: "idDependencia",
  api: adaptApi(dependenciasApi),
  toItem: (raw) => {
    const descripcion = asString(raw["descripcion"]) || "Sin descripción";
    const udo = describeRelation(raw["udo"]);
    return {
      id: asNumber(raw["idDependencia"]),
      nombre: descripcion,
      codigo: asString(raw["codigo"]) || `#${asNumber(raw["idDependencia"])}`,
      descripcion: udo === "-" ? "-" : udo,
      estado: asBoolean(raw["estado"]),
      raw,
    };
  },
  emptyForm: () => ({ codigo: "", descripcion: "", idUdo: "0", estado: true }),
  toForm: (raw) => ({
    codigo: asString(raw["codigo"]),
    descripcion: asString(raw["descripcion"]),
    idUdo: relationId(raw, "udo", "idUdo"),
    estado: asBoolean(raw["estado"]),
  }),
  fields: (references) => [
    { name: "codigo", label: "Código", kind: "text" },
    { name: "descripcion", label: "Descripción", kind: "text", required: true },
    {
      name: "idUdo",
      label: "UDO presupuestaria",
      kind: "select",
      required: true,
      options: references.udos,
    },
    { name: "estado", label: "Activo", kind: "boolean" },
  ],
  serialize: (form) => ({
    codigo: asString(form["codigo"]).trim(),
    descripcion: asString(form["descripcion"]).trim(),
    idUdo: asNumber(form["idUdo"]),
    estado: asBoolean(form["estado"]),
  }),
  validate: (form) => (asNumber(form["idUdo"]) > 0 ? null : "Seleccioná una UDO presupuestaria"),
};

const categoriasConfig: CatalogConfig = {
  key: "categorias",
  label: "Categorías",
  singular: "categoría",
  group: "catalogos",
  idField: "idCategoria",
  api: adaptApi(categoriasApi),
  toItem: (raw) => ({
    id: asNumber(raw["idCategoria"]),
    nombre: asString(raw["descripcion"]) || "Sin descripción",
    codigo: `#${asNumber(raw["idCategoria"])}`,
    descripcion: describeRelation(raw["escalafon"]),
    estado: asBoolean(raw["estado"]),
    raw,
  }),
  emptyForm: () => ({ idEscalafon: "0", descripcion: "", estado: true }),
  toForm: (raw) => ({
    idEscalafon: relationId(raw, "escalafon", "idEscalafon"),
    descripcion: asString(raw["descripcion"]),
    estado: asBoolean(raw["estado"]),
  }),
  fields: (references) => [
    {
      name: "idEscalafon",
      label: "Escalafón",
      kind: "select",
      required: true,
      options: references.escalafones,
    },
    { name: "descripcion", label: "Descripción", kind: "text", required: true },
    { name: "estado", label: "Activo", kind: "boolean" },
  ],
  serialize: (form) => ({
    idEscalafon: asNumber(form["idEscalafon"]),
    descripcion: asString(form["descripcion"]).trim(),
    estado: asBoolean(form["estado"]),
  }),
  validate: (form) => (asNumber(form["idEscalafon"]) > 0 ? null : "Seleccioná un escalafón"),
};

const agrupamientosConfig = simpleConfig(
  "agrupamientos",
  "Agrupamientos",
  "agrupamiento",
  "idAgrupamiento",
  agrupamientosApi,
);
const escalafonesConfig = simpleConfig(
  "escalafones",
  "Escalafones",
  "escalafón",
  "idEscalafon",
  escalafonesApi,
);
const funcionesConfig = simpleConfig(
  "funciones",
  "Funciones",
  "función",
  "idFuncion",
  funcionesApi,
);
const relacionesLaboralesConfig = simpleConfig(
  "relaciones-laborales",
  "Relaciones laborales",
  "relación laboral",
  "idRelacionLaboral",
  relacionesLaboralesApi,
);
const tiposNovedadConfig = simpleConfig(
  "tipos-novedad",
  "Tipos de novedad",
  "tipo de novedad",
  "idTipoNovedad",
  tiposNovedadApi,
);
const adicionalesConfig = simpleConfig(
  "adicionales",
  "Adicionales",
  "adicional",
  "idAdicional",
  adicionalesApi,
);
const tiposAdicionalesConfig: CatalogConfig = {
  key: "tipos-adicionales",
  label: "Tipos de adicional",
  singular: "tipo de adicional",
  group: "catalogos",
  idField: "idTipoAdicional",
  api: adaptApi(tiposAdicionalesApi),
  toItem: (raw) => ({
    id: asNumber(raw["idTipoAdicional"]),
    nombre: asString(raw["descripcion"]) || "Sin descripción",
    codigo: `#${asNumber(raw["idTipoAdicional"])}`,
    descripcion: describeRelation(raw["adicional"]),
    estado: asBoolean(raw["estado"]),
    raw,
  }),
  emptyForm: () => ({ idAdicional: "0", descripcion: "", estado: true }),
  toForm: (raw) => ({
    idAdicional: relationId(raw, "adicional", "idAdicional"),
    descripcion: asString(raw["descripcion"]),
    estado: asBoolean(raw["estado"]),
  }),
  fields: (references) => [
    {
      name: "idAdicional",
      label: "Adicional",
      kind: "select",
      required: true,
      options: references.adicionales,
    },
    { name: "descripcion", label: "Descripción", kind: "text", required: true },
    { name: "estado", label: "Activo", kind: "boolean" },
  ],
  serialize: (form) => ({
    idAdicional: asNumber(form["idAdicional"]),
    descripcion: asString(form["descripcion"]).trim(),
    estado: asBoolean(form["estado"]),
  }),
  validate: (form) => (asNumber(form["idAdicional"]) > 0 ? null : "Seleccioná un adicional"),
};
const titulosConfig = simpleConfig("titulos", "Títulos", "título", "idTitulo", titulosApi);

export const ESTRUCTURA_CONFIGS: CatalogConfig[] = [
  udosConfig,
  secretariasConfig,
  direccionesConfig,
  unidadesConfig,
  sectoresConfig,
];

export const OTROS_CATALOGOS_CONFIGS: CatalogConfig[] = [
  funcionesConfig,
  titulosConfig,
  dependenciasConfig,
  categoriasConfig,
  agrupamientosConfig,
  escalafonesConfig,
  relacionesLaboralesConfig,
  tiposNovedadConfig,
  adicionalesConfig,
  tiposAdicionalesConfig,
];

export async function loadCatalogReferences(): Promise<References> {
  const [
    udosData,
    secretariasData,
    direccionesData,
    unidadesData,
    escalafonesData,
    adicionalesData,
  ] = await Promise.all([
    udosApi.list(),
    secretariasApi.list(),
    direccionesApi.list(),
    unidadesApi.list(),
    escalafonesApi.list(),
    adicionalesApi.list(),
  ]);

  return {
    udos: udosData.map((udo) => ({
      value: String(udo.idUdo),
      label: `${udo.codigo} - ${udo.descripcion}`,
    })),
    secretarias: secretariasData.map((secretaria) => ({
      value: String(secretaria.idSecretaria),
      label: secretaria.nombre,
    })),
    direcciones: direccionesData.map((direccion) => ({
      value: String(direccion.idDireccion),
      label: direccion.nombre,
    })),
    unidades: unidadesData.map((unidad) => ({
      value: String(unidad.idUnidad),
      label: unidad.nombre,
    })),
    escalafones: escalafonesData.map((escalafon) => ({
      value: String(asNumber(escalafon["idEscalafon"])),
      label: asString(escalafon["descripcion"]),
    })),
    adicionales: adicionalesData
      .filter((adicional) => adicional["estado"] === true)
      .map((adicional) => ({
        value: String(asNumber(adicional["idAdicional"])),
        label: asString(adicional["descripcion"]),
      })),
  };
}
