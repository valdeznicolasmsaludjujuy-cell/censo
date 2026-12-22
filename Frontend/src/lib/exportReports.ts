import { jsPDF } from "jspdf";
import autoTable from "jspdf-autotable";
import * as XLSX from "xlsx";
import { formatIsoDate } from "@/lib/utils";
import {
  adicionalesApi,
  dependenciasApi,
  personasApi,
  tiposAdicionalesApi,
  type AdicionalCatalogo,
  type Legajo,
  type Persona,
} from "@/lib/api";

const BASE_COLUMNS = [
  "N°",
  "Apellido y nombre",
  "DNI",
  "CUIL",
  "Sexo",
  "Fecha de nacimiento",
  "Edad",
  "Título",
  "UDO",
  "Secretaría",
  "Dirección",
  "Unidad organizativa",
  "Sector",
  "Relación laboral",
  "Fecha de ingreso",
  "Antigüedad",
  "Categoría",
  "Escalafón",
  "Agrupamiento",
  "Función",
  "Dependencia",
  "Afectado",
  "Controlado",
  "Controlado el",
] as const;

const COLUMN_WIDTH_WEIGHTS: Record<string, number> = {
  "N°": 6,
  "Apellido y nombre": 22,
  DNI: 11,
  CUIL: 14,
  Sexo: 7,
  "Fecha de nacimiento": 12,
  Edad: 7,
  Título: 16,
  UDO: 17,
  Secretaría: 16,
  Dirección: 16,
  "Unidad organizativa": 16,
  Sector: 15,
  "Relación laboral": 14,
  "Fecha de ingreso": 12,
  Antigüedad: 9,
  Categoría: 13,
  Escalafón: 13,
  Agrupamiento: 13,
  Función: 15,
  Dependencia: 16,
  Afectado: 8,
  Controlado: 9,
  "Controlado el": 13,
};

const NOVELTY_COLUMNS = [
  "Apellido y nombre",
  "DNI",
  "Tipo de novedad",
  "Fecha desde",
  "Fecha hasta",
  "Días",
  "Observaciones",
] as const;

type ReportCellValue = string | number;
type ReportRecord = Record<string, ReportCellValue>;

function value(value?: string | null): string {
  return value?.trim() || "-";
}

