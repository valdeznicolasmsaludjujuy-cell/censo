import { jsPDF } from "jspdf";
import autoTable from "jspdf-autotable";
import * as XLSX from "xlsx";
import { formatIsoDate } from "@/lib/utils";
import {
  adicionalesApi,
  personasApi,
  tiposAdicionalesApi,
  type Legajo,
  type Persona,
} from "@/lib/api";

type ReportRow = {
  "ID Persona": number;
  "Apellido y nombre": string;
  DNI: string;
  CUIL: string;
  Sexo: string;
  "Fecha de nacimiento": string;
  Título: string;
  UDO: string;
  Secretaría: string;
  Dirección: string;
  "Unidad organizativa": string;
  Sector: string;
  "Relación laboral": string;
  Categoría: string;
  Escalafón: string;
  Agrupamiento: string;
  Función: string;
  Dependencia: string;
  Adicionales: string;
  Afectado: string;
  Controlado: string;
  "Controlado el": string;
};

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

function latestLegajos(legajos: Legajo[]): Map<number, Legajo> {
  const latestByPerson = new Map<number, Legajo>();
  for (const legajo of legajos) {
    const id = legajo.persona.idPersona;
    const current = latestByPerson.get(id);
    if (!current || legajo.idLegajo > current.idLegajo) latestByPerson.set(id, legajo);
  }
  return latestByPerson;
}

function buildRows(personas: Persona[], legajos: Legajo[]): ReportRow[] {
  const latestByPerson = latestLegajos(legajos);

  return personas
    .slice()
    .sort((a, b) => a.apellidoNombre.localeCompare(b.apellidoNombre, "es"))
    .map((persona) => {
      const legajo = latestByPerson.get(persona.idPersona);
      return {
        "ID Persona": persona.idPersona,
        "Apellido y nombre": value(persona.apellidoNombre),
        DNI: value(persona.dni),
        CUIL: value(persona.cuil),
        Sexo: value(persona.sexo),
        "Fecha de nacimiento": formatIsoDate(persona.fechaNacimiento),
        Título: value(legajo?.titulo?.descripcion || persona.titulo),
        UDO: udoLabel(legajo),
        Secretaría: value(legajo?.secretaria?.nombre),
        Dirección: value(legajo?.direccion?.nombre),
        "Unidad organizativa": value(legajo?.unidad?.nombre),
        Sector: value(legajo?.sector?.nombre),
        "Relación laboral": value(legajo?.relacionLaboral?.descripcion),
        Categoría: value(legajo?.categoria?.descripcion),
        Escalafón: value(legajo?.categoria?.escalafon?.descripcion),
        Agrupamiento: value(legajo?.agrupamiento?.descripcion),
        Función: value(legajo?.funcion?.descripcion),
        Dependencia: legajo?.dependenciaRef?.idDependencia
          ? String(legajo.dependenciaRef.idDependencia)
          : "-",
        Adicionales:
          legajo?.adicionales
            ?.map((item) =>
              item.tipoAdicional
                ? `${item.adicional.descripcion}: ${item.tipoAdicional.descripcion}`
                : item.adicional.descripcion,
            )
            .filter((label): label is string => Boolean(label))
            .join("; ") || "-",
        Afectado: legajo?.afectado ? "Sí" : "No",
        Controlado: legajo?.controlado ? "Sí" : "No",
        "Controlado el": formatDateTime(legajo?.controladoAt),
      };
    });
}

