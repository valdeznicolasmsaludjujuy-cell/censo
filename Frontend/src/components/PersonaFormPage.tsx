import { useEffect, useMemo, useRef, useState, type ComponentProps, type FormEvent } from "react";
import { differenceInMonths, differenceInYears } from "date-fns";
import {
  ArrowsClockwise,
  CheckCircle,
  DownloadSimple,
  MagnifyingGlass,
  PencilSimple,
  Plus,
  Trash,
} from "@phosphor-icons/react";
import { toast } from "sonner";
import { hasPermiso, isAdmin, useSession } from "@/lib/auth";
import { compareSpanish, sortSelectOptions } from "@/lib/catalogs";
import { formatIsoDate } from "@/lib/utils";
import { exportExcel, exportPdf } from "@/lib/exportReports";
import { useRegistryData } from "@/lib/useRegistryData";
import {
  ApiError,
  adicionalesApi,
  agrupamientosApi,
  categoriasApi,
  dependenciasApi,
  direccionesApi,
  escalafonesApi,
  funcionesApi,
  personasApi,
  relacionesLaboralesApi,
  secretariasApi,
  sectoresApi,
  tiposNovedadApi,
  tiposAdicionalesApi,
  trasladosUdoApi,
  titulosApi,
  udosApi,
  unidadesApi,
  type Categoria,
  type AdicionalCatalogo,
  type LegajoAdicional,
  type LegajoAdicionalRequest,
  type Legajo,
  type LegajoRequest,
  type NovedadRequest,
  type Persona,
  type PersonaRequest,
  type TipoAdicionalCatalogo,
} from "@/lib/api";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import {
  Dialog,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Textarea } from "@/components/ui/textarea";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";

type FormState = {
  apellidoNombre: string;
  dni: string;
  cuil: string;
  sexo: string;
  fechaNacimiento: string;
  fechaIngreso: string;
  titulo: string;
  idTitulo: string;
  idUdo: string;
  idSecretaria: string;
  idDireccion: string;
  idUnidad: string;
  idSector: string;
  idRelacionLaboral: string;
  idEscalafon: string;
  idCategoria: string;
  idAgrupamiento: string;
  idFuncion: string;
  idDependencia: string;
  afectado: boolean;
};

type FieldName = Exclude<keyof FormState, "afectado">;
type Option = { value: string; label: string };
type OptionName = Exclude<FieldName, "idCategoria"> | "idTipoNovedad";
type Options = Record<OptionName, Option[]>;
type Errors = Partial<Record<FieldName, string>>;
type NovedadField = "idTipoNovedad" | "fechaDesde" | "fechaHasta";
type NovedadForm = {
  key: string;
  idNovedad?: number;
  idTipoNovedad: string;
  fechaDesde: string;
  fechaHasta: string;
  observaciones: string;
};
type NovedadErrors = Record<string, Partial<Record<NovedadField, string>>>;
type AdicionalForm = {
  key: string;
  idAdicional: string;
  idTipoAdicional: string;
};

const empty: FormState = {
  apellidoNombre: "",
  dni: "",
  cuil: "",
  sexo: "",
  fechaNacimiento: "",
  fechaIngreso: "",
  titulo: "",
  idTitulo: "",
  idUdo: "",
  idSecretaria: "",
  idDireccion: "",
  idUnidad: "",
  idSector: "",
  idRelacionLaboral: "",
  idEscalafon: "",
  idCategoria: "",
  idAgrupamiento: "",
  idFuncion: "",
  idDependencia: "",
  afectado: false,
};

const emptyOptions: Options = {
  apellidoNombre: [],
  dni: [],
  cuil: [],
  sexo: [],
  fechaNacimiento: [],
  titulo: [],
  idTitulo: [],
  idUdo: [],
  idSecretaria: [],
  idDireccion: [],
  idUnidad: [],
  idSector: [],
  idRelacionLaboral: [],
  idEscalafon: [],
  idAgrupamiento: [],
  idFuncion: [],
  idDependencia: [],
  idTipoNovedad: [],
};

const fieldNames: FieldName[] = Object.keys(empty).filter(
  (field) => field !== "afectado",
) as FieldName[];
const inputClass =
  "border-input bg-background text-foreground placeholder:text-muted-foreground disabled:bg-muted disabled:text-muted-foreground";
const selectClass =
  "border-input bg-background text-foreground disabled:bg-muted disabled:text-muted-foreground";

function optionList<T extends object>(
  rows: T[],
  idKey: keyof T,
  labelKey: keyof T,
  labelFor?: (row: T) => string,
): Option[] {
  return sortSelectOptions(
    rows.map((row) => ({
      value: String(row[idKey]),
      label: labelFor ? labelFor(row) : String(row[labelKey] ?? ""),
    })),
  );
}

function relationId<T extends object>(relation: T | null | undefined, idKey: keyof T): string {
  const value = relation?.[idKey];
  return typeof value === "number" ? String(value) : "";
}

function validate(form: FormState): Errors {
  const errors: Errors = {};
  if (!form.apellidoNombre.trim()) errors.apellidoNombre = "El apellido y nombre es obligatorio";
  else if (form.apellidoNombre.trim().length > 255) errors.apellidoNombre = "Máximo 255 caracteres";
  if (!/^\d{8}$/.test(form.dni)) errors.dni = "El DNI debe tener exactamente 8 dígitos";
  if (form.cuil && !isValidCuil(form.cuil)) {
    errors.cuil = "El CUIL debe tener exactamente 11 dígitos";
  }
  if (form.fechaNacimiento) {
    const birthDate = parseDateDisplay(form.fechaNacimiento);
    if (!birthDate) {
      errors.fechaNacimiento = "Ingresá la fecha en formato dd/mm/aaaa";
    } else {
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      if (birthDate > today) errors.fechaNacimiento = "La fecha de nacimiento no puede ser futura";
    }
  }
  if (form.fechaIngreso && !parseDateDisplay(form.fechaIngreso)) {
    errors.fechaIngreso = "Ingresá la fecha en formato dd/mm/aaaa";
  }
  return errors;
}

function validateNovedades(novedades: NovedadForm[]): NovedadErrors {
  const errors: NovedadErrors = {};
  for (const novedad of novedades) {
    const itemErrors: Partial<Record<NovedadField, string>> = {};
    if (!novedad.idTipoNovedad) itemErrors.idTipoNovedad = "Seleccioná el tipo de novedad";
    if (!novedad.fechaDesde) itemErrors.fechaDesde = "La fecha desde es obligatoria";
    if (!novedad.fechaHasta) itemErrors.fechaHasta = "La fecha hasta es obligatoria";
    if (novedad.fechaDesde && novedad.fechaHasta && novedad.fechaHasta < novedad.fechaDesde) {
      itemErrors.fechaHasta = "La fecha hasta no puede ser anterior a la fecha desde";
    }
    if (Object.keys(itemErrors).length > 0) errors[novedad.key] = itemErrors;
  }
  return errors;
}

function isValidCuil(value: string): boolean {
  return /^\d{11}$/.test(value);
}

function idOrUndefined(value: string): number | undefined {
  return value ? Number(value) : undefined;
}

function countCalendarDaysInclusive(fechaDesde: string, fechaHasta: string): number | null {
  if (!fechaDesde || !fechaHasta || fechaHasta < fechaDesde) return null;
  const desde = Date.parse(`${fechaDesde}T00:00:00Z`);
  const hasta = Date.parse(`${fechaHasta}T00:00:00Z`);
  return Number.isFinite(desde) && Number.isFinite(hasta)
    ? Math.floor((hasta - desde) / 86_400_000) + 1
    : null;
}

function parseDateDisplay(value: string): Date | null {
  const match = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec(value);
  if (!match) return null;
  const day = Number(match[1]);
  const month = Number(match[2]);
  const year = Number(match[3]);
  const date = new Date(year, month - 1, day);
  if (date.getFullYear() !== year || date.getMonth() !== month - 1 || date.getDate() !== day) {
    return null;
  }
  date.setHours(0, 0, 0, 0);
  return date;
}

function isoDateToDisplay(value?: string | null): string {
  return value ? formatIsoDate(value) : "";
}