function formatDateTime(value?: string | null): string {
  if (!value) return "-";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return date.toLocaleString("es-AR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

function udoLabel(legajo?: Legajo): string {
  if (!legajo?.udo) return "-";
  return [legajo.udo.codigo, legajo.udo.descripcion].filter(Boolean).join(" - ");
}

/** Años cumplidos entre una fecha ISO (YYYY-MM-DD...) y hoy. */
function yearsSince(fecha?: string | null): number | string {
  if (!fecha) return "-";
  const match = /^(\d{4})-(\d{2})-(\d{2})/.exec(fecha);
  const year = match ? Number(match[1]) : Number(fecha.slice(0, 4));
  if (!Number.isFinite(year)) return "-";

  const hoy = new Date();
  if (!match) return Math.max(0, hoy.getFullYear() - year);

  const month = Number(match[2]);
  const day = Number(match[3]);
  if (!Number.isFinite(month) || !Number.isFinite(day)) return "-";
  const inicio = new Date(year, month - 1, day);
  if (Number.isNaN(inicio.getTime())) return "-";

  let years = hoy.getFullYear() - year;
  const aniversario = new Date(hoy.getFullYear(), month - 1, day);
  if (hoy < aniversario) years--;
  return Math.max(0, years);
}

function latestLegajos(legajos: Legajo[]): Map<number, Legajo> {
  const latestByPerson = new Map<number, Legajo>();
  for (const legajo of legajos) {
    const id = legajo.persona.idPersona;
    const current = latestByPerson.get(id);
    if (!current || legajo.idLegajo > current.idLegajo) latestByPerson.set(id, legajo);
  }
  return latestByPerson;
}

async function buildReportData(
  personas: Persona[],
  legajos: Legajo[],
  catalogoAdicionales?: AdicionalCatalogo[],
): Promise<{ columns: string[]; rows: ReportRecord[] }> {
  const [adicionales, dependencias] = await Promise.all([
    catalogoAdicionales
      ? Promise.resolve(catalogoAdicionales)
      : (adicionalesApi.list() as unknown as Promise<AdicionalCatalogo[]>),
    dependenciasApi.list(),
  ]);

  const dependenciasById = new Map(
    dependencias.map((dependencia) => [dependencia.idDependencia, dependencia.descripcion]),
  );
  const adicionalesActivos = adicionales
    .filter((adicional) => adicional.estado)
    .sort((a, b) => a.descripcion.localeCompare(b.descripcion, "es"));

  const columns = [
    ...BASE_COLUMNS,
    ...adicionalesActivos.map((adicional) => adicional.descripcion),
  ];

  const latestByPerson = latestLegajos(legajos);
  const sortedPersonas = personas
    .slice()
    .sort((a, b) => a.apellidoNombre.localeCompare(b.apellidoNombre, "es"));

  const rows: ReportRecord[] = sortedPersonas.map((persona, index) => {
    const legajo = latestByPerson.get(persona.idPersona);
    const idDependencia = legajo?.dependenciaRef?.idDependencia;
    const asignados = new Map<number, string[]>();
    for (const asignado of legajo?.adicionales ?? []) {
      const id = asignado.adicional.idAdicional;
      const existentes = asignados.get(id) ?? [];
      if (asignado.tipoAdicional) existentes.push(asignado.tipoAdicional.descripcion);
      else if (!existentes.includes("Sí")) existentes.push("Sí");
      asignados.set(id, existentes);
    }

    const row: ReportRecord = {
      "N°": index + 1,
      "Apellido y nombre": value(persona.apellidoNombre),
      DNI: value(persona.dni),
      CUIL: value(persona.cuil),
      Sexo: value(persona.sexo),
      "Fecha de nacimiento": formatIsoDate(persona.fechaNacimiento),
      Edad: yearsSince(persona.fechaNacimiento),
      Título: value(legajo?.titulo?.descripcion || persona.titulo),
      UDO: udoLabel(legajo),
      Secretaría: value(legajo?.secretaria?.nombre),
      Dirección: value(legajo?.direccion?.nombre),
      "Unidad organizativa": value(legajo?.unidad?.nombre),
      Sector: value(legajo?.sector?.nombre),
      "Relación laboral": value(legajo?.relacionLaboral?.descripcion),
      "Fecha de ingreso": formatIsoDate(legajo?.fechaDesde),
      Antigüedad: yearsSince(legajo?.fechaDesde),
      Categoría: value(legajo?.categoria?.descripcion),
      Escalafón: value(legajo?.categoria?.escalafon?.descripcion),
      Agrupamiento: value(legajo?.agrupamiento?.descripcion),
      Función: value(legajo?.funcion?.descripcion),
      Dependencia: idDependencia
        ? (dependenciasById.get(idDependencia) ?? String(idDependencia))
        : "-",
      Afectado: legajo?.afectado ? "Sí" : "No",
      Controlado: legajo?.controlado ? "Sí" : "No",
      "Controlado el": formatDateTime(legajo?.controladoAt),
    };

    for (const adicional of adicionalesActivos) {
      row[adicional.descripcion] = (asignados.get(adicional.idAdicional) ?? []).join("; ");
    }

    return row;
  });

  return { columns, rows };
}

async function buildNoveltyRows(personas: Persona[]): Promise<ReportRecord[]> {
  const sortedPersonas = personas
    .slice()
    .sort((a, b) => a.apellidoNombre.localeCompare(b.apellidoNombre, "es"));
  const novedades = await Promise.all(
    sortedPersonas.map(async (persona) => {
      const items = await personasApi.listNovedades(persona.idPersona);
      return items.map((item) => ({
        "Apellido y nombre": value(persona.apellidoNombre),
        DNI: value(persona.dni),
        "Tipo de novedad": item.tipoNovedad,
        "Fecha desde": item.fechaDesde,
        "Fecha hasta": item.fechaHasta,
        Días: item.dias === null ? "-" : String(item.dias),
        Observaciones: value(item.observaciones),
      }));
    }),
  );
  return novedades.flat();
}

function buildPdfColumnStyles(
  columns: string[],
  usableWidth: number,
): Record<number, { cellWidth: number; halign?: "center" | "left" }> {
  const weights = columns.map((column) => COLUMN_WIDTH_WEIGHTS[column] ?? 14);
  const totalWeight = weights.reduce((sum, weight) => sum + weight, 0) || 1;
  const styles: Record<number, { cellWidth: number; halign?: "center" | "left" }> = {};

  columns.forEach((column, index) => {
    const weight = weights[index] ?? 14;
    const isCentered =
      column === "N°" ||
      column === "Sexo" ||
      column === "Edad" ||
      column === "Antigüedad" ||
      column === "Afectado" ||
      column === "Controlado";
    styles[index] = {
      cellWidth: (weight / totalWeight) * usableWidth,
      ...(isCentered ? { halign: "center" } : {}),
    };
  });

  return styles;
}

export async function exportExcel(
  personas: Persona[],
  legajos: Legajo[],
  catalogoAdicionales?: AdicionalCatalogo[],
  _catalogoTipos?: Awaited<ReturnType<typeof tiposAdicionalesApi.list>>,
) {
  const [{ columns, rows }, noveltyRows] = await Promise.all([
    buildReportData(personas, legajos, catalogoAdicionales),
    buildNoveltyRows(personas),
  ]);

  const workbook = XLSX.utils.book_new();
  const recordsSheet = XLSX.utils.json_to_sheet(rows, { header: columns });
  recordsSheet["!cols"] = columns.map((key) => ({
    wch: key === "N°" ? 6 : Math.min(Math.max(key.length + 2, 14), 34),
  }));
  XLSX.utils.book_append_sheet(workbook, recordsSheet, "Registros");

  const noveltySheet = XLSX.utils.json_to_sheet(noveltyRows, {
    header: [...NOVELTY_COLUMNS],
  });
  noveltySheet["!cols"] = [
    { wch: 30 },
    { wch: 14 },
    { wch: 24 },
    { wch: 14 },
    { wch: 14 },
    { wch: 10 },
    { wch: 50 },
  ];
  XLSX.utils.book_append_sheet(workbook, noveltySheet, "Novedades");

  XLSX.writeFile(workbook, `registros-censo-${new Date().toISOString().slice(0, 10)}.xlsx`);
}

export async function exportPdf(
  personas: Persona[],
  legajos: Legajo[],
  catalogoAdicionales?: AdicionalCatalogo[],
) {
  const [{ columns, rows }, noveltyRows] = await Promise.all([
    buildReportData(personas, legajos, catalogoAdicionales),
    buildNoveltyRows(personas),
  ]);

  const doc = new jsPDF({ orientation: "landscape", unit: "mm", format: "a3" });
  const pageWidth = doc.internal.pageSize.getWidth();
  const marginX = 6;
  const usableWidth = pageWidth - marginX * 2;

  doc.setFont("helvetica", "bold");
  doc.setFontSize(16);
  doc.text("Reporte completo de registros cargados", pageWidth / 2, 15, { align: "center" });
  doc.setFont("helvetica", "normal");
  doc.setFontSize(9);
  doc.text(
    `Generado: ${new Date().toLocaleString("es-AR")} | Total: ${rows.length} registros`,
    pageWidth / 2,
    21,
    { align: "center" },
  );

  autoTable(doc, {
    startY: 26,
    head: [columns],
    body: rows.map((row) => columns.map((column) => String(row[column] ?? ""))),
    theme: "grid",
    styles: {
      fontSize: 4.5,
      cellPadding: 0.8,
      overflow: "linebreak",
      valign: "middle",
    },
    headStyles: {
      fillColor: [43, 99, 128],
      textColor: 255,
      fontSize: 4.3,
      halign: "center",
      valign: "middle",
      cellPadding: 0.8,
    },
    columnStyles: buildPdfColumnStyles(columns, usableWidth),
    alternateRowStyles: { fillColor: [245, 248, 250] },
    margin: { left: marginX, right: marginX, top: 26, bottom: 10 },
  });

  doc.addPage();
  doc.setFont("helvetica", "bold");
  doc.setFontSize(14);
  doc.text("Novedades registradas", 10, 16);

  autoTable(doc, {
    startY: 21,
    head: [[...NOVELTY_COLUMNS]],
    body: noveltyRows.map((row) => NOVELTY_COLUMNS.map((column) => String(row[column] ?? ""))),
    theme: "grid",
    styles: { fontSize: 7, cellPadding: 1.5, overflow: "linebreak", valign: "middle" },
    headStyles: { fillColor: [43, 99, 128], textColor: 255, halign: "center" },
    alternateRowStyles: { fillColor: [245, 248, 250] },
    margin: { left: 10, right: 10 },
  });

  doc.save(`registro-censo-${new Date().toISOString().slice(0, 10)}.pdf`);
}