export async function exportExcel(
  personas: Persona[],
  legajos: Legajo[],
  catalogoAdicionales: Awaited<ReturnType<typeof adicionalesApi.list>>,
  catalogoTipos: Awaited<ReturnType<typeof tiposAdicionalesApi.list>>,
) {
  const rows = buildRows(personas, legajos);
  const categorias = catalogoAdicionales
    .filter((adicional) => adicional.estado)
    .sort((a, b) => a.descripcion.localeCompare(b.descripcion, "es"));
  const latestByPerson = latestLegajos(legajos);
  const sortedPersonas = personas
    .slice()
    .sort((a, b) => a.apellidoNombre.localeCompare(b.apellidoNombre, "es"));

  const excelRows = rows.map((row, index) => {
    const legajo = latestByPerson.get(sortedPersonas[index].idPersona);
    const asignados = new Map<number, string[]>();
    for (const asignado of legajo?.adicionales ?? []) {
      const id = asignado.adicional.idAdicional;
      const existentes = asignados.get(id) ?? [];
      if (asignado.tipoAdicional) existentes.push(asignado.tipoAdicional.descripcion);
      else if (!existentes.includes("Sí")) existentes.push("Sí");
      asignados.set(id, existentes);
    }
    const cells: Record<string, string | number> = {
      "N°": index + 1,
    };
    for (const [key, cell] of Object.entries(row)) {
      if (key === "ID Persona" || key === "Adicionales") continue;
      cells[key] = cell;
    }
    for (const categoria of categorias) {
      cells[categoria.descripcion] = (asignados.get(categoria.idAdicional) ?? []).join("; ");
    }
    return cells;
  });

  const novedades = await Promise.all(
    personas.map(async (persona) => {
      const items = await personasApi.listNovedades(persona.idPersona);
      return items.map((item) => ({
        "Apellido y nombre": persona.apellidoNombre,
        DNI: value(persona.dni),
        "Tipo de novedad": item.tipoNovedad,
        "Fecha desde": item.fechaDesde,
        "Fecha hasta": item.fechaHasta,
        Días: item.dias === null ? "-" : String(item.dias),
        Observaciones: value(item.observaciones),
      }));
    }),
  );

  const workbook = XLSX.utils.book_new();
  const recordsSheet = XLSX.utils.json_to_sheet(excelRows);
  recordsSheet["!cols"] = Object.keys(excelRows[0] ?? {}).map((key) => ({
    wch: Math.min(Math.max(key.length, 18), 34),
  }));
  XLSX.utils.book_append_sheet(workbook, recordsSheet, "Registros");

  const noveltyRows = novedades.flat();
  const noveltySheet = XLSX.utils.json_to_sheet(noveltyRows);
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

export async function exportPdf(personas: Persona[], legajos: Legajo[]) {
  const rows = buildRows(personas, legajos);
  const doc = new jsPDF({ orientation: "landscape", unit: "mm", format: "a3" });
  const pageWidth = doc.internal.pageSize.getWidth();
  doc.setFont("helvetica", "bold");
  doc.setFontSize(16);
  doc.text("Reporte completo de registros cargados", pageWidth / 2, 16, { align: "center" });
  doc.setFont("helvetica", "normal");
  doc.setFontSize(9);
  doc.text(
    `Generado: ${new Date().toLocaleString("es-AR")} | Total: ${rows.length} registros`,
    pageWidth / 2,
    23,
    { align: "center" },
  );

  const recordColumns = rows[0] ? (Object.keys(rows[0]) as Array<keyof ReportRow>) : [];
  autoTable(doc, {
    startY: 28,
    head: [recordColumns],
    body: rows.map((row) => recordColumns.map((column) => String(row[column]))),
    theme: "grid",
    styles: {
      fontSize: 5.5,
      cellPadding: 1.1,
      overflow: "linebreak",
      valign: "middle",
    },
    headStyles: {
      fillColor: [43, 99, 128],
      textColor: 255,
      fontSize: 5.5,
      halign: "center",
      valign: "middle",
    },
    alternateRowStyles: { fillColor: [245, 248, 250] },
    margin: { left: 8, right: 8, top: 28, bottom: 10 },
  });

  doc.addPage();
  doc.setFont("helvetica", "bold");
  doc.setFontSize(14);
  doc.text("Novedades registradas", 14, 16);

  const noveltyRows: string[][] = [];
  for (const persona of personas) {
    const items = await personasApi.listNovedades(persona.idPersona);
    for (const item of items) {
      noveltyRows.push([
        persona.apellidoNombre,
        value(persona.dni),
        item.tipoNovedad,
        item.fechaDesde,
        item.fechaHasta,
        item.dias === null ? "-" : String(item.dias),
        value(item.observaciones),
      ]);
    }
  }

  autoTable(doc, {
    startY: 21,
    head: [["Persona", "DNI", "Tipo", "Desde", "Hasta", "Días", "Observaciones"]],
    body: noveltyRows,
    styles: { fontSize: 7, cellPadding: 1.5, overflow: "linebreak" },
    headStyles: { fillColor: [43, 99, 128] },
    margin: { left: 10, right: 10 },
  });

  doc.save(`registro-censo-${new Date().toISOString().slice(0, 10)}.pdf`);
}