function displayDateToIso(value: string): string | undefined {
  const date = parseDateDisplay(value);
  if (!date) return undefined;
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

function additionalForms(items?: LegajoAdicional[] | null): AdicionalForm[] {
  return (items ?? []).map((item) => ({
    key: `adicional-registrado-${item.id}`,
    idAdicional: String(item.adicional.idAdicional),
    idTipoAdicional: item.tipoAdicional ? String(item.tipoAdicional.idTipoAdicional) : "",
  }));
}

function formatDateTyping(value: string): string {
  const digits = value.replace(/\D/g, "").slice(0, 8);
  if (digits.length <= 2) return digits;
  if (digits.length <= 4) return `${digits.slice(0, 2)}/${digits.slice(2)}`;
  return `${digits.slice(0, 2)}/${digits.slice(2, 4)}/${digits.slice(4)}`;
}

function calculateAge(value: string): string {
  const birthDate = parseDateDisplay(value);
  if (!birthDate) return value ? "Fecha inválida" : "Sin calcular";
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  if (birthDate > today) return "Fecha futura";
  const years = differenceInYears(today, birthDate);
  return `${years} ${years === 1 ? "año" : "años"}`;
}

function calculateSeniority(value: string): string {
  const admissionDate = parseDateDisplay(value);
  if (!admissionDate) return value ? "Fecha inválida" : "Sin calcular";
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  if (admissionDate > today) return "Fecha futura";

  const totalMonths = differenceInMonths(today, admissionDate);
  const years = Math.floor(totalMonths / 12);
  const months = totalMonths % 12;
  if (years === 0 && months === 0) return "Menos de 1 mes";
  if (years === 0) return `${months} ${months === 1 ? "mes" : "meses"}`;
  if (months === 0) return `${years} ${years === 1 ? "año" : "años"}`;
  return `${years} ${years === 1 ? "año" : "años"} y ${months} ${months === 1 ? "mes" : "meses"}`;
}

function toRequest(
  form: FormState,
  novedades: NovedadForm[],
  adicionales: AdicionalForm[],
): PersonaRequest {
  const legajo: LegajoRequest = {
    idUdo: idOrUndefined(form.idUdo),
    idSecretaria: idOrUndefined(form.idSecretaria),
    idDireccion: idOrUndefined(form.idDireccion),
    idUnidad: idOrUndefined(form.idUnidad),
    idSector: idOrUndefined(form.idSector),
    idRelacionLaboral: idOrUndefined(form.idRelacionLaboral),
    idCategoria: idOrUndefined(form.idCategoria),
    idAgrupamiento: idOrUndefined(form.idAgrupamiento),
    idFuncion: idOrUndefined(form.idFuncion),
    idDependencia: idOrUndefined(form.idDependencia),
    idTitulo: idOrUndefined(form.idTitulo),
    fechaDesde: displayDateToIso(form.fechaIngreso),
    adicionales: adicionales.map((adicional) => ({
      idAdicional: Number(adicional.idAdicional),
      ...(adicional.idTipoAdicional ? { idTipoAdicional: Number(adicional.idTipoAdicional) } : {}),
    })),
    afectado: form.afectado,
  };
  const novedadesRequest: NovedadRequest[] = novedades.map((novedad) => ({
    ...(novedad.idNovedad === undefined ? {} : { idNovedad: novedad.idNovedad }),
    idTipoNovedad: Number(novedad.idTipoNovedad),
    fechaDesde: novedad.fechaDesde,
    fechaHasta: novedad.fechaHasta,
    observaciones: novedad.observaciones.trim() || undefined,
  }));
  return {
    apellidoNombre: form.apellidoNombre.trim(),
    dni: form.dni,
    cuil: form.cuil.replace(/\D/g, "") || undefined,
    sexo: form.sexo || undefined,
    fechaNacimiento: displayDateToIso(form.fechaNacimiento),
    titulo: form.titulo || undefined,
    legajo,
    novedades: novedadesRequest,
  };
}

function formFromLegajo(persona: Persona, legajo?: Legajo): FormState {
  return {
    ...empty,
    apellidoNombre: persona.apellidoNombre || "",
    dni: persona.dni || "",
    cuil: (persona.cuil || "").replace(/\D/g, ""),
    sexo: persona.sexo || "",
    fechaNacimiento: isoDateToDisplay(persona.fechaNacimiento),
    fechaIngreso: isoDateToDisplay(legajo?.fechaDesde),
    titulo: persona.titulo || "",
    idUdo: relationId(legajo?.udo, "idUdo"),
    idSecretaria: relationId(legajo?.secretaria, "idSecretaria"),
    idDireccion: relationId(legajo?.direccion, "idDireccion"),
    idUnidad: relationId(legajo?.unidad, "idUnidad"),
    idSector: relationId(legajo?.sector, "idSector"),
    idRelacionLaboral: relationId(legajo?.relacionLaboral, "idRelacionLaboral"),
    idEscalafon: relationId(legajo?.categoria?.escalafon, "idEscalafon"),
    idCategoria: relationId(legajo?.categoria, "idCategoria"),
    idAgrupamiento: relationId(legajo?.agrupamiento, "idAgrupamiento"),
    idFuncion: relationId(legajo?.funcion, "idFuncion"),
    idDependencia: relationId(legajo?.dependenciaRef, "idDependencia"),
    idTitulo: relationId(legajo?.titulo, "idTitulo"),
    afectado: legajo?.afectado === true,
  };
}

function PlanillaPage() {
  const session = useSession();
  const canWrite = isAdmin(session) || hasPermiso(session, "PERSONAS_WRITE");
  const canDelete = isAdmin(session) || hasPermiso(session, "PERSONAS_DELETE");
  const { personas: items, legajos, loading, error: registryError, refresh } = useRegistryData();
  const [exporting, setExporting] = useState<"excel" | "pdf" | null>(null);
  const [q, setQ] = useState("");
  const [open, setOpen] = useState(false);
  const [transferRequest, setTransferRequest] = useState(false);
  const [newPersonTransfer, setNewPersonTransfer] = useState(false);
  const [transferDestinationId, setTransferDestinationId] = useState("");
  const [transferUdoOptions, setTransferUdoOptions] = useState<Option[]>([]);
  const [saving, setSaving] = useState(false);
  const [controllingId, setControllingId] = useState<number | null>(null);
  const [editing, setEditing] = useState<Persona | null>(null);
  const [form, setForm] = useState<FormState>(empty);
  const [categorias, setCategorias] = useState<Categoria[]>([]);
  const [catalogoAdicionales, setCatalogoAdicionales] = useState<AdicionalCatalogo[]>([]);
  const [catalogoTiposAdicionales, setCatalogoTiposAdicionales] = useState<TipoAdicionalCatalogo[]>(
    [],
  );
  const [adicionales, setAdicionales] = useState<AdicionalForm[]>([]);
  const [adicionalPendiente, setAdicionalPendiente] = useState("");
  const [errorAdicionales, setErrorAdicionales] = useState<Record<string, string>>({});
  const [novedades, setNovedades] = useState<NovedadForm[]>([]);
  const [loadingNovedades, setLoadingNovedades] = useState(false);
  const [novedadesReady, setNovedadesReady] = useState(true);
  const [novedadErrors, setNovedadErrors] = useState<NovedadErrors>({});
  const [errors, setErrors] = useState<Errors>({});
  const [options, setOptions] = useState<Options>(emptyOptions);
  const [catalogsLoading, setCatalogsLoading] = useState(true);
  const [loadingLevels, setLoadingLevels] = useState({
    secretarias: false,
    direcciones: false,
    unidades: false,
    sectores: false,
  });
  const cascadeRequest = useRef(0);
  const noveltyRequest = useRef(0);
  const nextNovedadKey = useRef(0);
  const nextAdicionalKey = useRef(0);

  async function load() {
    try {
      await refresh();
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "No se pudieron cargar personas");
    }
  }

  async function markControlled(person: Persona) {
    setControllingId(person.idPersona);
    try {
      await personasApi.setControlado(person.idPersona, true);
      await load();
      toast.success("Registro movido a Datos controlados");
    } catch (error) {
      toast.error(
        error instanceof Error ? error.message : "No se pudo mover el registro a Datos controlados",
      );
    } finally {
      setControllingId(null);
    }
  }

  useEffect(() => {
    let active = true;
    Promise.all([
      udosApi.list(),
      relacionesLaboralesApi.list(),
      escalafonesApi.list(),
      categoriasApi.list(),
      agrupamientosApi.list(),
      funcionesApi.list(),
      dependenciasApi.list(),
      titulosApi.list(),
      tiposNovedadApi.list(),
      adicionalesApi.list(),
      tiposAdicionalesApi.list(),
    ])
      .then(
        ([
          udos,
          relaciones,
          escalafones,
          categorias,
          agrupamientos,
          funciones,
          dependencias,
          titulos,
          tiposNovedad,
          adicionalesCatalogo,
          tiposAdicionalesCatalogo,
        ]) => {
          if (!active) return;
          setOptions((current) => ({
            ...current,
            idUdo: optionList(
              udos,
              "idUdo",
              "descripcion",
              (udo) => `${udo.codigo} - ${udo.descripcion}`,
            ),
            idRelacionLaboral: optionList(relaciones, "idRelacionLaboral", "descripcion"),
            idEscalafon: optionList(escalafones, "idEscalafon", "descripcion"),
            idAgrupamiento: optionList(agrupamientos, "idAgrupamiento", "descripcion"),
            idFuncion: optionList(funciones, "idFuncion", "descripcion"),
            idDependencia: optionList(dependencias, "idDependencia", "descripcion"),
            idTitulo: optionList(titulos, "idTitulo", "descripcion"),
            idTipoNovedad: optionList(tiposNovedad, "idTipoNovedad", "descripcion"),
          }));
          setCategorias(categorias);
          setCatalogoAdicionales(
            adicionalesCatalogo.map((adicional) => ({
              idAdicional: Number(adicional["idAdicional"]),
              descripcion: String(adicional["descripcion"] ?? ""),
              estado: adicional["estado"] === true,
            })),
          );
          setCatalogoTiposAdicionales(tiposAdicionalesCatalogo);
        },
      )
      .catch((error: unknown) => {
        toast.error(error instanceof Error ? error.message : "No se pudieron cargar los catálogos");
      })
      .finally(() => {
        if (active) setCatalogsLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const legajoByPersonId = useMemo(() => {
    const records = new Map<number, Legajo>();
    for (const legajo of legajos) {
      const personId = legajo.persona.idPersona;
      const current = records.get(personId);
      if (!current || legajo.idLegajo > current.idLegajo) records.set(personId, legajo);
    }
    return records;
  }, [legajos]);
  const editingLegajo = editing ? legajoByPersonId.get(editing.idPersona) : undefined;
  const sourceUdoLabel =
    options.idUdo.find((option) => option.value === String(session?.idUdo ?? ""))?.label ??
    session?.udoDescripcion ??
    (session?.idUdo ? `UDO ${session.idUdo}` : "-");

  const categoriasDisponibles = useMemo(
    () =>
      optionList(
        categorias.filter(
          (categoria) =>
            String(categoria.escalafon?.idEscalafon ?? "") === form.idEscalafon &&
            Boolean(form.idEscalafon),
        ),
        "idCategoria",
        "descripcion",
      ),
    [categorias, form.idEscalafon],
  );

  const filtered = useMemo(() => {
    const search = q.trim().toLowerCase();
    return items
      .filter((person) => {
        const legajo = legajoByPersonId.get(person.idPersona);
        if (legajo?.controlado) return false;
        return (
          !search ||
          [
            person.apellidoNombre,
            person.dni,
            person.cuil,
            legajo?.titulo?.descripcion ?? person.titulo,
            legajo?.funcion?.descripcion,
          ].some((value) => (value || "").toLowerCase().includes(search))
        );
      })
      .sort((a, b) => compareSpanish(a.apellidoNombre, b.apellidoNombre));
  }, [items, legajoByPersonId, q]);

  async function downloadReport(format: "excel" | "pdf") {
    if (items.length === 0) {
      toast.error("No hay registros cargados para exportar");
      return;
    }
    setExporting(format);
    try {
      if (format === "excel") {
        const [catalogoAdicionales, catalogoTipos] = await Promise.all([
          adicionalesApi.list(),
          tiposAdicionalesApi.list(),
        ]);
        await exportExcel(items, legajos, catalogoAdicionales, catalogoTipos);
      }
      else await exportPdf(items, legajos);
      toast.success(format === "excel" ? "Reporte Excel descargado" : "Reporte PDF descargado");
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "No se pudo generar el reporte");
    } finally {
      setExporting(null);
    }
  }

  function set<K extends FieldName>(key: K, value: FormState[K]) {
    setForm((current) => ({ ...current, [key]: value }));
    setErrors((current) => ({ ...current, [key]: undefined }));
  }

  function addNovedad() {
    const key = `nueva-novedad-${++nextNovedadKey.current}`;
    setNovedades((current) => [
      ...current,
      { key, idTipoNovedad: "", fechaDesde: "", fechaHasta: "", observaciones: "" },
    ]);
  }

  function addAdicional() {
    if (!adicionalPendiente) return;
    if (adicionales.some((item) => item.idAdicional === adicionalPendiente)) {
      toast.error("Ese adicional ya fue agregado");
      return;
    }
    setAdicionales((current) => [
      ...current,
      {
        key: `nuevo-adicional-${++nextAdicionalKey.current}`,
        idAdicional: adicionalPendiente,
        idTipoAdicional: "",
      },
    ]);
    setAdicionalPendiente("");
  }

  function removeAdicional(key: string) {
    setAdicionales((current) => current.filter((adicional) => adicional.key !== key));
    setErrorAdicionales((current) =>
      Object.fromEntries(Object.entries(current).filter(([itemKey]) => itemKey !== key)),
    );
  }

  function updateTipoAdicional(key: string, value: string) {
    setAdicionales((current) =>
      current.map((adicional) =>
        adicional.key === key ? { ...adicional, idTipoAdicional: value } : adicional,
      ),
    );
    setErrorAdicionales((current) => ({ ...current, [key]: "" }));
  }

  function updateNovedad(
    key: string,
    field: keyof Omit<NovedadForm, "key" | "idNovedad">,
    value: string,
  ) {
    setNovedades((current) =>
      current.map((novedad) => (novedad.key === key ? { ...novedad, [field]: value } : novedad)),
    );
    if (field !== "observaciones") {
      setNovedadErrors((current) => ({
        ...current,
        [key]: { ...current[key], [field]: undefined },
      }));
    }
  }

  function removeNovedad(key: string) {
    setNovedades((current) => current.filter((novedad) => novedad.key !== key));
    setNovedadErrors((current) =>
      Object.fromEntries(Object.entries(current).filter(([itemKey]) => itemKey !== key)),
    );
  }

  function openCreate() {
    cascadeRequest.current += 1;
    noveltyRequest.current += 1;
    setTransferRequest(false);
    setNewPersonTransfer(false);
    setTransferDestinationId("");
    setTransferUdoOptions([]);
    setLoadingLevels({ secretarias: false, direcciones: false, unidades: false, sectores: false });
    setEditing(null);
    setForm({ ...empty, idUdo: session?.idUdo ? String(session.idUdo) : "" });
    setAdicionales([]);
    setAdicionalPendiente("");
    setErrorAdicionales({});
    setNovedades([]);
    setLoadingNovedades(false);
    setNovedadesReady(true);
    setNovedadErrors({});
    setOptions((current) => ({
      ...current,
      idSecretaria: [],
      idDireccion: [],
      idUnidad: [],
      idSector: [],
    }));
    setErrors({});
    setOpen(true);
    if (session?.idUdo) void changeUdo(String(session.idUdo));
  }

  async function openEdit(person: Persona) {
    cascadeRequest.current += 1;
    const requestId = cascadeRequest.current;
    const noveltyRequestId = ++noveltyRequest.current;
    setTransferRequest(false);
    setNewPersonTransfer(false);
    setTransferDestinationId("");
    setTransferUdoOptions([]);
    const knownLegajo = legajoByPersonId.get(person.idPersona);
    setLoadingLevels({ secretarias: false, direcciones: false, unidades: false, sectores: false });
    setEditing(person);
    setForm(formFromLegajo(person, knownLegajo));
    setAdicionales(additionalForms(knownLegajo?.adicionales));
    setAdicionalPendiente("");
    setErrorAdicionales({});
    setNovedades([]);
    setLoadingNovedades(true);
    setNovedadesReady(false);
    setNovedadErrors({});
    setErrors({});
    setOptions((current) => ({
      ...current,
      idSecretaria: [],
      idDireccion: [],
      idUnidad: [],
      idSector: [],
    }));
    setOpen(true);
    try {
      const [legajo, novedadesRegistradas] = await Promise.all([
        knownLegajo ? Promise.resolve(knownLegajo) : personasApi.getLegajo(person.idPersona),
        personasApi.listNovedades(person.idPersona),
      ]);
      if (noveltyRequestId === noveltyRequest.current) {
        setNovedades(
          novedadesRegistradas.map((novedad) => ({
            key: `novedad-registrada-${novedad.idNovedad}`,
            idNovedad: novedad.idNovedad,
            idTipoNovedad: String(novedad.idTipoNovedad),
            fechaDesde: novedad.fechaDesde,
            fechaHasta: novedad.fechaHasta,
            observaciones: novedad.observaciones || "",
          })),
        );
        setNovedadesReady(true);
      }
      if (requestId !== cascadeRequest.current) return;
      if (!legajo) return;
      const [udoRows, secretarias, direcciones, unidades, sectores] = await Promise.all([
        legajo.afectado ? udosApi.listTransferDestinations() : Promise.resolve(null),
        legajo.udo ? secretariasApi.list(legajo.udo.idUdo) : Promise.resolve([]),
        legajo.secretaria
          ? direccionesApi.list(legajo.secretaria.idSecretaria)
          : Promise.resolve([]),
        legajo.direccion ? unidadesApi.list(legajo.direccion.idDireccion) : Promise.resolve([]),
        legajo.unidad ? sectoresApi.list(legajo.unidad.idUnidad) : Promise.resolve([]),
      ]);
      const udoOptions = udoRows
        ? optionList(udoRows, "idUdo", "descripcion", (udo) => `${udo.codigo} - ${udo.descripcion}`)
        : options.idUdo;
      const secretariaOptions = optionList(secretarias, "idSecretaria", "nombre");
      const direccionOptions = optionList(direcciones, "idDireccion", "nombre");
      const unidadOptions = optionList(unidades, "idUnidad", "nombre");
      const sectorOptions = optionList(sectores, "idSector", "nombre");
      if (requestId === cascadeRequest.current) {
        if (udoRows) {
          setTransferUdoOptions(
            optionList(
              udoRows,
              "idUdo",
              "descripcion",
              (udo) => `${udo.codigo} - ${udo.descripcion}`,
            ),
          );
        }
        setOptions((current) => ({
          ...current,
          idUdo: udoOptions,
          idSecretaria: secretariaOptions,
          idDireccion: direccionOptions,
          idUnidad: unidadOptions,
          idSector: sectorOptions,
        }));
        setForm(formFromLegajo(person, legajo));
        setAdicionales(additionalForms(legajo.adicionales));
      }
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "No se pudieron cargar los datos");
    } finally {
      if (noveltyRequestId === noveltyRequest.current) {
        setLoadingNovedades(false);
      }
    }
  }

  async function changeUdo(value: string) {
    const requestId = ++cascadeRequest.current;
    setForm((current) => ({
      ...current,
      idUdo: value,
      idSecretaria: "",
      idDireccion: "",
      idUnidad: "",
      idSector: "",
      afectado: value ? current.afectado : false,
    }));
    setOptions((current) => ({
      ...current,
      idSecretaria: [],
      idDireccion: [],
      idUnidad: [],
      idSector: [],
    }));
    if (!value) return;
    setLoadingLevels((current) => ({ ...current, secretarias: true }));
    try {
      const rows = await secretariasApi.list(Number(value));
      if (requestId === cascadeRequest.current) {
        setOptions((current) => ({
          ...current,
          idSecretaria: optionList(rows, "idSecretaria", "nombre"),
        }));
      }
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "No se pudieron cargar las secretarías");
    } finally {
      if (requestId === cascadeRequest.current)
        setLoadingLevels((current) => ({ ...current, secretarias: false }));
    }
  }

  async function changeSecretaria(value: string) {
    const requestId = ++cascadeRequest.current;
    setForm((current) => ({
      ...current,
      idSecretaria: value,
      idDireccion: "",
      idUnidad: "",
      idSector: "",
    }));
    setOptions((current) => ({ ...current, idDireccion: [], idUnidad: [], idSector: [] }));
    if (!value) return;
    setLoadingLevels((current) => ({ ...current, direcciones: true }));
    try {
      const rows = await direccionesApi.list(Number(value));
      if (requestId === cascadeRequest.current) {
        setOptions((current) => ({
          ...current,
          idDireccion: optionList(rows, "idDireccion", "nombre"),
        }));
      }
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "No se pudieron cargar las direcciones");
    } finally {
      if (requestId === cascadeRequest.current)
        setLoadingLevels((current) => ({ ...current, direcciones: false }));
    }
  }

  async function changeDireccion(value: string) {
    const requestId = ++cascadeRequest.current;
    setForm((current) => ({ ...current, idDireccion: value, idUnidad: "", idSector: "" }));
    setOptions((current) => ({ ...current, idUnidad: [], idSector: [] }));
    if (!value) return;
    setLoadingLevels((current) => ({ ...current, unidades: true }));
    try {
      const rows = await unidadesApi.list(Number(value));
      if (requestId === cascadeRequest.current) {
        setOptions((current) => ({ ...current, idUnidad: optionList(rows, "idUnidad", "nombre") }));
      }
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "No se pudieron cargar las unidades");
    } finally {
      if (requestId === cascadeRequest.current)
        setLoadingLevels((current) => ({ ...current, unidades: false }));
    }
  }

  async function changeUnidad(value: string) {
    const requestId = ++cascadeRequest.current;
    setForm((current) => ({ ...current, idUnidad: value, idSector: "" }));
    setOptions((current) => ({ ...current, idSector: [] }));
    if (!value) return;
    setLoadingLevels((current) => ({ ...current, sectores: true }));
    try {
      const rows = await sectoresApi.list(Number(value));
      if (requestId === cascadeRequest.current) {
        setOptions((current) => ({ ...current, idSector: optionList(rows, "idSector", "nombre") }));
      }
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "No se pudieron cargar los sectores");
    } finally {
      if (requestId === cascadeRequest.current)
        setLoadingLevels((current) => ({ ...current, sectores: false }));
    }
  }

  function changeEscalafon(value: string) {
    setForm((current) => ({ ...current, idEscalafon: value, idCategoria: "" }));
  }

  async function toggleAfectado(checked: boolean) {
    const legajoActual = editing ? legajoByPersonId.get(editing.idPersona) : undefined;
    if (checked && editing && legajoActual && !form.afectado) {
      setTransferRequest(true);
      setForm((current) => ({ ...current, afectado: true, idUdo: "" }));
      setOptions((current) => ({
        ...current,
        idSecretaria: [],
        idDireccion: [],
        idUnidad: [],
        idSector: [],
      }));
      try {
        const destinations = await udosApi.listTransferDestinations();
        setTransferUdoOptions(
          optionList(
            destinations,
            "idUdo",
            "descripcion",
            (udo) => `${udo.codigo} - ${udo.descripcion}`,
          ),
        );
      } catch (error) {
        toast.error(
          error instanceof Error ? error.message : "No se pudieron cargar las UDO destino",
        );
      }
      return;
    }

    if (checked && !editing) {
      if (!session?.idUdo) {
        toast.error("Tu usuario no tiene una UDO asignada para iniciar un traslado");
        return;
      }
      setNewPersonTransfer(true);
      setTransferDestinationId("");
      setForm((current) => ({
        ...current,
        idUdo: String(session.idUdo),
        afectado: true,
      }));
      try {
        const destinations = await udosApi.listTransferDestinations();
        setTransferUdoOptions(
          optionList(
            destinations,
            "idUdo",
            "descripcion",
            (udo) => `${udo.codigo} - ${udo.descripcion}`,
          ),
        );
      } catch (error) {
        toast.error(
          error instanceof Error ? error.message : "No se pudieron cargar las UDO destino",
        );
      }
      return;
    }

    if (!checked) {
      setTransferRequest(false);
      setNewPersonTransfer(false);
      setTransferDestinationId("");
    }
    if (!checked && legajoActual && form.idUdo !== String(legajoActual.udo?.idUdo ?? "")) {
      await changeUdo(legajoActual.udo ? String(legajoActual.udo.idUdo) : "");
    }
    setForm((current) => ({
      ...current,
      afectado: checked,
    }));
    if (!checked) return;

    try {
      const destinations = await udosApi.listTransferDestinations();
      setTransferUdoOptions(
        optionList(
          destinations,
          "idUdo",
          "descripcion",
          (udo) => `${udo.codigo} - ${udo.descripcion}`,
        ),
      );
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "No se pudieron cargar las UDO destino");
    }
  }

  async function submit(event: FormEvent) {
    event.preventDefault();
    if (newPersonTransfer && form.idUdo !== String(session?.idUdo ?? "")) {
      toast.error("La UDO de origen debe coincidir con la UDO asignada a tu usuario");
      return;
    }
    if (newPersonTransfer && (!transferDestinationId || transferDestinationId === form.idUdo)) {
      toast.error("Seleccioná una UDO destino diferente a la UDO de origen");
      return;
    }
    if (transferRequest && (!form.idUdo || Number(form.idUdo) === editingLegajo?.udo?.idUdo)) {
      toast.error("Seleccioná una UDO destino diferente a la actual");
      return;
    }
    if (editing && !novedadesReady && !transferRequest) {
      toast.error(
        "No se pudieron cargar las novedades; volvé a abrir el registro antes de guardar",
      );
      return;
    }
    const validationErrors = validate(form);
    const noveltyValidationErrors = transferRequest ? {} : validateNovedades(novedades);
    const additionalErrors: Record<string, string> = {};
    if (!transferRequest) {
      for (const adicional of adicionales) {
        const requiereTipo = catalogoTiposAdicionales.some(
          (tipo) => tipo.estado && tipo.adicional.idAdicional === Number(adicional.idAdicional),
        );
        if (requiereTipo && !adicional.idTipoAdicional) {
          additionalErrors[adicional.key] = "Seleccioná un tipo de adicional.";
        }
      }
    }
    setErrorAdicionales(additionalErrors);
    if (
      form.dni &&
      items.some((person) => person.dni === form.dni && person.idPersona !== editing?.idPersona)
    ) {
      validationErrors.dni = "Ya existe una persona con este DNI";
    }
    setErrors(validationErrors);
    setNovedadErrors(noveltyValidationErrors);
    if (
      Object.keys(validationErrors).length > 0 ||
      Object.keys(noveltyValidationErrors).length > 0 ||
      Object.keys(additionalErrors).length > 0
    ) {
      toast.error(
        Object.keys(additionalErrors).length > 0
          ? "Seleccioná el tipo correspondiente para cada adicional"
          : "Revisá los campos obligatorios y los datos de las novedades",
      );
      return;
    }

    setSaving(true);
    try {
      if (editing) {
        if (
          form.afectado &&
          form.idUdo &&
          editingLegajo &&
          Number(form.idUdo) !== editingLegajo.udo?.idUdo
        ) {
          await trasladosUdoApi.request(editing.idPersona, Number(form.idUdo));
          toast.success(
            "Traslado solicitado. Los campos y novedades podrán editarse cuando la UDO destino lo acepte.",
          );
          setTransferRequest(false);
          setOpen(false);
          await load();
          return;
        }
        await personasApi.update(editing.idPersona, toRequest(form, novedades, adicionales));
        toast.success("Persona actualizada");
      } else {
        const request = toRequest(form, novedades, adicionales);
        if (newPersonTransfer && request.legajo) {
          request.legajo = { ...request.legajo, afectado: false, controlado: false };
        }
        const created = await personasApi.create(request);
        if (newPersonTransfer) {
          try {
            await trasladosUdoApi.request(created.idPersona, Number(transferDestinationId));
          } catch (transferError) {
            const reason =
              transferError instanceof Error
                ? transferError.message
                : "Error inesperado al solicitar el traslado";
            setOpen(false);
            await load();
            toast.error(
              `La persona (ID ${created.idPersona}) se creó en la UDO de origen, pero no se pudo registrar el traslado: ${reason}. No vuelvas a cargarla.`,
            );
            return;
          }
          toast.success(
            "Persona creada en tu UDO. La solicitud de traslado quedó pendiente de aprobación.",
          );
        } else {
          toast.success("Persona creada");
        }
      }
      setTransferRequest(false);
      setNewPersonTransfer(false);
      setTransferDestinationId("");
      setOpen(false);
      await load();
    } catch (error) {
      if (error instanceof ApiError) {
        if (error.status === 409) {
          setErrors((current) => ({
            ...current,
            [error.message.toLowerCase().includes("cuil") ? "cuil" : "dni"]: error.message,
          }));
          toast.error(error.message);
        } else if (error.campos) {
          const fieldErrors: Errors = {};
          const itemErrors: NovedadErrors = {};
          for (const field of fieldNames) {
            const message = error.campos[field];
            if (message) fieldErrors[field] = message;
          }
          for (const [path, message] of Object.entries(error.campos)) {
            const match = /^novedades\[(\d+)\]\.(idTipoNovedad|fechaDesde|fechaHasta)$/.exec(path);
            if (!match) continue;
            const novedad = novedades[Number(match[1])];
            const field = match[2];
            if (field !== "idTipoNovedad" && field !== "fechaDesde" && field !== "fechaHasta")
              continue;
            if (novedad) itemErrors[novedad.key] = { ...itemErrors[novedad.key], [field]: message };
          }
          setErrors((current) => ({ ...current, ...fieldErrors }));
          setNovedadErrors((current) => ({ ...current, ...itemErrors }));
          toast.error("Revisá los campos marcados");
        } else {
          toast.error(error.message);
        }
      } else {
        toast.error(error instanceof Error ? error.message : "No se pudo guardar");
      }
    } finally {
      setSaving(false);
    }
  }

  async function remove(person: Persona) {
    if (!confirm(`¿Eliminar a ${person.apellidoNombre}?`)) return;
    try {
      await personasApi.remove(person.idPersona);
      toast.success("Persona eliminada");
      await load();
    } catch (error) {
      toast.error(error instanceof Error ? error.message : "No se pudo eliminar");
    }
  }

  function renderSelect(
    label: string,
    field: FieldName,
    choices: Option[],
    placeholder: string,
    disabled = false,
    busy = false,
    onChange?: (value: string) => void,
  ) {
    const error = errors[field];
    return (
      <div className="space-y-1.5">
        <Label htmlFor={`p-${field}`} className="text-xs font-medium text-foreground">
          {label}
        </Label>
        <Select
          value={form[field] || "__none"}
          onValueChange={(value) =>
            onChange
              ? onChange(value === "__none" ? "" : value)
              : set(field, value === "__none" ? "" : value)
          }
          disabled={disabled || catalogsLoading}
        >
          <SelectTrigger
            id={`p-${field}`}
            className={selectClass}
            aria-invalid={Boolean(error)}
            aria-describedby={error ? `p-${field}-error` : undefined}
          >
            <SelectValue placeholder={busy ? "Cargando..." : placeholder} />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="__none">{placeholder}</SelectItem>
            {sortSelectOptions(choices).map((choice) => (
              <SelectItem key={choice.value} value={choice.value}>
                {choice.label || choice.value}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
        {error && (
          <p id={`p-${field}-error`} className="text-xs text-destructive">
            {error}
          </p>
        )}
      </div>
    );
  }

  function renderTransferDestinationSelect() {
    return (
      <div className="space-y-1.5">
        <Label htmlFor="p-udo-destino" className="text-xs font-medium text-foreground">
          Nueva UDO destino
        </Label>
        <Select
          value={transferDestinationId || "__none"}
          onValueChange={(value) => setTransferDestinationId(value === "__none" ? "" : value)}
          disabled={catalogsLoading}
        >
          <SelectTrigger id="p-udo-destino" className={selectClass}>
            <SelectValue placeholder="Seleccionar destino" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="__none">Seleccionar destino</SelectItem>
            {sortSelectOptions(transferUdoOptions)
              .filter((option) => option.value !== String(session?.idUdo ?? ""))
              .map((option) => (
                <SelectItem key={option.value} value={option.value}>
                  {option.label || option.value}
                </SelectItem>
              ))}
          </SelectContent>
        </Select>
      </div>
    );
  }

  function renderInput(label: string, field: FieldName, props: ComponentProps<typeof Input> = {}) {
    const error = errors[field];
    return (
      <div className="space-y-1.5">
        <Label htmlFor={`p-${field}`} className="text-xs font-medium text-foreground">
          {label}
        </Label>
        <Input
          id={`p-${field}`}
          value={form[field]}
          onChange={(event) => set(field, event.target.value)}
          aria-invalid={Boolean(error)}
          aria-describedby={error ? `p-${field}-error` : undefined}
          {...props}
          className={`${inputClass} ${props.className || ""}`}
        />
        {error && (
          <p id={`p-${field}-error`} className="text-xs text-destructive">
            {error}
          </p>
        )}
      </div>
    );
  }

  function renderDateWithMetric(
    label: string,
    field: FieldName,
    metricLabel: string,
    metricValue: string,
    props: ComponentProps<typeof Input> = {},
  ) {
    const error = errors[field];
    return (
      <div className="space-y-1.5">
        <Label htmlFor={`p-${field}`} className="text-xs font-medium text-foreground">
          {label}
        </Label>
        <div className="flex items-center gap-2">
          <Input
            id={`p-${field}`}
            value={form[field]}
            onChange={(event) => set(field, formatDateTyping(event.target.value))}
            aria-invalid={Boolean(error)}
            aria-describedby={error ? `p-${field}-error` : undefined}
            {...props}
            className={`${inputClass} min-w-0 flex-1 ${props.className || ""}`}
          />
          <div className="min-w-[7.5rem] rounded-md border border-border bg-muted/50 px-2.5 py-2 text-center">
            <p className="text-[10px] font-medium text-muted-foreground">{metricLabel}</p>
            <p className="text-xs font-semibold text-foreground">{metricValue}</p>
          </div>
        </div>
        <p className="text-[11px] text-muted-foreground">Formato: día/mes/año (dd/mm/aaaa).</p>
        {error && (
          <p id={`p-${field}-error`} className="text-xs text-destructive">
            {error}
          </p>
        )}
      </div>
    );
  }

  return (
    <div className="px-4 py-8 sm:px-6 lg:px-10">
      <div className="mx-auto max-w-7xl">
        <div className="mb-6 flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <p className="text-[11px] font-semibold uppercase tracking-[0.18em] text-primary">
              Planilla
            </p>
            <h1 className="mt-1 text-2xl font-extrabold tracking-tight">Planilla a completar</h1>
            <p className="mt-1 text-sm text-muted-foreground">
              Alta, edición y consulta de personas y legajos.
            </p>
          </div>
          <div className="flex flex-wrap gap-2">
            <Button type="button" variant="outline" onClick={() => void load()} disabled={loading}>
              <ArrowsClockwise className={loading ? "h-4 w-4 animate-spin" : "h-4 w-4"} />
              {loading ? "Actualizando..." : "Actualizar"}
            </Button>
            <Button
              type="button"
              variant="outline"
              onClick={() => void downloadReport("excel")}
              disabled={loading || exporting !== null}
            >
              <DownloadSimple className="h-4 w-4" />
              {exporting === "excel" ? "Generando Excel..." : "Descargar Excel"}
            </Button>
            <Button
              type="button"
              variant="outline"
              onClick={() => void downloadReport("pdf")}
              disabled={loading || exporting !== null}
            >
              <DownloadSimple className="h-4 w-4" />
              {exporting === "pdf" ? "Generando PDF..." : "Descargar PDF"}
            </Button>
            {canWrite && (
              <Button onClick={openCreate} disabled={catalogsLoading}>
                <Plus className="h-4 w-4" /> Nueva persona
              </Button>
            )}
          </div>
        </div>

        {registryError && (
          <div
            role="alert"
            className="mb-4 flex flex-col gap-3 rounded-xl border border-destructive/30 bg-destructive/5 p-4 text-sm sm:flex-row sm:items-center sm:justify-between"
          >
            <span>No se pudieron cargar personas y legajos: {registryError}</span>
            <Button type="button" variant="outline" onClick={() => void load()} disabled={loading}>
              Reintentar
            </Button>
          </div>
        )}

        <div className="relative mb-4 max-w-sm">
          <MagnifyingGlass className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            className="pl-9"
            placeholder="Buscar por nombre, DNI, CUIL, título o función..."
            value={q}
            onChange={(event) => setQ(event.target.value)}
          />
        </div>

        <div className="glass-panel overflow-hidden rounded-2xl border border-border/60">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>UDO presupuestaria</TableHead>
                <TableHead>Apellido y nombre</TableHead>
                <TableHead>DNI</TableHead>
                <TableHead>CUIL</TableHead>
                <TableHead>Sexo</TableHead>
                <TableHead>Nacimiento</TableHead>
                <TableHead>Título</TableHead>
                <TableHead>Función</TableHead>
                <TableHead className="w-24 text-right">Acciones</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {loading ? (
                <TableRow>
                  <TableCell colSpan={9} className="py-8 text-center text-muted-foreground">
                    Cargando...
                  </TableCell>
                </TableRow>
              ) : filtered.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={9} className="py-8 text-center text-muted-foreground">
                    {registryError
                      ? "No se pudieron cargar los registros."
                      : "Sin personas pendientes de completar"}
                  </TableCell>
                </TableRow>
              ) : (
                filtered.map((person) => {
                  const legajo = legajoByPersonId.get(person.idPersona);
                  return (
                    <TableRow key={person.idPersona}>
                      <TableCell className="max-w-[220px] truncate">
                        <div>
                          <p>
                            {legajo?.udo
                              ? [legajo.udo.codigo, legajo.udo.descripcion]
                                  .filter(Boolean)
                                  .join(" - ")
                              : "-"}
                          </p>
                          {legajo?.udoAnterior && (
                            <p className="truncate text-xs text-muted-foreground">
                              Procedencia:{" "}
                              {[legajo.udoAnterior.codigo, legajo.udoAnterior.descripcion]
                                .filter(Boolean)
                                .join(" - ")}
                            </p>
                          )}
                        </div>
                      </TableCell>
                      <TableCell className="font-medium">{person.apellidoNombre}</TableCell>
                      <TableCell>{person.dni || "-"}</TableCell>
                      <TableCell>{person.cuil || "-"}</TableCell>
                      <TableCell>{person.sexo || "-"}</TableCell>
                      <TableCell>{formatIsoDate(person.fechaNacimiento)}</TableCell>
                      <TableCell className="max-w-[200px] truncate">
                        {legajo?.titulo?.descripcion || person.titulo || "-"}
                      </TableCell>
                      <TableCell className="max-w-[200px] truncate">
                        {legajo?.funcion?.descripcion || "-"}
                      </TableCell>
                      <TableCell className="text-right">
                        <div className="flex justify-end gap-1">
                          {canWrite && (
                            <Button
                              variant="ghost"
                              size="icon"
                              onClick={() => void markControlled(person)}
                              disabled={controllingId === person.idPersona}
                              aria-label="Pasar a Datos controlados"
                              title="Pasar a Datos controlados"
                            >
                              <CheckCircle className="h-4 w-4 text-emerald-600" />
                            </Button>
                          )}
                          {canWrite && (
                            <Button
                              variant="ghost"
                              size="icon"
                              onClick={() => void openEdit(person)}
                              aria-label="Editar"
                            >
                              <PencilSimple className="h-4 w-4" />
                            </Button>
                          )}
                          {canDelete && (
                            <Button
                              variant="ghost"
                              size="icon"
                              onClick={() => void remove(person)}
                              aria-label="Eliminar"
                            >
                              <Trash className="h-4 w-4 text-destructive" />
                            </Button>
                          )}
                        </div>
                      </TableCell>
                    </TableRow>
                  );
                })
              )}
            </TableBody>
          </Table>
        </div>
      </div>

      <Dialog open={open} onOpenChange={setOpen}>
        <DialogContent className="max-h-[90vh] overflow-y-auto border-border bg-card text-card-foreground sm:max-w-4xl">
          <DialogHeader>
            <DialogTitle className="text-xl">
              {editing ? "Editar persona" : "Nueva persona"}
            </DialogTitle>
          </DialogHeader>
          <form onSubmit={submit} noValidate className="space-y-5">
            {!transferRequest && (
              <section className="grid gap-4 sm:grid-cols-2">
                <h2 className="text-xs font-bold uppercase tracking-[0.16em] text-muted-foreground sm:col-span-2">
                  Datos personales
                </h2>
                {renderInput("Apellido y nombre *", "apellidoNombre", {
                  maxLength: 255,
                  required: true,
                  className: `${inputClass} sm:col-span-2`,
                })}
                {renderInput("DNI *", "dni", {
                  required: true,
                  inputMode: "numeric",
                  maxLength: 8,
                  onChange: (event) =>
                    set("dni", event.target.value.replace(/\D/g, "").slice(0, 8)),
                })}
                {renderInput("CUIL", "cuil", {
                  inputMode: "numeric",
                  maxLength: 11,
                  placeholder: "11 dígitos",
                  onChange: (event) =>
                    set("cuil", event.target.value.replace(/\D/g, "").slice(0, 11)),
                })}
                {renderSelect(
                  "Sexo",
                  "sexo",
                  [
                    { value: "M", label: "Masculino" },
                    { value: "F", label: "Femenino" },
                  ],
                  "Seleccionar",
                )}
                {renderDateWithMetric(
                  "Fecha de nacimiento",
                  "fechaNacimiento",
                  "Edad",
                  calculateAge(form.fechaNacimiento),
                  {
                    type: "text",
                    inputMode: "numeric",
                    placeholder: "dd/mm/aaaa",
                    maxLength: 10,
                  },
                )}
              </section>
            )}

            <section className="grid gap-4 border-t border-border pt-5 sm:grid-cols-2">
              <h2 className="text-xs font-bold uppercase tracking-[0.16em] text-muted-foreground sm:col-span-2">
                Datos del legajo
              </h2>
              {!editing &&
                renderDateWithMetric(
                  "Fecha de ingreso",
                  "fechaIngreso",
                  "Antigüedad",
                  calculateSeniority(form.fechaIngreso),
                  {
                    type: "text",
                    inputMode: "numeric",
                    placeholder: "dd/mm/aaaa",
                    maxLength: 10,
                  },
                )}
              <div className="flex items-start gap-3 rounded-lg border border-border bg-muted/50 p-3 sm:col-span-2">
                <Checkbox
                  id="p-afectado"
                  checked={form.afectado}
                  onCheckedChange={(checked) => void toggleAfectado(checked === true)}
                />
                <div className="space-y-1">
                  <Label htmlFor="p-afectado" className="text-sm font-medium text-foreground">
                    Afectado
                  </Label>
                  <p className="text-xs text-muted-foreground">
                    Marcá esta opción antes de seleccionar una UDO destino para solicitar un
                    traslado sujeto a verificación.
                  </p>
                </div>
              </div>
              {transferRequest ? (
                <>
                  <div className="space-y-1.5">
                    <Label className="text-xs font-medium text-foreground">UDO actual</Label>
                    <div className="rounded-md border border-border bg-muted/50 px-3 py-2 text-sm">
                      {editingLegajo?.udo
                        ? [editingLegajo.udo.codigo, editingLegajo.udo.descripcion]
                            .filter(Boolean)
                            .join(" - ")
                        : "-"}
                    </div>
                  </div>
                  {renderSelect(
                    "Nueva UDO destino",
                    "idUdo",
                    transferUdoOptions,
                    "Seleccionar destino",
                    false,
                    false,
                    (value) => set("idUdo", value),
                  )}
                  <p className="text-xs text-muted-foreground sm:col-span-2">
                    Al guardar, la solicitud quedará pendiente de aprobación por la UDO destino.
                  </p>
                </>
              ) : newPersonTransfer ? (
                <>
                  <div className="space-y-1.5">
                    <Label className="text-xs font-medium text-foreground">UDO de origen</Label>
                    <div className="rounded-md border border-border bg-muted/50 px-3 py-2 text-sm">
                      {sourceUdoLabel}
                    </div>
                  </div>
                  {renderTransferDestinationSelect()}
                  <p className="text-xs text-muted-foreground sm:col-span-2">
                    La persona se creará en tu UDO y el traslado a la UDO destino quedará pendiente
                    de aprobación.
                  </p>
                </>
              ) : (
                <>
                  {!editing && session?.idUdo ? (
                    <div className="space-y-1.5">
                      <Label className="text-xs font-medium text-foreground">UDO de origen</Label>
                      <div className="rounded-md border border-border bg-muted/50 px-3 py-2 text-sm">
                        {sourceUdoLabel}
                      </div>
                    </div>
                  ) : (
                    renderSelect(
                      "UDO presupuestaria",
                      "idUdo",
                      options.idUdo,
                      "Seleccionar",
                      Boolean(editing && !form.afectado),
                      false,
                      (value) => void changeUdo(value),
                    )
                  )}
                  {renderSelect(
                    "Secretaría",
                    "idSecretaria",
                    options.idSecretaria,
                    form.idUdo ? "Seleccionar" : "Seleccioná primero una UDO",
                    !form.idUdo,
                    loadingLevels.secretarias,
                    (value) => void changeSecretaria(value),
                  )}
                  {renderSelect(
                    "Dirección",
                    "idDireccion",
                    options.idDireccion,
                    form.idSecretaria ? "Seleccionar" : "Seleccioná primero una Secretaría",
                    !form.idSecretaria,
                    loadingLevels.direcciones,
                    (value) => void changeDireccion(value),
                  )}
                  {renderSelect(
                    "Unidad organizativa (Subdirección / Coordinación)",
                    "idUnidad",
                    options.idUnidad,
                    form.idDireccion ? "Seleccionar" : "Seleccioná primero una Dirección",
                    !form.idDireccion,
                    loadingLevels.unidades,
                    (value) => void changeUnidad(value),
                  )}
                  {renderSelect(
                    "Sector",
                    "idSector",
                    options.idSector,
                    form.idUnidad ? "Seleccionar" : "Seleccioná primero una Unidad",
                    !form.idUnidad,
                    loadingLevels.sectores,
                    (value) => set("idSector", value),
                  )}
                  {renderSelect(
                    "Relación laboral",
                    "idRelacionLaboral",
                    options.idRelacionLaboral,
                    "Seleccionar",
                  )}
                  {renderSelect(
                    "Escalafón",
                    "idEscalafon",
                    options.idEscalafon,
                    "Seleccionar",
                    false,
                    false,
                    changeEscalafon,
                  )}
                  {renderSelect(
                    "Categoría",
                    "idCategoria",
                    categoriasDisponibles,
                    !form.idEscalafon
                      ? "Seleccioná primero un escalafón"
                      : categoriasDisponibles.length > 0
                        ? "Seleccionar"
                        : "No hay categorías para este escalafón",
                    !form.idEscalafon || categoriasDisponibles.length === 0,
                  )}
                  {renderSelect(
                    "Agrupamiento",
                    "idAgrupamiento",
                    options.idAgrupamiento,
                    "Seleccionar",
                  )}
                  {renderSelect(
                    "Título",
                    "idTitulo",
                    options.idTitulo,
                    "Seleccionar",
                    false,
                    false,
                    (value) => {
                      set("idTitulo", value);
                      set(
                        "titulo",
                        options.idTitulo.find((option) => option.value === value)?.label ?? "",
                      );
                    },
                  )}
                  {renderSelect("Función", "idFuncion", options.idFuncion, "Seleccionar")}
                  {renderSelect(
                    "Dependencia",
                    "idDependencia",
                    options.idDependencia,
                    "Seleccionar",
                  )}
                </>
              )}
            </section>

            {!transferRequest && (
              <section className="grid gap-4 border-t border-border pt-5 sm:grid-cols-2">
                <div className="flex items-center justify-between gap-3 sm:col-span-2">
                  <div>
                    <h2 className="text-xs font-bold uppercase tracking-[0.16em] text-muted-foreground">
                      Adicionales
                    </h2>
                    <p className="mt-1 text-xs text-muted-foreground">
                      Podés agregar varios adicionales. Las categorías disponibles se cargan una sola vez.
                    </p>
                  </div>
                </div>
                <div className="flex flex-col gap-2 sm:col-span-2 sm:flex-row">
                  <Select
                    value={adicionalPendiente || "__none"}
                    onValueChange={(value) => setAdicionalPendiente(value === "__none" ? "" : value)}
                    disabled={catalogsLoading}
                  >
                    <SelectTrigger className={selectClass} aria-label="Categoría de adicional">
                      <SelectValue placeholder="Seleccionar adicional" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="__none">Seleccionar adicional</SelectItem>
                      {catalogoAdicionales
                        .filter(
                          (item) =>
                            item.estado &&
                            !adicionales.some(
                              (adicional) => adicional.idAdicional === String(item.idAdicional),
                            ),
                        )
                        .map((item) => (
                          <SelectItem key={item.idAdicional} value={String(item.idAdicional)}>
                            {item.descripcion}
                          </SelectItem>
                        ))}
                    </SelectContent>
                  </Select>
                  <Button
                    type="button"
                    variant="outline"
                    onClick={addAdicional}
                    disabled={!adicionalPendiente}
                  >
                    <Plus className="mr-2 size-4" aria-hidden="true" />
                    Agregar adicional
                  </Button>
                </div>
                {adicionales.length === 0 ? (
                  <p className="text-sm text-muted-foreground sm:col-span-2">
                    No hay adicionales cargados.
                  </p>
                ) : (
                  <div className="space-y-2 sm:col-span-2">
                    <div className="grid grid-cols-[minmax(0,1fr)_minmax(0,1fr)_2rem] gap-2 px-1 text-xs font-medium text-muted-foreground">
                      <span>Adicional</span>
                      <span>Tipo de adicional</span>
                      <span className="sr-only">Acciones</span>
                    </div>
                    {adicionales.map((adicional) => {
                      const categoriaAdicional = catalogoAdicionales.find(
                        (item) => String(item.idAdicional) === adicional.idAdicional,
                      );
                      const tipos = catalogoTiposAdicionales.filter(
                        (item) =>
                          item.adicional.idAdicional === Number(adicional.idAdicional) &&
                          (item.estado ||
                            String(item.idTipoAdicional) === adicional.idTipoAdicional),
                      );
                      const errorAdicional = errorAdicionales[adicional.key];
                      return (
                        <div
                          key={adicional.key}
                          className="grid grid-cols-[minmax(0,1fr)_minmax(0,1fr)_2rem] items-center gap-2 rounded-md border border-border bg-muted/30 p-2"
                        >
                          <span
                            className="truncate text-sm text-foreground"
                            title={categoriaAdicional?.descripcion ?? "Adicional inactivo"}
                          >
                            {categoriaAdicional?.descripcion ?? "Adicional inactivo"}
                          </span>
                          {tipos.length > 0 ? (
                            <Select
                              value={adicional.idTipoAdicional || "__none"}
                              onValueChange={(value) =>
                                updateTipoAdicional(adicional.key, value === "__none" ? "" : value)
                              }
                            >
                              <SelectTrigger
                                id={`p-tipo-adicional-${adicional.key}`}
                                className={`${selectClass} h-9 min-w-0 text-xs`}
                                aria-label={`Tipo de ${categoriaAdicional?.descripcion ?? "adicional"}`}
                                aria-invalid={Boolean(errorAdicional)}
                              >
                                <SelectValue placeholder="Seleccionar tipo" />
                              </SelectTrigger>
                              <SelectContent>
                                <SelectItem value="__none">Seleccionar tipo</SelectItem>
                                {tipos.map((tipoAdicional) => (
                                  <SelectItem
                                    key={tipoAdicional.idTipoAdicional}
                                    value={String(tipoAdicional.idTipoAdicional)}
                                  >
                                    {tipoAdicional.descripcion}
                                  </SelectItem>
                                ))}
                              </SelectContent>
                            </Select>
                          ) : (
                            <span
                              className="truncate text-xs text-muted-foreground"
                              title="Todavía no hay tipos registrados para este adicional"
                            >
                              Sin tipos registrados
                            </span>
                          )}
                          <Button
                            type="button"
                            variant="ghost"
                            size="icon"
                            className="size-8"
                            aria-label={`Quitar ${categoriaAdicional?.descripcion ?? "adicional"}`}
                            onClick={() => removeAdicional(adicional.key)}
                          >
                            <Trash className="size-4" aria-hidden="true" />
                          </Button>
                          {errorAdicional && (
                            <p className="col-span-3 text-xs text-destructive" role="alert">
                              {errorAdicional}
                            </p>
                          )}
                        </div>
                      );
                    })}
                  </div>
                )}
              </section>
            )}

            {!transferRequest && (
              <section className="grid gap-4 border-t border-border pt-5 sm:grid-cols-2">
                <div className="flex items-center justify-between gap-3 sm:col-span-2">
                  <h2 className="text-xs font-bold uppercase tracking-[0.16em] text-muted-foreground">
                    Novedades
                  </h2>
                  <Button
                    type="button"
                    variant="outline"
                    onClick={addNovedad}
                    disabled={loadingNovedades || (Boolean(editing) && !novedadesReady)}
                  >
                    <Plus className="mr-2 size-4" aria-hidden="true" />
                    Agregar novedad
                  </Button>
                </div>
                {loadingNovedades ? (
                  <p className="text-sm text-muted-foreground sm:col-span-2">
                    Cargando novedades registradas...
                  </p>
                ) : editing && !novedadesReady ? (
                  <p className="text-sm text-destructive sm:col-span-2" role="alert">
                    No se pudieron cargar las novedades. Cerrá el formulario y volvé a abrirlo antes
                    de guardar.
                  </p>
                ) : editing && novedades.length === 0 ? (
                  <p className="text-sm text-muted-foreground sm:col-span-2">
                    Esta persona no tiene novedades registradas.
                  </p>
                ) : null}
                {novedades.map((novedad, index) => {
                  const itemErrors = novedadErrors[novedad.key];
                  const typeId = `p-novedad-${novedad.key}-tipo`;
                  const desdeId = `p-novedad-${novedad.key}-desde`;
                  const hastaId = `p-novedad-${novedad.key}-hasta`;
                  const days = countCalendarDaysInclusive(novedad.fechaDesde, novedad.fechaHasta);
                  return (
                    <div
                      key={novedad.key}
                      className="grid gap-4 rounded-lg border border-border bg-muted/30 p-4 sm:col-span-2 sm:grid-cols-2"
                    >
                      <div className="flex items-center justify-between sm:col-span-2">
                        <p className="text-sm font-semibold text-foreground">Novedad {index + 1}</p>
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon"
                          aria-label={`Quitar novedad ${index + 1}`}
                          onClick={() => removeNovedad(novedad.key)}
                        >
                          <Trash className="size-4" aria-hidden="true" />
                        </Button>
                      </div>
                      <div className="space-y-1.5">
                        <Label htmlFor={typeId} className="text-xs font-medium text-foreground">
                          Tipo de novedad *
                        </Label>
                        <Select
                          value={novedad.idTipoNovedad || "__none"}
                          onValueChange={(value) =>
                            updateNovedad(
                              novedad.key,
                              "idTipoNovedad",
                              value === "__none" ? "" : value,
                            )
                          }
                          disabled={catalogsLoading}
                        >
                          <SelectTrigger
                            id={typeId}
                            className={selectClass}
                            aria-invalid={Boolean(itemErrors?.idTipoNovedad)}
                            aria-describedby={
                              itemErrors?.idTipoNovedad ? `${typeId}-error` : undefined
                            }
                          >
                            <SelectValue placeholder="Seleccionar" />
                          </SelectTrigger>
                          <SelectContent>
                            <SelectItem value="__none">Seleccionar</SelectItem>
                            {sortSelectOptions(options.idTipoNovedad).map((option) => (
                              <SelectItem key={option.value} value={option.value}>
                                {option.label || option.value}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                        {itemErrors?.idTipoNovedad && (
                          <p id={`${typeId}-error`} className="text-xs text-destructive">
                            {itemErrors.idTipoNovedad}
                          </p>
                        )}
                      </div>
                      <div className="space-y-1.5">
                        <Label htmlFor={desdeId} className="text-xs font-medium text-foreground">
                          Fecha desde *
                        </Label>
                        <Input
                          id={desdeId}
                          type="date"
                          required
                          value={novedad.fechaDesde}
                          onChange={(event) =>
                            updateNovedad(novedad.key, "fechaDesde", event.target.value)
                          }
                          className={inputClass}
                          aria-invalid={Boolean(itemErrors?.fechaDesde)}
                          aria-describedby={itemErrors?.fechaDesde ? `${desdeId}-error` : undefined}
                        />
                        {itemErrors?.fechaDesde && (
                          <p id={`${desdeId}-error`} className="text-xs text-destructive">
                            {itemErrors.fechaDesde}
                          </p>
                        )}
                      </div>
                      <div className="space-y-1.5">
                        <Label htmlFor={hastaId} className="text-xs font-medium text-foreground">
                          Fecha hasta *
                        </Label>
                        <Input
                          id={hastaId}
                          type="date"
                          required
                          min={novedad.fechaDesde || undefined}
                          value={novedad.fechaHasta}
                          onChange={(event) =>
                            updateNovedad(novedad.key, "fechaHasta", event.target.value)
                          }
                          className={inputClass}
                          aria-invalid={Boolean(itemErrors?.fechaHasta)}
                          aria-describedby={itemErrors?.fechaHasta ? `${hastaId}-error` : undefined}
                        />
                        {itemErrors?.fechaHasta && (
                          <p id={`${hastaId}-error`} className="text-xs text-destructive">
                            {itemErrors.fechaHasta}
                          </p>
                        )}
                      </div>
                      <p className="self-end pb-2 text-sm text-foreground">
                        Días calendario:{" "}
                        <span className="font-semibold text-sky-300">
                          {days ?? "Completá las fechas"}
                        </span>
                      </p>
                      <div className="space-y-1.5 sm:col-span-2">
                        <Label
                          htmlFor={`p-novedad-${novedad.key}-observaciones`}
                          className="text-xs font-medium text-foreground"
                        >
                          Observaciones
                        </Label>
                        <Textarea
                          id={`p-novedad-${novedad.key}-observaciones`}
                          value={novedad.observaciones}
                          onChange={(event) =>
                            updateNovedad(novedad.key, "observaciones", event.target.value)
                          }
                          className={inputClass}
                          rows={3}
                        />
                      </div>
                    </div>
                  );
                })}
              </section>
            )}

            <DialogFooter className="border-t border-border pt-4">
              <Button
                type="button"
                variant="outline"
                className="border-border bg-background text-foreground hover:bg-accent"
                onClick={() => setOpen(false)}
              >
                Cancelar
              </Button>
              <Button
                type="submit"
                disabled={
                  saving ||
                  (!transferRequest && (loadingNovedades || (Boolean(editing) && !novedadesReady)))
                }
                className="bg-primary text-primary-foreground hover:bg-primary/90"
              >
                {saving
                  ? "Enviando..."
                  : transferRequest
                    ? "Solicitar traslado"
                    : newPersonTransfer
                      ? "Crear y solicitar traslado"
                      : "Guardar persona"}
              </Button>
            </DialogFooter>
          </form>
        </DialogContent>
      </Dialog>
    </div>
  );
}

export { PlanillaPage };
